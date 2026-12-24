package com.cookie.runecore.systems.ui;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Contrato do layout HudConcept.ui: IDs exigidos pelo RuneCoreHud e texturas
 * referenciadas devem existir na pasta do arquivo .ui.
 */
class HudConceptUiContractTest {

    private static final Path UI_DIR = Path.of("src/main/resources/Common/UI/Custom/HudConcept");
    private static final Path UI_FILE = UI_DIR.resolve("HudConcept.ui");

    /** Nós que o Java atualiza/consulta por seletor; não podem faltar nem duplicar. */
    private static final List<String> REQUIRED_IDS = requiredIds();

    private static List<String> requiredIds() {
        List<String> ids = new ArrayList<>();
        ids.add("CompassRoot");
        for (int i = 0; i <= 18; i++) ids.add("CompassLabel" + i);
        ids.add("BarsRoot");
        ids.add("HealthBar");
        ids.add("ManaBar");
        ids.add("SkillRoot");
        ids.add("SkillSword");
        ids.add("SkillCharge");
        for (String spell : new String[]{"fireball", "toxic_bolt", "frost_bolt", "mend", "entangling_roots", "toxic_spores", "lightning_shock", "ice_lance", "wind_blade", "corruption_orb", "healing_aura", "vulnerable_mark", "healing_totem", "slowness_totem", "chain_lightning", "frost_nova", "purify", "tornado", "blizzard", "thorns", "vine_prison", "fire_trap", "flamethrower", "summon", "void_portal"}) ids.add(HudConceptMath.spellNodeId(spell));
        ids.add("HotbarRoot");
        for (int n = 1; n <= 9; n++) ids.add("HotbarSlot" + n);
        ids.add("HotbarSlotZ");
        ids.add("HotbarSlotX");
        for (int n = 1; n <= 9; n++) ids.add("Active" + n);
        ids.add("SideNavRoot");
        ids.add("NavPrevSpell");
        ids.add("NavNextSpell");
        ids.add("NavSpellbook");
        ids.add("NavInventory");
        ids.add("NavMap");
        // Skin dourada do modo criativo
        ids.add("CompassMarkerLayer");
        ids.add("CompassMarker0");
        ids.add("CompassMarker11");
        ids.add("CompassSkinNormal");
        ids.add("CompassSkinCreative");
        ids.add("CreativeCompassLabel0");
        ids.add("CreativeCompassLabel18");
        ids.add("BarsNormal");
        ids.add("BarsCreative");
        ids.add("CreativeHealthBar");
        ids.add("CreativeManaBar");
        ids.add("SkillCircleNormal");
        ids.add("SkillCircleCreative");
        ids.add("SkillSwordCreative");
        ids.add("CreativeHotbarSkin");
        ids.add("CreativeKey1");
        ids.add("CreativeKeyX");
        ids.add("CreativeSideNav");
        ids.add("CreativeNavPrevSpell");
        ids.add("CreativeNavMap");
        // Feedback dos slots Z (utility) e X (tools)
        ids.add("ActiveZ");
        ids.add("ActiveX");
        for (int i = 0; i < HudConceptMath.UTILITY_WHEEL_SIZE; i++) {
            ids.add("UtilityPip" + i);
            ids.add("UtilityPip" + i + "On");
        }
        return List.copyOf(ids);
    }

    private static final Pattern DECLARED_ID = Pattern.compile("#([A-Za-z0-9]+)\\s*\\{");
    private static final Pattern TEXTURE_REF = Pattern.compile(
            "\\b(?:TexturePath|BarTexturePath|MaskTexturePath|SlotBackground|Background)\\s*:\\s*\"([^\"]+)\"");

    private static String readUi() throws Exception {
        assertTrue(Files.isRegularFile(UI_FILE), "HudConcept.ui não encontrado em " + UI_FILE);
        return Files.readString(UI_FILE);
    }

    @Test
    void todosOsIdsObrigatoriosExistemUmaUnicaVez() throws Exception {
        String ui = readUi();

        Set<String> declared = new LinkedHashSet<>();
        Set<String> duplicates = new LinkedHashSet<>();
        Matcher matcher = DECLARED_ID.matcher(ui);
        while (matcher.find()) {
            String id = matcher.group(1);
            if (!declared.add(id)) duplicates.add(id);
        }

        List<String> missing = new ArrayList<>();
        for (String id : REQUIRED_IDS) {
            if (!declared.contains(id)) missing.add("#" + id);
        }

        assertTrue(missing.isEmpty(), "IDs ausentes no HudConcept.ui: " + missing);
        assertTrue(duplicates.isEmpty(), "IDs duplicados no HudConcept.ui: " + duplicates);
    }

    @Test
    void todaTexturaReferenciadaExisteNaPastaDoUi() throws Exception {
        String ui = readUi();

        Set<String> refs = new LinkedHashSet<>();
        Matcher matcher = TEXTURE_REF.matcher(ui);
        while (matcher.find()) {
            refs.add(matcher.group(1));
        }

        // Sanidade: o layout tem várias texturas (bússola, barras, skill, slots, navegação).
        assertTrue(refs.size() >= 10, "poucas referências de textura encontradas: " + refs);

        List<String> problems = new ArrayList<>();
        for (String ref : refs) {
            if (ref.endsWith("@2x") || ref.contains("@2x.")) {
                problems.add(ref + " (referência @2x não deve aparecer no .ui)");
                continue;
            }
            if (ref.startsWith("/") || ref.contains("..") || ref.contains(":")) {
                problems.add(ref + " (deve ser relativo à pasta HudConcept/)");
                continue;
            }
            Path resolved = UI_DIR.resolve(ref).normalize();
            if (!Files.isRegularFile(resolved)) {
                problems.add(ref + " (arquivo ausente: " + resolved + ")");
            }
        }

        if (!problems.isEmpty()) {
            fail("Texturas inválidas/ausentes no HudConcept.ui: " + problems);
        }
    }

    @Test
    void navegacaoLateralUsaLosangosDaHotbarComIconesEncaixados() throws Exception {
        String ui = readUi();
        int sideStart = ui.indexOf("Group #SideNavRoot");
        int creativeStart = ui.indexOf("Group #CreativeSideNav");
        assertTrue(sideStart >= 0 && creativeStart > sideStart, "blocos da navegação lateral");
        String normalNav = ui.substring(sideStart, creativeStart);
        String creativeNav = ui.substring(creativeStart);

        for (String block : List.of(normalNav, creativeNav)) {
            assertFalse(block.contains("InputBindingBackground"), "nav não usa mais o quadrado de input binding");
            assertTrue(block.contains("Width: 68, Height: 68"), "cada losango da nav tem 68x68");
            assertTrue(block.contains("Left: 11, Top: 5, Width: 46, Height: 46"), "ícone encaixado dentro do losango");
        }
        assertTrue(normalNav.contains("Background: \"NavSlotDiamond.png\""));
        assertTrue(creativeNav.contains("Background: \"CreativeNavSlotDiamond.png\""));

        for (String asset : List.of("NavSlotDiamond", "CreativeNavSlotDiamond")) {
            for (int scale : List.of(1, 2)) {
                Path p = UI_DIR.resolve(asset + (scale == 2 ? "@2x" : "") + ".png");
                assertTrue(Files.isRegularFile(p), asset + " ausente");
                BufferedImage img = ImageIO.read(p.toFile());
                assertTrue(img != null && img.getWidth() == 68 * scale && img.getHeight() == 68 * scale,
                        asset + " deve ser " + (68 * scale) + "x" + (68 * scale));
            }
        }
    }

    @Test
    void semIncludesExternos() throws Exception {
        String ui = readUi();
        assertFalse(ui.contains("$"), "HudConcept.ui não deve usar includes/templates externos ($)");
    }
}
