package dev.dackoro.mobbattle;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.server.core.modules.entity.component.Spectating;
import com.hypixel.hytale.server.core.modules.entity.tracker.EntityVisibilityFilter;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

/**
 * {@link Visibility} for server 0.8.0-pre.8 on: two {@code EntityVisibilityFilter} systems, the API that replaced
 * FIND_VISIBLE_ENTITIES_GROUP (CollectVisible asks every registered filter, for each viewer it {@code appliesTo}, about
 * each target matching the filter's query: {@code isHidden} keeps it out of that viewer's view). The query decides
 * which entities the tracker lists for a filter on every tick, so each one is kept narrow.
 */
final class Visibility08 implements Visibility {

    @Override
    public void register(MobBattlePlugin plugin) {
        plugin.getEntityStoreRegistry().registerSystem(new SkinRespawnFilter());
        plugin.getEntityStoreRegistry().registerSystem(new WatcherHideFilter());
    }

    /** {@link SkinRespawn}: only NPCs lose a copied skin (players keep their own). */
    static final class SkinRespawnFilter extends EntityVisibilityFilter {

        @Override
        public Query<EntityStore> getQuery() {
            return Npcs.type();
        }

        @Override
        public boolean appliesTo(ArchetypeChunk<EntityStore> viewerChunk, int viewerIndex, CommandBuffer<EntityStore> buffer) {
            return SkinRespawn.any();
        }

        @Override
        public boolean isHidden(ArchetypeChunk<EntityStore> viewerChunk, int viewerIndex, Ref<EntityStore> target,
                                CommandBuffer<EntityStore> buffer) {
            return SkinRespawn.hiddenFrom(target, viewerChunk.getReferenceTo(viewerIndex));
        }
    }

    /**
     * Players watching a battle (/mobbattle watch) are seen by nobody else. The game hides spectators only from
     * players who are not spectating (SpectatorSystems.HideFromNonSpectators), so two players watching saw each
     * other's body standing among the fighters (playtest, 2026-10-29).
     */
    static final class WatcherHideFilter extends EntityVisibilityFilter {

        @Override
        public Query<EntityStore> getQuery() {
            return Spectating.getComponentType();
        }

        @Override
        public boolean appliesTo(ArchetypeChunk<EntityStore> viewerChunk, int viewerIndex, CommandBuffer<EntityStore> buffer) {
            return BattleWatch.any();
        }

        @Override
        public boolean isHidden(ArchetypeChunk<EntityStore> viewerChunk, int viewerIndex, Ref<EntityStore> target,
                                CommandBuffer<EntityStore> buffer) {
            // never a player's own entity: their client would lose itself
            return !target.equals(viewerChunk.getReferenceTo(viewerIndex))
                    && BattleWatch.watcherBodies(target.getStore()).contains(target);
        }
    }
}
