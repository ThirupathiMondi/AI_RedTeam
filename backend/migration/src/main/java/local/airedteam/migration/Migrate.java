package local.airedteam.migration;

import java.nio.charset.StandardCharsets;
import org.flywaydb.core.Flyway;

/** One-shot migration on the private Compose data network. */
public final class Migrate {
    private Migrate() {}

    public static void main(String[] args) {
        try {
            if (args.length != 0) {
                throw new IllegalArgumentException();
            }
            // Compose cannot inject environment-backed secrets on a read-only root.
            String password = new String(System.in.readNBytes(67), StandardCharsets.US_ASCII).strip();
            if (!password.matches("[0-9A-F]{64}")) {
                throw new IllegalStateException();
            }
            Flyway flyway = Flyway.configure()
                    .dataSource("jdbc:postgresql://db:5432/assurance?connectTimeout=5&socketTimeout=30",
                            "migration_owner", password)
                    .cleanDisabled(true)
                    .validateOnMigrate(true)
                    .load();
            int applied = flyway.migrate().migrationsExecuted;
            flyway.validate();
            System.out.printf("{\"schema\":\"validated\",\"applied\":%d}%n", applied);
        } catch (Exception failure) {
            System.err.println("Database migration failed: " + failure.getClass().getSimpleName());
            System.exit(1);
        }
    }
}
