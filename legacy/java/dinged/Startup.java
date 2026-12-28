package dinged;

import java.util.concurrent.TimeUnit;

final class Startup {
    private static final long TIMEOUT = TimeUnit.SECONDS.toNanos(8);
    private long start;
    private int reloads;
    private boolean waiting;
    private boolean done;

    boolean advance(long now, boolean reload, boolean ready) {
        if (done) return true;
        if (!waiting) {
            waiting = true;
            start = now;
        }
        if (reload) reloads++;
        done = (ready && !reload) || now - start >= TIMEOUT;
        return done;
    }

    int reloads() {
        return reloads;
    }
}
