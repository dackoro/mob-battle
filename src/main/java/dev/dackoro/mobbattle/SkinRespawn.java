package dev.dackoro.mobbattle;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Makes every client drop an entity and take it again from scratch, the way it does when the entity leaves view range
 * and comes back. Used when a copied PlayerSkin leaves a mob: the client can't remove a PlayerSkin component (it
 * crashes, "Removing PlayerSkin component isn't supported!", playtest 2026-10-13, both players in view), and vanilla
 * never sends one, so without a fresh spawn the client keeps drawing the skin.
 * <p>
 * The entity is kept out of every viewer's visible entities for {@link #HIDE_MS}: the tracker sends it as removed
 * (and drops its queued updates); once it is visible again it is newly visible, so the full init goes out without the
 * skin. LookKeeper sees the viewer come back and re-sends a look. Where that happens depends on the server version
 * ({@link Visibility}): 0.7 removes it from each viewer's visible set after CollectVisible (SkinRespawnSystem), 0.8
 * has a visibility filter for it.
 */
final class SkinRespawn {

    /** Long enough for at least one tracker pass to send the removal. */
    private static final long HIDE_MS = 150;

    /**
     * Entity -> {hide until (0 = not started), when it was asked}. The window starts at the first pass of the entity's
     * own world, so a slow tick can't let it run out before any removal was sent (audit 2026-10-14). Pruned in
     * {@link #prune}.
     */
    private static final Map<Ref<EntityStore>, long[]> HIDDEN = new ConcurrentHashMap<>();
    /** An entry no pass of its world ever started (no viewer there) is dropped after this. */
    private static final long MAX_WAIT_MS = 10_000;

    private SkinRespawn() {
    }

    /** Every client that sees {@code entity} gets it again from scratch. */
    static void respawn(Ref<EntityStore> entity) {
        HIDDEN.put(entity, new long[] {0, System.currentTimeMillis()});
    }

    /** From BattleManager.maintain: drops finished and invalid entries. */
    static void prune() {
        long now = System.currentTimeMillis();
        HIDDEN.entrySet().removeIf(e -> !e.getKey().isValid() || e.getValue()[0] != 0 && e.getValue()[0] < now
                || now - e.getValue()[1] > MAX_WAIT_MS);
    }

    /** Anything to hide at all (the per-viewer check is skipped otherwise). */
    static boolean any() {
        return !HIDDEN.isEmpty();
    }

    /**
     * Whether {@code viewer} must not see {@code target} now (starts the target's window on its first check). Never a
     * player's own entity: their client would lose itself.
     */
    static boolean hiddenFrom(Ref<EntityStore> target, Ref<EntityStore> viewer) {
        long[] u = HIDDEN.get(target);
        if (u == null) return false;
        long now = System.currentTimeMillis();
        if (u[0] == 0) u[0] = now + HIDE_MS;
        return u[0] >= now && !target.equals(viewer);
    }

    /** 0.7: every entity of {@code store} hidden from {@code viewer} now, handed to {@code hide}. */
    static void forEachHidden(Store<EntityStore> store, Ref<EntityStore> viewer,
                              java.util.function.Consumer<Ref<EntityStore>> hide) {
        for (Ref<EntityStore> target : HIDDEN.keySet()) {
            if (target.getStore() == store && hiddenFrom(target, viewer)) hide.accept(target);
        }
    }
}
