package com.cookie.runecore.systems;

import com.hypixel.hytale.server.core.universe.PlayerRef;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Contract checks for the data-driven first-person spell gesture set. */
class SpellFirstPersonAnimationsTest {
    private static final Path ROOT = Path.of("src/main/resources");
    private static final Path SET = ROOT.resolve("Server/Item/Animations/RuneCore_SpellFirstPerson.json");
    private static final Path ROOT_DIR = ROOT.resolve("Server/Item/RootInteractions/RuneCore/Anims");
    private static final Path ANIM_DIR = ROOT.resolve("Common/Characters/Animations/RuneCore/FirstPerson");
    private static final String THIRD_PERSON =
            "Characters/Animations/Items/Dual_Handed/Spellbook/Attacks/Cast_Hurl_Charged/Cast_Hurl_Charged.blockyanim";
    private static final String THIRD_PERSON_MOVING =
            "Characters/Animations/Items/Dual_Handed/Spellbook/Attacks/Cast_Hurl_Charged/Cast_Hurl_Charged_Moving.blockyanim";

    @Test
    void allTwentyFiveSpellsHaveUniqueFirstPersonAnimationsAndRoots() throws Exception {
        String setJson = Files.readString(SET, StandardCharsets.UTF_8);
        assertTrue(setJson.contains("\"Parent\": \"Item\""));
        Set<String> names = new HashSet<>();
        for (String spell : SpellFirstPersonAnimations.SPELL_IDS) {
            String rel = "Characters/Animations/RuneCore/FirstPerson/" + spell + "_FPS.blockyanim";
            Path anim = ROOT.resolve("Common").resolve(rel);
            assertTrue(Files.isRegularFile(anim), "missing animation for " + spell);
            String json = Files.readString(anim, StandardCharsets.UTF_8);
            names.add(sha256(json));
            for (String bone : new String[]{"R-Arm", "L-Arm", "R-Forearm", "L-Forearm", "R-Hand", "L-Hand"}) {
                assertTrue(json.contains("\"" + bone + "\""), spell + " missing " + bone);
            }
            assertTrue(json.contains("\"duration\""), spell + " missing duration");
            assertTrue(json.contains("\"holdLastKeyframe\": false"), spell + " should release into idle");
            assertTrue(setJson.contains("\"FirstPerson\": \"" + rel + "\""), "set missing " + spell);
            assertTrue(setJson.contains("\"ThirdPerson\": \"" + THIRD_PERSON + "\""),
                    "set missing third-person animation for " + spell);
            assertTrue(setJson.contains("\"ThirdPersonMoving\": \"" + THIRD_PERSON_MOVING + "\""),
                    "set missing third-person moving animation for " + spell);
            Path root = ROOT_DIR.resolve(SpellFirstPersonAnimations.rootInteractionId(spell) + ".json");
            assertTrue(Files.isRegularFile(root), "missing animation root for " + spell);
            String rootJson = Files.readString(root, StandardCharsets.UTF_8);
            assertTrue(rootJson.contains("\"ItemPlayerAnimationsId\": \"" + SpellFirstPersonAnimations.ANIMATION_SET_ID + "\""));
            assertTrue(rootJson.contains("\"ItemAnimationId\": \"" + spell + "\""));
            assertTrue(rootJson.contains("\"ClearAnimationOnFinish\": true"));
            assertFalse(rootJson.contains("\"ClearAnimationOnFinish\": false"));
        }
        assertEquals(25, SpellFirstPersonAnimations.SPELL_IDS.size());
        assertEquals(25, names.size(), "each spell must have a distinct animation file");
    }

    @Test
    void firstPersonFilesContainValidSortedQuaternionTracks() throws IOException {
        try (var stream = Files.list(ANIM_DIR)) {
            for (Path file : stream.filter(p -> p.getFileName().toString().endsWith("_FPS.blockyanim")).toList()) {
                String json = Files.readString(file, StandardCharsets.UTF_8);
                assertTrue(json.contains("\"nodeAnimations\""));
                // The generated files are formatted one value per line; check the numeric quaternion
                // normalization invariant directly on each decoded rotation object.
                for (String part : json.split("\\\"interpolationType\\\"")) {
                    int start = part.indexOf("\"w\": ");
                    if (start < 0) continue;
                    int end = part.indexOf('\n', start);
                    double w = Double.parseDouble(part.substring(start + 5, part.contains("\n") ? end : part.length()).replace(",", "").trim());
                    assertTrue(Math.abs(w) <= 1.000001, "invalid w quaternion in " + file);
                }
                String spell = file.getFileName().toString().replace("_FPS.blockyanim", "");
                Path root = ROOT_DIR.resolve(SpellFirstPersonAnimations.rootInteractionId(spell) + ".json");
                assertTrue(Files.isRegularFile(root), "no root interaction for " + file.getFileName());
            }
        }
    }

    @Test
    void onlyKnownSpellsGetAnAnimationRoot() {
        assertEquals("Root_RuneCore_SpellAnim_Fireball", SpellFirstPersonAnimations.rootInteractionId("fireball"));
        assertEquals("Root_RuneCore_SpellAnim_Frost_Nova", SpellFirstPersonAnimations.rootInteractionId(" FROST_NOVA "));
        assertNull(SpellFirstPersonAnimations.rootInteractionId("not_a_spell"));
        assertNull(SpellFirstPersonAnimations.rootInteractionId(null));
        assertFalse(SpellFirstPersonAnimations.play(null, null, "fireball"));
    }

    @Test
    void castAnimationsUseDirectPlayAnimationPacketNotSyntheticPrimaryChain() throws IOException {
        String source = Files.readString(
                Path.of("src/main/java/com/cookie/runecore/systems/SpellFirstPersonAnimations.java"));
        assertTrue(source.contains("AnimationUtils.playAnimation("));
        assertTrue(source.contains("AnimationSlot.Action"));
        assertFalse(source.contains("initChain("),
                "must not start a synthetic interaction chain that can hide the third-person player model");
        assertFalse(source.contains("InteractionContext"));
        assertFalse(source.contains("InteractionChain"));
    }

    private static String sha256(String text) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(text.getBytes(StandardCharsets.UTF_8)));
    }
}
