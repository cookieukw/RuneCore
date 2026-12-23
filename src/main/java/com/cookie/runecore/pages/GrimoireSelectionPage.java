package com.cookie.runecore.pages;

import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runemagic.GrimoireFeedback;
import com.cookie.runemagic.GrimoireSpellState;
import com.cookie.runemagic.GrimoireUnlocks;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.Value;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * Native interactive grimoire spell selector. Selecting a row writes the same persistent
 * {@link PlayerDataComponent} state used by commands and casting, sends localized feedback,
 * and updates the highlighted row/current selection without closing the page.
 */
public class GrimoireSelectionPage extends InteractiveCustomUIPage<GrimoireSelectionPage.PageEvent> {

    private static final String PAGE_UI = "Pages/GrimoireSpellSelector.ui";
    private static final String ROW_UI = "Pages/GrimoireSpellRow.ui";
    private static final Value<String> DEFAULT_ROW_STYLE =
            Value.ref(ROW_UI, "DefaultRowStyle");
    private static final Value<String> SELECTED_ROW_STYLE =
            Value.ref(ROW_UI, "SelectedRowStyle");

    private final String itemId;
    private final List<String> spells;

    public GrimoireSelectionPage(@Nonnull PlayerRef playerRef, String itemId, @Nonnull List<String> spells) {
        super(playerRef, CustomPageLifetime.CanDismiss, PageEvent.CODEC);
        this.itemId = itemId;
        this.spells = List.copyOf(spells);
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref,
                      @Nonnull UICommandBuilder builder,
                      @Nonnull UIEventBuilder events,
                      @Nonnull Store<EntityStore> store) {
        builder.append(PAGE_UI);
        builder.set("#PageTitle.Text", UiText.tr(playerRef, "runecore.grimoire.ui.title"));
        builder.set("#Hint.Text", UiText.tr(playerRef, "runecore.grimoire.ui.hint"));
        builder.set("#DoneButton.Text", UiText.tr(playerRef, "runecore.grimoire.ui.close"));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#DoneButton",
                EventData.of("Action", "close"));
        boolean canAbsorb = itemId != null;
        builder.set("#AbsorbButton.Visible", canAbsorb);
        builder.set("#AbsorbButton.Text", UiText.tr(playerRef, "runecore.grimoire.ui.absorb"));
        if (canAbsorb) {
            events.addEventBinding(CustomUIEventBindingType.Activating, "#AbsorbButton",
                    EventData.of("Action", "absorb"));
        }

        PlayerDataComponent data = store.getComponent(ref, PlayerDataComponent.TYPE);
        int selectedIndex = GrimoireSpellState.selectedIndex(data, spells.size());

        builder.clear("#SpellList");
        for (int i = 0; i < spells.size(); i++) {
            String spellId = spells.get(i);
            String row = "#SpellList[" + i + "]";
            builder.append("#SpellList", ROW_UI);
            builder.set(row + " #Index.Text", UiText.tr(playerRef, "runecore.grimoire.ui.index", "index", i + 1));
            builder.set(row + " #SpellName.Text", spellId);
            var spell = com.cookie.runecore.system.RuneCore.get().getSpell(spellId);
            builder.set(row + " #Mana.Text", UiText.tr(playerRef, "runecore.grimoire.ui.mana",
                    "mana", GrimoireFeedback.manaCost(spell)));
            builder.set(row + " #Cooldown.Text", UiText.tr(playerRef, "runecore.grimoire.ui.cooldown",
                    "cooldown", GrimoireFeedback.cooldownText(spell)));
            events.addEventBinding(CustomUIEventBindingType.Activating, row,
                    EventData.of("Index", String.valueOf(i)));
        }
        applySelectionState(builder, selectedIndex);
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref,
                                @Nonnull Store<EntityStore> store,
                                @Nonnull PageEvent event) {
        if (event == null) return;
        if (event.action != null && !event.action.isBlank()) {
            if ("close".equalsIgnoreCase(event.action)) {
                close();
                return;
            }
            if ("absorb".equalsIgnoreCase(event.action)) {
                PlayerDataComponent data = store.getComponent(ref, PlayerDataComponent.TYPE);
                if (data == null) data = store.ensureAndGetComponent(ref, PlayerDataComponent.TYPE);
                GrimoireUnlocks.AbsorbResult result = GrimoireUnlocks.absorbHeld(store, ref, data);
                switch (result.status()) {
                    case ABSORBED -> {
                        playerRef.sendMessage(Message.translation("runecore.grimoire.absorbed")
                                .param("grimoire", result.itemId() == null ? "" : result.itemId()));
                        close();
                    }
                    case ALREADY_UNLOCKED -> playerRef.sendMessage(Message.translation("runecore.grimoire.already_unlocked")
                            .param("grimoire", result.itemId() == null ? "" : result.itemId()));
                    case NO_GRIMOIRE -> playerRef.sendMessage(Message.translation("runecore.grimoire.no_grimoire"));
                    case EMPTY -> playerRef.sendMessage(Message.translation("runecore.grimoire.usage"));
                }
                return;
            }
        }
        if (event.index == null || event.index.isBlank()) return;
        int index;
        try {
            index = Integer.parseInt(event.index.trim());
        } catch (NumberFormatException ignored) {
            return;
        }
        PlayerDataComponent data = store.getComponent(ref, PlayerDataComponent.TYPE);
        if (data == null) {
            data = store.ensureAndGetComponent(ref, PlayerDataComponent.TYPE);
        }
        if (!GrimoireSpellState.selectSpell(data, spells, index)) return;
        if (itemId != null) data.setActiveGrimoireId(itemId);
        GrimoireFeedback.sendSelected(playerRef, spells, index);

        UICommandBuilder update = new UICommandBuilder();
        UIEventBuilder events = new UIEventBuilder();
        applySelectionState(update, index);
        sendUpdate(update, events, false);
    }

    private void applySelectionState(UICommandBuilder builder, int selectedIndex) {
        if (selectedIndex >= 0 && selectedIndex < spells.size()) {
            builder.set("#CurrentSelection.Text", UiText.tr(playerRef, "runecore.grimoire.ui.current_selected",
                    "spell", spells.get(selectedIndex),
                    "index", selectedIndex + 1,
                    "total", spells.size()));
        } else {
            builder.set("#CurrentSelection.Text", UiText.tr(playerRef, "runecore.grimoire.ui.current_none"));
        }
        for (int i = 0; i < spells.size(); i++) {
            String row = "#SpellList[" + i + "]";
            boolean selected = i == selectedIndex;
            builder.set(row + ".Style", selected ? SELECTED_ROW_STYLE : DEFAULT_ROW_STYLE);
            builder.set(row + " #Action.Text", UiText.tr(playerRef, selected
                    ? "runecore.grimoire.ui.selected"
                    : "runecore.grimoire.ui.select"));
        }
    }


    /** Event payload sent by the selector's row and close button bindings. */
    public static final class PageEvent {
        public static final BuilderCodec<PageEvent> CODEC = BuilderCodec
                .builder(PageEvent.class, PageEvent::new)
                .append(new KeyedCodec<String>("Action", Codec.STRING),
                        (e, v) -> e.action = v, e -> e.action)
                .add()
                .append(new KeyedCodec<String>("Index", Codec.STRING),
                        (e, v) -> e.index = v, e -> e.index)
                .add()
                .build();

        private String action;
        private String index;

        public PageEvent() {}

        public String getAction() { return action; }
        public String getIndex() { return index; }
    }
}
