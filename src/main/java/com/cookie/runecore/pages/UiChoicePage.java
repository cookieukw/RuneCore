package com.cookie.runecore.pages;

import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.systems.ui.RuneCoreHudManager;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.util.Locale;

/**
 * First-join prompt asking whether the player wants the RuneCore custom UI or the base game UI.
 * The choice is persisted in {@link PlayerDataComponent#isCustomUiEnabled()} and
 * {@link PlayerDataComponent#isCustomUiChosen()}; dismissing with ESC keeps the current state
 * and asks again on the next world join.
 */
public class UiChoicePage extends InteractiveCustomUIPage<UiChoicePage.PageEvent> {

    private static final String UI = "Pages/UiChoice.ui";

    public UiChoicePage(@Nonnull PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismiss, PageEvent.CODEC);
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref,
                      @Nonnull UICommandBuilder builder,
                      @Nonnull UIEventBuilder events,
                      @Nonnull Store<EntityStore> store) {
        builder.append(UI);
        builder.set("#ChoiceTitle.Text", UiText.tr(playerRef, "runecore.ui.choice.title"));
        builder.set("#ChoiceBody.Text", UiText.tr(playerRef, "runecore.ui.choice.body"));
        builder.set("#UseModLabel.Text", UiText.tr(playerRef, "runecore.ui.choice.use_mod"));
        builder.set("#UseBaseLabel.Text", UiText.tr(playerRef, "runecore.ui.choice.use_base"));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#UseModButton",
                EventData.of("Action", "mod"));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#UseBaseButton",
                EventData.of("Action", "base"));
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref,
                                @Nonnull Store<EntityStore> store,
                                @Nonnull PageEvent event) {
        if (event == null || event.action == null) return;
        String action = event.action.toLowerCase(Locale.ROOT);
        boolean useMod;
        if (action.equals("mod")) {
            useMod = true;
        } else if (action.equals("base")) {
            useMod = false;
        } else {
            return;
        }
        PlayerDataComponent data = store.getComponent(ref, PlayerDataComponent.TYPE);
        if (data == null) data = store.ensureAndGetComponent(ref, PlayerDataComponent.TYPE);
        data.setCustomUiEnabled(useMod);
        data.setCustomUiChosen(true);
        RuneCoreHudManager manager = RuneCoreHudManager.get();
        if (manager != null) {
            manager.applyCustomUiPreference(ref, store, playerRef, useMod);
        }
        playerRef.sendMessage(Message.translation(useMod
                ? "runecore.ui.mode.mod"
                : "runecore.ui.mode.base"));
        close();
    }

    /** Event payload sent by the two choice buttons. */
    public static final class PageEvent {
        public static final BuilderCodec<PageEvent> CODEC = BuilderCodec
                .builder(PageEvent.class, PageEvent::new)
                .append(new KeyedCodec<String>("Action", Codec.STRING),
                        (e, v) -> e.action = v, e -> e.action)
                .add()
                .build();

        private String action;

        public PageEvent() {}
    }
}
