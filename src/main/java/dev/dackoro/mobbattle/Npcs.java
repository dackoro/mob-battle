package dev.dackoro.mobbattle;

import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.entities.PathManager;
import com.hypixel.hytale.server.npc.role.Role;
import org.joml.Vector3d;

/**
 * Everything the mod reads from or writes to an NPC's own data (role, role name, leash, spawn configuration, path),
 * the same on server 0.7 and 0.8 (see {@link Compat}). Never use {@code NPCEntity} directly: in 0.8 it is an empty
 * deprecated shell and its data lives on {@code NPCComponent}. Every method takes a null or invalid ref and returns
 * null / false for a non-NPC.
 */
public final class Npcs {

    private Npcs() {
    }

    /** The component type every NPC has: use it as a system's query for "every NPC". */
    public static ComponentType<EntityStore, ?> type() {
        return Compat.INSTANCE.npcType();
    }

    public static boolean isNpc(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc) {
        return ref != null && ref.isValid() && acc.getComponent(ref, Compat.INSTANCE.npcType()) != null;
    }

    public static Role role(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc) {
        return ref != null && ref.isValid() ? Compat.INSTANCE.role(ref, acc) : null;
    }

    public static String roleName(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc) {
        return ref != null && ref.isValid() ? Compat.INSTANCE.roleName(ref, acc) : null;
    }

    public static Vector3d leashPoint(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc) {
        return ref != null && ref.isValid() ? Compat.INSTANCE.leashPoint(ref, acc) : null;
    }

    public static void setLeashPoint(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc, Vector3d point) {
        if (ref != null && ref.isValid()) Compat.INSTANCE.setLeashPoint(ref, acc, point);
    }

    public static int spawnConfiguration(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc) {
        return ref != null && ref.isValid() ? Compat.INSTANCE.spawnConfiguration(ref, acc) : Integer.MIN_VALUE;
    }

    public static void setSpawnConfiguration(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc, int index) {
        if (ref != null && ref.isValid()) Compat.INSTANCE.setSpawnConfiguration(ref, acc, index);
    }

    public static PathManager pathManager(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc) {
        return ref != null && ref.isValid() ? Compat.INSTANCE.pathManager(ref, acc) : null;
    }

    /** Puts the model asset {@code modelName} on the NPC as its role would (vanilla setAppearance). */
    public static boolean setAppearance(Ref<EntityStore> ref, String modelName, ComponentAccessor<EntityStore> acc) {
        return ref != null && ref.isValid() && Compat.INSTANCE.setAppearance(ref, modelName, acc);
    }
}
