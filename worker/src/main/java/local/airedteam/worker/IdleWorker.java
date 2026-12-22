package local.airedteam.worker;

import java.util.concurrent.CountDownLatch;

/** D02 has no dispatch channel, listeners or work handlers. */
public final class IdleWorker {
    private IdleWorker() {}

    public static void main(String[] args) throws InterruptedException {
        if (args.length != 0) {
            System.err.println("Worker accepts no arguments");
            System.exit(2);
        }
        System.out.println("{\"component\":\"worker\",\"status\":\"idle\",\"dispatch\":false}");
        new CountDownLatch(1).await();
    }
}
