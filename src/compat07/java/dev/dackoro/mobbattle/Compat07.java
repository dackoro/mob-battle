package dev.dackoro.mobbattle;

import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.asset.type.model.config.Model;
import com.hypixel.hytale.server.core.asset.type.model.config.ModelAttachment;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import com.hypixel.hytale.server.npc.entities.PathManager;
import com.hypixel.hytale.server.npc.role.Role;
import org.joml.Vector3d;

/** {@link Compat} for server 0.7 (and 0.8.0-pre.1..4): NPC data on {@code NPCEntity}. Compiled against a 0.7 jar. */
final class Compat07 implements Compat {

    private final ComponentType<EntityStore, NPCEntity> type = NPCEntity.getComponentType();

    private NPCEntity npc(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc) {
        return acc.getComponent(ref, type);
    }

    @Override
    public String name() {
        return "0.7 (NPCEntity)";
    }

    @Override
    public ComponentType<EntityStore, ?> npcType() {
        return type;
    }

    @Override
    public Role role(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc) {
        NPCEntity n = npc(ref, acc);
        return n != null ? n.getRole() : null;
    }

    @Override
    public String roleName(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc) {
        NPCEntity n = npc(ref, acc);
        return n != null ? n.getRoleName() : null;
    }

    @Override
    public Vector3d leashPoint(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc) {
        NPCEntity n = npc(ref, acc);
        return n != null ? n.getLeashPoint() : null;
    }

    @Override
    public void setLeashPoint(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc, Vector3d point) {
        NPCEntity n = npc(ref, acc);
        if (n != null) n.setLeashPoint(point);
    }

    @Override
    public int spawnConfiguration(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc) {
        NPCEntity n = npc(ref, acc);
        return n != null ? n.getSpawnConfiguration() : Integer.MIN_VALUE;
    }

    @Override
    public void setSpawnConfiguration(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc, int index) {
        NPCEntity n = npc(ref, acc);
        if (n != null) n.setSpawnConfiguration(index);
    }

    @Override
    public PathManager pathManager(Ref<EntityStore> ref, ComponentAccessor<EntityStore> acc) {
        NPCEntity n = npc(ref, acc);
        return n != null ? n.getPathManager() : null;
    }

    @Override
    public boolean setAppearance(Ref<EntityStore> ref, String modelName, ComponentAccessor<EntityStore> acc) {
        return NPCEntity.setAppearance(ref, modelName, acc);
    }

    @Override
    public Model withLook(Model base, ModelAttachment[] attachments, String texture) {
        return new Model(base.getModelAssetId(), base.getScale(), base.getRandomAttachmentIds(), attachments,
                base.getBoundingBox(), base.getModel(), texture, base.getGradientSet(), base.getGradientId(),
                base.getEyeHeight(), base.getCrouchOffset(), base.getSittingOffset(), base.getSleepingOffset(),
                base.getAnimationSetMap(), base.getCamera(), base.getLight(), base.getParticles(), base.getTrails(),
                base.getPhysicsValues(), base.getDetailBoxes(), base.getPhobia(), base.getPhobiaModelAssetId());
    }
}
