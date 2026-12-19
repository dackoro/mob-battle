package dev.dackoro.mobbattle;

import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.asset.type.model.config.Model;
import com.hypixel.hytale.server.core.asset.type.model.config.ModelAttachment;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.entities.PathManager;
import com.hypixel.hytale.server.npc.role.Role;
import org.joml.Vector3d;

/**
 * The calls whose API differs between server 0.7 and 0.8, so one jar runs on both. Two implementations, each in
 * its own source set compiled against its own server jar (build.gradle.kts): {@code Compat07} (src/compat07, NPC
 * data on {@code NPCEntity}) and {@code Compat08} (src/compat08, NPC data on {@code NPCComponent}, added in
 * 0.8.0-pre.5..7, while {@code NPCEntity} became an empty deprecated shell). The one for the running server is
 * picked once, by whether {@code NPCComponent} exists. Use it through {@link Npcs} and {@link #INSTANCE}.
 */
interface Compat {

    Compat INSTANCE = load();

    private static Compat load() {
        String impl;
        try {
            Class.forName("com.hypixel.hytale.server.npc.components.NPCComponent", false, Compat.class.getClassLoader());
            impl = "dev.dackoro.mobbattle.Compat08";
        } catch (ClassNotFoundException e) {
            impl = "dev.dackoro.mobbattle.Compat07";
        }
        try {
            return (Compat) Class.forName(impl).getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Mob Battle: no server compatibility layer " + impl, e);
        }
    }

    /** Short name for logs, e.g. "0.8 (NPCComponent)". */
    String name();

    /** The component every NPC carries: the type to query NPC systems on and to tell an NPC apart. */
    ComponentType<EntityStore, ?> npcType();

    Role role(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc);

    String roleName(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc);

    Vector3d leashPoint(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc);

    void setLeashPoint(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc, Vector3d point);

    /** {@link Integer#MIN_VALUE} when there is none or it is not an NPC. */
    int spawnConfiguration(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc);

    void setSpawnConfiguration(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc, int index);

    PathManager pathManager(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc);

    /** Vanilla's static {@code setAppearance(ref, modelName, accessor)}. */
    boolean setAppearance(Ref<EntityStore> ref, String modelName, ComponentAccessor<EntityStore> acc);

    /** A copy of {@code base} with other attachments and main texture (Model's long constructor differs per version). */
    Model withLook(Model base, ModelAttachment[] attachments, String texture);
}
