package com.cookie.runecore.content;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuneTextureAssetsTest {

    private static final List<Path> ITEM_JSONS = runeItems();

    private static List<Path> runeItems() {
        Path dir = Path.of("src/main/resources/Server/Item/Items/Custom");
        try (var stream = Files.list(dir)) {
            return stream
                    .filter(p -> {
                        String name = p.getFileName().toString();
                        return name.endsWith(".json")
                                && (name.startsWith("RuneCore_Rune_") || name.startsWith("RuneCore_Passive_"));
                    })
                    .sorted()
                    .toList();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    void all46RunesUseTheCorrectNativeModelAndAtlasDimensions() throws Exception {
        assertEquals(46, ITEM_JSONS.size());
        Set<String> hashes = new HashSet<>();
        for (Path itemPath : ITEM_JSONS) {
            JsonObject json = JsonParser.parseString(Files.readString(itemPath)).getAsJsonObject();
            String stem = itemPath.getFileName().toString().replaceFirst("\\.json$", "");
            String model = json.get("Model").getAsString();
            String slot = json.getAsJsonObject("Ability").get("Slot").getAsString();
            Path texturePath = Path.of("src/main/resources/Common", json.get("Texture").getAsString());
            assertTrue(Files.exists(texturePath), texturePath.toString());
            BufferedImage image = ImageIO.read(texturePath.toFile());
            assertNotNull(image, texturePath.toString());
            if ("Core".equals(slot)) {
                assertEquals("Items/Runes/Rune_Ability.blockymodel", model, stem);
                assertEquals(64, image.getWidth(), stem + " atlas width");
                assertEquals(64, image.getHeight(), stem + " atlas height");
            } else {
                assertEquals("Support", slot, stem);
                assertEquals("Items/Runes/Rune_Modifier.blockymodel", model, stem);
                assertEquals(96, image.getWidth(), stem + " atlas width");
                assertEquals(32, image.getHeight(), stem + " atlas height");
            }
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(texturePath));
            assertTrue(hashes.add(java.util.Arrays.toString(digest)), "duplicate rune texture " + stem);
        }
        assertTrue(Files.exists(Path.of("scripts/generate_rune_textures.py")));
    }

    @Test
    void texturesFollowRealAbilityAndModifierUvSilhouettesAndIncludeOverlayGlyphs() throws Exception {
        for (Path itemPath : ITEM_JSONS) {
            JsonObject json = JsonParser.parseString(Files.readString(itemPath)).getAsJsonObject();
            String stem = itemPath.getFileName().toString().replaceFirst("\\.json$", "");
            BufferedImage image = ImageIO.read(Path.of(
                    "src/main/resources/Common", json.get("Texture").getAsString()).toFile());
            String model = json.get("Model").getAsString();
            if (model.contains("Rune_Ability")) {
                // Native 64x64 Ability atlas: opaque stone body at top-left, a UV seam row at
                // y=8-9, and a 26x26 overlay glyph region at (4, 38).
                assertOpaque(image, 0, 0, stem);
                assertOpaque(image, 47, 15, stem);
                assertTransparent(image, 32, 0, stem);
                assertTransparent(image, 0, 8, stem);
                assertTransparent(image, 63, 63, stem);
                assertOverlayNonEmpty(image, 4, 38, 26, 26, stem);
                assertTransparent(image, 0, 63, stem);
            } else {
                // Native 96x32 Modifier atlas: body/octagon socket occupy x=0..57; the
                // standalone glow glyph overlays at (58, 0), and x>=84 stays unused/transparent.
                assertOpaque(image, 0, 0, stem);
                assertOpaque(image, 45, 13, stem);
                assertTransparent(image, 32, 0, stem);
                assertTransparent(image, 15, 17, stem);
                assertOverlayNonEmpty(image, 58, 0, 26, 26, stem);
                for (int y = 0; y < image.getHeight(); y++) {
                    for (int x = 84; x < image.getWidth(); x++) {
                        assertTransparent(image, x, y, stem);
                    }
                }
            }
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int alpha = (image.getRGB(x, y) >>> 24) & 0xFF;
                    assertTrue(alpha == 0 || alpha == 255,
                            stem + " has non-binary alpha at " + x + "," + y + ": " + alpha);
                }
            }
        }
    }

    private static void assertOpaque(BufferedImage image, int x, int y, String context) {
        int alpha = (image.getRGB(x, y) >>> 24) & 0xFF;
        assertEquals(255, alpha, context + " expected opaque at " + x + "," + y);
    }

    private static void assertTransparent(BufferedImage image, int x, int y, String context) {
        int alpha = (image.getRGB(x, y) >>> 24) & 0xFF;
        assertEquals(0, alpha, context + " expected transparent at " + x + "," + y);
    }

    private static void assertOverlayNonEmpty(BufferedImage image, int x0, int y0, int w, int h,
                                              String context) {
        int opaque = 0;
        for (int y = y0; y < y0 + h; y++) {
            for (int x = x0; x < x0 + w; x++) {
                if (((image.getRGB(x, y) >>> 24) & 0xFF) != 0) opaque++;
            }
        }
        assertTrue(opaque >= 20, context + " overlay glyph region is empty (" + opaque + ")");
    }
}
