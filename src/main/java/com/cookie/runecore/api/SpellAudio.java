package com.cookie.runecore.api;

import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3d;

/** Small guarded helper for world-space spell audio using native SoundEvent assets. */
public final class SpellAudio {

    private SpellAudio() {}

    public static void play(Store<EntityStore> store, String soundEventId, Vector3d position) {
        if (store == null || soundEventId == null || soundEventId.isBlank() || position == null) return;
        try {
            SoundEvent event = SoundEvent.getAssetMap().getAsset(soundEventId);
            int index = SoundEvent.getAssetMap().getIndex(soundEventId);
            if (event == null || index <= 0) {
                String namespaced = "runecore:" + soundEventId;
                event = SoundEvent.getAssetMap().getAsset(namespaced);
                index = SoundEvent.getAssetMap().getIndex(namespaced);
            }
            if (event == null || index <= 0) return;
            SoundUtil.playSoundEvent3d(index, SoundCategory.SFX, position, store);
        } catch (RuntimeException | LinkageError ignored) {
            // Audio must never abort gameplay effects.
        }
    }
}
