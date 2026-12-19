package dev.dackoro.mobbattle;

/**
 * Registers the systems that keep entities out of some players' view: a mob losing a copied skin
 * ({@link SkinRespawn}) and players watching a battle (BattleWatch.watcherBodies). Server 0.7 to 0.8.0-pre.7 do it in
 * {@code EntityTrackerSystems.FIND_VISIBLE_ENTITIES_GROUP} (compat07: SkinRespawnSystem, WatcherHideSystem); 0.8.0-pre.8
 * removed that group for {@code EntityVisibilityFilter} systems (compat08: Visibility08). Picked by whether that filter
 * class exists, apart from {@link Compat} (pre.7 already had NPCComponent but not the filters).
 */
interface Visibility {

    void register(MobBattlePlugin plugin);

    static void registerAll(MobBattlePlugin plugin) {
        String impl;
        try {
            Class.forName("com.hypixel.hytale.server.core.modules.entity.tracker.EntityVisibilityFilter", false,
                    Visibility.class.getClassLoader());
            impl = "dev.dackoro.mobbattle.Visibility08";
        } catch (ClassNotFoundException e) {
            impl = "dev.dackoro.mobbattle.Visibility07";
        }
        try {
            ((Visibility) Class.forName(impl).getDeclaredConstructor().newInstance()).register(plugin);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Mob Battle: no visibility layer " + impl, e);
        }
    }
}
