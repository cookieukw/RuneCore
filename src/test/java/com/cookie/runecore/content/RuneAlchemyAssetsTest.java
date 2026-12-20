package com.cookie.runecore.content;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuneAlchemyAssetsTest {

    private static final List<String> AUGMENT_SUFFIXES = List.of(
            "AddAffix", "RerollAffix", "RerollValues", "UpgradeRank", "UpgradeTier");

    private static final Map<String, String[]> FACE_SIZES = Map.of(
            "front", new String[]{"x", "y"},
            "back", new String[]{"x", "y"},
            "left", new String[]{"z", "y"},
            "right", new String[]{"z", "y"},
            "top", new String[]{"x", "z"},
            "bottom", new String[]{"x", "z"});

    @Test
    void armorAndOrphanGearSetsAreRemovedWhileStaffAndAugmentsRemain() throws Exception {
        Path itemDir = Path.of("src/main/resources/Server/Item/Items/Custom/Itemization");
        try (var stream = Files.list(itemDir)) {
            List<String> names = stream.map(p -> p.getFileName().toString()).toList();
            assertFalse(names.stream().anyMatch(n -> n.startsWith("RuneCore_Armor_")), "armor items must stay removed");
            assertTrue(names.contains("RuneCore_Weapon_Arcane_Staff.json"));
            for (String suffix : AUGMENT_SUFFIXES) {
                assertTrue(names.contains("RuneCore_Augment_" + suffix + ".json"), suffix);
            }
            assertTrue(names.contains("RuneCore_Enchanting_Bench.json"));
        }
        Path gearSets = Path.of("src/main/resources/Server/Itemization/GearSets");
        if (Files.exists(gearSets)) {
            try (var stream = Files.list(gearSets)) {
                assertEquals(0, stream.count(), "orphan RuneCore gear sets must be removed");
            }
        }
        assertTrue(Files.exists(Path.of("src/main/resources/Server/Itemization/AffixPools/RuneCore_Pool_Arcane.json")));
        assertTrue(Files.exists(Path.of("src/main/resources/Server/Itemization/ItemTiers/RuneCore_Tier_III.json")));
    }

    @Test
    void augmentModelAndFiveTexturesUsePackedPerFaceUvAndMatchingIcons() throws Exception {
        validateModelAndAtlas(
                "src/main/resources/Common/Items/Itemization/RuneCore_Augment.blockymodel",
                6, 256, 256);
        Set<String> hashes = new HashSet<>();
        for (String suffix : AUGMENT_SUFFIXES) {
            JsonObject json = parse("src/main/resources/Server/Item/Items/Custom/Itemization/RuneCore_Augment_"
                    + suffix + ".json");
            assertEquals(0.2, json.get("Scale").getAsDouble(), 0.0001, suffix + " model scale");
            assertEquals("Items/Itemization/RuneCore_Augment.blockymodel", json.get("Model").getAsString());
            String texture = "src/main/resources/Common/" + json.get("Texture").getAsString();
            BufferedImage atlas = ImageIO.read(Path.of(texture).toFile());
            assertNotNull(atlas, texture);
            assertEquals(256, atlas.getWidth(), suffix);
            assertEquals(256, atlas.getHeight(), suffix);
            assertTrue(opaquePixels(atlas) > 10_000, suffix + " atlas should be densely painted");
            hashes.add(digest(Path.of(texture)));
            assertIconAndGalleryMatch(json, suffix);
        }
        assertEquals(AUGMENT_SUFFIXES.size(), hashes.size(), "augment textures must be visually distinct");
    }

    @Test
    void benchModelAndTextureUsePackedPerFaceUvAndMatchingIcon() throws Exception {
        validateModelAndAtlas(
                "src/main/resources/Common/Blocks/Itemization/RuneCore_Enchanting_Bench.blockymodel",
                20, 512, 512);
        JsonObject json = parse("src/main/resources/Server/Item/Items/Custom/Itemization/RuneCore_Enchanting_Bench.json");
        JsonObject block = json.getAsJsonObject("BlockType");
        assertEquals(0.5, block.get("CustomModelScale").getAsDouble(), 0.0001);
        assertEquals("Blocks/Itemization/RuneCore_Enchanting_Bench.blockymodel", block.get("CustomModel").getAsString());
        JsonObject textureEntry = block.getAsJsonArray("CustomModelTexture").get(0).getAsJsonObject();
        String texture = "src/main/resources/Common/" + textureEntry.get("Texture").getAsString();
        BufferedImage atlas = ImageIO.read(Path.of(texture).toFile());
        assertNotNull(atlas, texture);
        assertEquals(512, atlas.getWidth());
        assertEquals(512, atlas.getHeight());
        assertTrue(opaquePixels(atlas) > 30_000, "bench atlas should be densely painted");
        assertEquals("OpenItemizationBench", block.getAsJsonObject("Interactions").getAsJsonObject("Use")
                .getAsJsonArray("Interactions").get(0).getAsJsonObject().get("Type").getAsString());
        assertIconAndGalleryMatch(json, "Enchanting_Bench");
        double[] bounds = effectiveModelBounds(
                "src/main/resources/Common/Blocks/Itemization/RuneCore_Enchanting_Bench.blockymodel",
                block.get("CustomModelScale").getAsDouble());
        assertTrue(bounds[0] >= 60 && bounds[0] <= 68, "bench width should match native benches (~64): " + bounds[0]);
        assertTrue(bounds[1] >= 48 && bounds[1] <= 56, "bench height should match native benches (~53): " + bounds[1]);
        assertTrue(bounds[2] >= 30 && bounds[2] <= 38, "bench depth should match native benches (~32): " + bounds[2]);
    }

    private static void validateModelAndAtlas(String modelPath, int expectedBoxes, int atlasW, int atlasH)
            throws Exception {
        JsonObject doc = JsonParser.parseString(Files.readString(Path.of(modelPath))).getAsJsonObject();
        JsonArray roots = doc.getAsJsonArray("nodes");
        assertEquals(1, roots.size(), modelPath);
        JsonArray boxes = roots.get(0).getAsJsonObject().getAsJsonArray("children");
        assertEquals(expectedBoxes, boxes.size(), modelPath);
        int faces = 0;
        for (JsonElement element : boxes) {
            JsonObject shape = element.getAsJsonObject().getAsJsonObject("shape");
            assertEquals("box", shape.get("type").getAsString());
            JsonObject size = shape.getAsJsonObject("settings").getAsJsonObject("size");
            JsonObject layout = shape.getAsJsonObject("textureLayout");
            for (var entry : FACE_SIZES.entrySet()) {
                JsonObject face = layout.getAsJsonObject(entry.getKey());
                assertNotNull(face, entry.getKey());
                int w = size.get(entry.getValue()[0]).getAsInt();
                int h = size.get(entry.getValue()[1]).getAsInt();
                JsonObject offset = face.getAsJsonObject("offset");
                int x = offset.get("x").getAsInt();
                int y = offset.get("y").getAsInt();
                assertTrue(w > 0 && h > 0, "face size");
                assertTrue(x >= 0 && y >= 0 && x + w <= atlasW && y + h <= atlasH,
                        "UV out of bounds: " + entry.getKey() + " " + x + "," + y + " " + w + "x" + h);
                faces++;
            }
        }
        assertEquals(expectedBoxes * 6, faces);
        String script = Files.readString(Path.of("scripts/generate_itemization_assets.py"));
        assertTrue(script.contains("--check"));
    }

    private static void assertIconAndGalleryMatch(JsonObject json, String context) throws Exception {
        String iconRel = json.get("Icon").getAsString();
        String iconName = Path.of(iconRel).getFileName().toString();
        Path icon = Path.of("src/main/resources/Common", iconRel);
        Path gallery = Path.of("icons/runealchemy", iconName);
        assertTrue(Files.exists(icon), icon.toString());
        assertTrue(Files.exists(gallery), gallery.toString());
        BufferedImage image = ImageIO.read(icon.toFile());
        assertNotNull(image, icon.toString());
        assertEquals(64, image.getWidth(), context);
        assertEquals(64, image.getHeight(), context);
        assertArrayEquals(Files.readAllBytes(icon), Files.readAllBytes(gallery), context + " gallery copy");
    }

    private static JsonObject parse(String path) throws Exception {
        return JsonParser.parseString(Files.readString(Path.of(path))).getAsJsonObject();
    }

    static double[] effectiveModelBounds(String modelPath, double modelScale) throws Exception {
        JsonObject doc = parse(modelPath);
        JsonArray boxes = doc.getAsJsonArray("nodes").get(0).getAsJsonObject().getAsJsonArray("children");
        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        double minZ = Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (JsonElement element : boxes) {
            JsonObject node = element.getAsJsonObject();
            JsonObject shape = node.getAsJsonObject("shape");
            if (!"box".equals(shape.get("type").getAsString())) continue;
            JsonObject pos = node.getAsJsonObject("position");
            JsonObject size = shape.getAsJsonObject("settings").getAsJsonObject("size");
            double x = pos.get("x").getAsDouble();
            double y = pos.get("y").getAsDouble();
            double z = pos.get("z").getAsDouble();
            double sx = size.get("x").getAsDouble();
            double sy = size.get("y").getAsDouble();
            double sz = size.get("z").getAsDouble();
            minX = Math.min(minX, x - sx / 2); maxX = Math.max(maxX, x + sx / 2);
            minY = Math.min(minY, y - sy / 2); maxY = Math.max(maxY, y + sy / 2);
            minZ = Math.min(minZ, z - sz / 2); maxZ = Math.max(maxZ, z + sz / 2);
        }
        return new double[]{(maxX - minX) * modelScale, (maxY - minY) * modelScale, (maxZ - minZ) * modelScale};
    }

    private static long opaquePixels(BufferedImage image) {
        long opaque = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (((image.getRGB(x, y) >>> 24) & 0xFF) > 0) opaque++;
            }
        }
        return opaque;
    }

    private static String digest(Path path) throws Exception {
        return Base64.getEncoder().encodeToString(
                MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(path)));
    }
}
