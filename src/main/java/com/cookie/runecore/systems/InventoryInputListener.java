package com.cookie.runecore.systems;

import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.pages.InventoryConceptPage;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.event.events.player.PlayerInputActionEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Opens/toggles the RuneCore concept inventory from the custom input action
 * {@code RuneCore_OpenInventory} (default key I) and from the native {@code OpenInventory} action.
 */
public class InventoryInputListener {

    public static final String ACTION_OPEN = "RuneCore_OpenInventory";
    /** TAB fires both the native OpenInventory and our custom action; debounce the double event. */
    private static final long TOGGLE_DEBOUNCE_MS = 300L;
    private final Map<UUID, Long> lastToggle = new ConcurrentHashMap<>();

    public InventoryInputListener(EventRegistry eventRegistry) {
        eventRegistry.registerGlobal(PlayerInputActionEvent.Started.class, this::onInputAction);
    }

    private void onInputAction(PlayerInputActionEvent event) {
        if (event == null || event.getActionId() == null) return;
        String id = event.getActionId();
        if (!ACTION_OPEN.equals(id) && !"OpenInventory".equals(id)) return;
        PlayerRef playerRef = event.getPlayerRefComponent();
        if (playerRef == null || playerRef.getUuid() == null) return;
        try {
            Ref<EntityStore> ref = playerRef.getReference();
            if (ref != null && ref.isValid()) {
                Store<EntityStore> store = ref.getStore();
                if (store != null) {
                    PlayerDataComponent data = store.getComponent(ref, PlayerDataComponent.TYPE);
                    if (data != null && !data.isCustomUiEnabled()) return;
                }
            }
        } catch (RuntimeException ignored) {
        }
        long now = System.currentTimeMillis();
        Long previous = lastToggle.put(playerRef.getUuid(), now);
        if (previous != null && now - previous < TOGGLE_DEBOUNCE_MS) return;
        InventoryConceptPage.toggle(playerRef);
    }
}
