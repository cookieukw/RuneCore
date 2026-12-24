package com.cookie.runecore.systems;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.ApplyLookType;
import com.hypixel.hytale.protocol.AttachedToType;
import com.hypixel.hytale.protocol.ClientCameraView;
import com.hypixel.hytale.protocol.Direction;
import com.hypixel.hytale.protocol.RotationType;
import com.hypixel.hytale.protocol.ServerCameraSettings;
import com.hypixel.hytale.protocol.packets.camera.SetServerCamera;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

/** Short, bounded camera impulse used when a spell successfully leaves the caster. */
public final class SpellCameraImpulse {
    private static final Map<UUID, Impulse> ACTIVE = new ConcurrentHashMap<>();
    private static final int DURATION_TICKS = 5;

    private record Impulse(Ref<EntityStore> ref, float pitch, float roll, int age) {}

    private SpellCameraImpulse() {}

    public static void trigger(Ref<EntityStore> ref, String spellId) {
        if (ref == null || !ref.isValid()) return;
        float strength = switch (spellId == null ? "" : spellId.toLowerCase()) {
            case "fireball", "lightning_shock", "chain_lightning", "flamethrower" -> 1.8f;
            case "frost_nova", "tornado", "void_portal" -> 1.2f;
            case "mend", "healing_aura", "purify" -> 0.35f;
            default -> 0.7f;
        };
        PlayerRef player = ref.getStore().getComponent(ref, PlayerRef.getComponentType());
        if (player == null) return;
        ACTIVE.put(player.getUuid(),
                new Impulse(ref, -strength, strength * 0.45f, 0));
    }

    public static void tick() {
        for (Map.Entry<UUID, Impulse> entry : new ArrayList<>(ACTIVE.entrySet())) {
            UUID id = entry.getKey();
            Impulse impulse = entry.getValue();
            Ref<EntityStore> ref = impulse.ref();
            PlayerRef player = ref.isValid()
                    ? ref.getStore().getComponent(ref, PlayerRef.getComponentType()) : null;
            if (player == null || impulse.age() >= DURATION_TICKS) {
                if (player != null) player.getPacketHandler().write(
                        new SetServerCamera(ClientCameraView.Custom, false, null));
                ACTIVE.remove(id);
                continue;
            }
            float falloff = 1.0f - impulse.age() / (float) DURATION_TICKS;
            ServerCameraSettings settings = new ServerCameraSettings();
            settings.rotation = new Direction(0.0f, impulse.pitch() * falloff, impulse.roll() * falloff);
            settings.rotationType = RotationType.Custom;
            settings.applyLookType = ApplyLookType.LocalPlayerLookOrientation;
            settings.rotationLerpSpeed = 1.0f;
            settings.attachedToType = AttachedToType.LocalPlayer;
            settings.eyeOffset = true;
            settings.isFirstPerson = true;
            player.getPacketHandler().write(new SetServerCamera(ClientCameraView.Custom, true, settings));
            ACTIVE.put(id, new Impulse(ref, impulse.pitch(), impulse.roll(), impulse.age() + 1));
        }
    }
}
