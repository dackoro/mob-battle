package dev.dackoro.mobbattle;

import com.hypixel.hytale.protocol.Color;
import com.hypixel.hytale.protocol.DebugShape;
import com.hypixel.hytale.protocol.Direction;
import com.hypixel.hytale.protocol.Position;
import com.hypixel.hytale.protocol.packets.player.DisplayDebug;
import com.hypixel.hytale.protocol.packets.world.SpawnParticleSystem;
import org.joml.Vector3fc;

/**
 * Packets whose full constructor changes between server versions (0.8 added a field to each), built with the empty
 * constructor and their public fields instead, so one jar runs on 0.7 and 0.8. The new fields stay at their
 * defaults (null).
 */
final class Packets {

    private Packets() {
    }

    /** A particle system at a position (0.8's attachedChunkGridNetworkId, for systems on a boat, stays null). */
    static SpawnParticleSystem particles(String id, Position position, Direction rotation, float scale, Color color,
                                         float maxDuration) {
        SpawnParticleSystem p = new SpawnParticleSystem();
        p.particleSystemId = id;
        p.position = position;
        p.rotation = rotation;
        p.scale = scale;
        p.color = color;
        p.maxDuration = maxDuration;
        return p;
    }

    /** A debug shape (0.8's text label stays null). */
    static DisplayDebug debug(DebugShape shape, float[] matrix, Vector3fc color, float time, byte flags,
                              float[] frustumProjection, float opacity) {
        DisplayDebug d = new DisplayDebug();
        d.shape = shape;
        d.matrix = matrix;
        d.color = color;
        d.time = time;
        d.flags = flags;
        d.frustumProjection = frustumProjection;
        d.opacity = opacity;
        return d;
    }
}
