package dev.dackoro.mobbattle;

/** {@link Visibility} for server 0.7 to 0.8.0-pre.7: systems in EntityTrackerSystems.FIND_VISIBLE_ENTITIES_GROUP. */
final class Visibility07 implements Visibility {

    @Override
    public void register(MobBattlePlugin plugin) {
        plugin.getEntityStoreRegistry().registerSystem(new SkinRespawnSystem());
        plugin.getEntityStoreRegistry().registerSystem(new WatcherHideSystem());
    }
}
