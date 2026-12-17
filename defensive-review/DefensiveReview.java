import java.io.*;
import java.nio.channels.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;

public final class DefensiveReview {
    enum Category { ACCESS_CONTROL, DATA_HANDLING, CONFIGURATION, OTHER }
    enum Severity { LOW, MEDIUM, HIGH, CRITICAL }
    enum State { OPEN, IN_REVIEW, RESOLVED }
    enum Outcome { CONFIRMED, INCONCLUSIVE, NOT_RECORDED }

    record Evidence(Outcome outcome, int status) {
        static Evidence project(Path path) throws IOException {
            try (var input = Files.newInputStream(path)) {
                byte[] data = input.readNBytes(16_385);
                if (data.length > 16_384) throw new IllegalArgumentException("Evidence file exceeds 16 KiB.");
                Outcome outcome = Outcome.NOT_RECORDED;
                int status = 0;
                Set<String> seen = new HashSet<>();
                for (String line : new String(data, StandardCharsets.UTF_8).split("\\R")) {
                    String[] field = line.split("=", 2);
                    String key = field[0].strip().toLowerCase(Locale.ROOT);
                    if (!key.equals("outcome") && !key.equals("http_status")) continue;
                    if (field.length != 2 || !seen.add(key)) throw new IllegalArgumentException("Malformed or duplicate evidence field.");
                    String value = field[1].strip();
                    if (key.equals("outcome")) outcome = Outcome.valueOf(value);
                    else {
                        if (!value.matches("[1-5][0-9]{2}")) throw new IllegalArgumentException("Invalid HTTP status.");
                        status = Integer.parseInt(value);
                    }
                }
                return new Evidence(outcome, status);
            }
        }
    }

    record Finding(UUID id, Category category, Severity severity, State state, Evidence evidence, Instant at) {
        String row() {
            return String.join(",",id.toString(),category.name(),severity.name(),state.name(),
                    evidence.outcome.name(),Integer.toString(evidence.status),at.toString());
        }
        static Finding fromRow(String row) {
            String[] p = row.split(",", -1);
            if (p.length != 7) throw new IllegalArgumentException();
            Finding finding = new Finding(UUID.fromString(p[0]),Category.valueOf(p[1]),Severity.valueOf(p[2]),
                    State.valueOf(p[3]),new Evidence(Outcome.valueOf(p[4]),Integer.parseInt(p[5])),Instant.parse(p[6]));
            if (!finding.row().equals(row) || (finding.evidence.status != 0
                    && (finding.evidence.status < 100 || finding.evidence.status > 599))) throw new IllegalArgumentException();
            return finding;
        }
        Finding next(State to) {
            boolean allowed = switch (state) {
                case OPEN -> to == State.IN_REVIEW;
                case IN_REVIEW -> to == State.RESOLVED || to == State.OPEN;
                case RESOLVED -> to == State.OPEN;
            };
            if (!allowed) throw new IllegalArgumentException("Invalid status transition.");
            return new Finding(id, category, severity, to, evidence, Instant.now());
        }
    }

    static final String HEADER = "id,category,severity,state,review_outcome,http_status_or_zero,updated_at_utc";

    static Map<UUID, Finding> load(Path journal) throws IOException {
        Map<UUID, Finding> findings = new LinkedHashMap<>();
        if (Files.notExists(journal)) return findings;
        try (var reader = Files.newBufferedReader(journal, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                Finding f = Finding.fromRow(line);
                Finding before = findings.get(f.id);
                if (before == null) {
                    if (f.state != State.OPEN) throw new IllegalArgumentException();
                } else {
                    Finding expected = before.next(f.state);
                    if (f.category != expected.category || f.severity != expected.severity
                            || !f.evidence.equals(expected.evidence)) throw new IllegalArgumentException();
                }
                findings.put(f.id, f);
            }
        } catch (IllegalArgumentException e) { throw new IOException("Invalid review journal."); }
        return findings;
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        try {
            if (args.length == 1 && args[0].equals("health")) {
                out.println("OK (offline CLI; journal not checked)");
                return 0;
            }
            if (args.length < 2) throw new IllegalArgumentException();
            Path journal = Path.of(args[1]).toAbsolutePath().normalize();
            if (args[0].equals("list") && args.length == 2) {
                if (Files.notExists(journal)) { out.println(HEADER); return 0; }
            }
            Path lock = journal.resolveSibling(journal.getFileName() + ".lock");
            try (FileChannel channel = FileChannel.open(lock, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 FileLock ignored = channel.tryLock()) {
                if (ignored == null) { err.println("Journal is busy; try again."); return 1; }
                Map<UUID, Finding> findings = load(journal);
                switch (args[0]) {
                    case "add" -> {
                        if (args.length != 5) throw new IllegalArgumentException();
                        var category = Category.valueOf(args[2]);
                        var severity = Severity.valueOf(args[3]);
                        var evidence = Evidence.project(Path.of(args[4]));
                        Finding finding = new Finding(UUID.randomUUID(),category,severity,State.OPEN,evidence,Instant.now());
                        append(journal, finding);
                        out.println(finding.id);
                    }
                    case "update" -> {
                        if (args.length != 4) throw new IllegalArgumentException();
                        Finding finding = findings.get(UUID.fromString(args[2]));
                        if (finding == null) { err.println("Finding not found."); return 2; }
                        Finding updated = finding.next(State.valueOf(args[3]));
                        append(journal, updated);
                        out.println(updated.id + " " + updated.state);
                    }
                    case "list" -> {
                        if (args.length != 2) throw new IllegalArgumentException();
                        out.println(HEADER);
                        for (Finding finding : findings.values()) out.println(finding.row());
                    }
                    default -> throw new IllegalArgumentException();
                }
                return 0;
            }
        } catch (IllegalArgumentException e) {
            err.println("Invalid arguments, evidence or status transition. See README.md.");
            return 2;
        } catch (IOException | SecurityException | OverlappingFileLockException e) {
            err.println("Could not access a valid review journal or read the evidence file.");
            return 1;
        }
    }

    static void append(Path journal, Finding finding) throws IOException {
        Files.writeString(journal, finding.row() + "\n", StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public static void main(String[] args) { System.exit(run(args, System.out, System.err)); }
}
