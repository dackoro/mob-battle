package dev.dackoro.mobbattle;

import com.hypixel.hytale.server.core.universe.world.World;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * The mod's own timer, the same on server 0.7 and 0.8. 0.8 removed {@code HytaleServer.SCHEDULED_EXECUTOR} (one
 * "Scheduler" thread) and {@code World.scheduleAfter}; its replacement, {@code PluginBase.getTaskRegistry().schedule},
 * runs tasks on up to 256 virtual threads at once and does not exist in 0.7. Much of the mod (VS steps, camera
 * frames, countdown ticks, polls) runs "on the timer thread" counting on no two of those running at the same time,
 * so this keeps one thread, as before.
 * <p>
 * After {@link #shutdown()} new tasks are dropped silently, delayed tasks already queued still run once (film
 * viewers sent home, HUDs taken off) and repeating ones stop.
 */
final class Tasks {

    private static final Object LOCK = new Object();
    private static ScheduledThreadPoolExecutor timer;

    private Tasks() {
    }

    /** The timer for work off the world threads (was {@code HytaleServer.SCHEDULED_EXECUTOR}). */
    static ScheduledExecutorService timer() {
        synchronized (LOCK) {
            if (timer == null) {
                ScheduledThreadPoolExecutor t = new ScheduledThreadPoolExecutor(1, r -> {
                    Thread th = new Thread(r, "MobBattle-Timer");
                    th.setDaemon(true);
                    return th;
                });
                t.setRemoveOnCancelPolicy(true);
                t.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());
                timer = t;
            }
            return timer;
        }
    }

    /**
     * {@code task} on {@code world}'s thread after {@code delay} (was {@code World.scheduleAfter}). Dropped when the
     * world no longer takes tasks by then (stopped or shutting down), as World.scheduleAfter did.
     */
    static ScheduledFuture<?> onWorld(World world, Runnable task, long delay, TimeUnit unit) {
        return timer().schedule(() -> {
            try {
                world.execute(task);
            } catch (RuntimeException closed) {
                // World thread not accepting tasks any more: drop it.
            }
        }, delay, unit);
    }

    /** Plugin shutdown: no new tasks, repeating ones stop, delayed ones already queued still run. */
    static void shutdown() {
        synchronized (LOCK) {
            if (timer != null) timer.shutdown();
        }
    }
}
