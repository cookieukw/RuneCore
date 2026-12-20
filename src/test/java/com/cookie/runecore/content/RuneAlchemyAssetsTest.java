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
                6, 256, 256, "R-Attachment", true, 5.0);
        Set<String> hashes = new HashSet<>();
        for (String suffix : AUGMENT_SUFFIXES) {
            JsonObject json = parse("src/main/resources/Server/Item/Items/Custom/Itemization/RuneCore_Augment_"
                    + suffix + ".json");
            assertEquals(1.0, json.get("Scale").getAsDouble(), 0.0001, suffix + " baked item scale");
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
    void augmentModelUsesNativeHeldUnitsAndGroundedPivot() throws Exception {
        JsonObject doc = parse("src/main/resources/Common/Items/Itemization/RuneCore_Augment.blockymodel");
        JsonObject root = doc.getAsJsonArray("nodes").get(0).getAsJsonObject();
        assertEquals("R-Attachment", root.get("name").getAsString());
        assertTrue(root.getAsJsonObject("shape").getAsJsonObject("settings")
                .get("isPiece").getAsBoolean());
        double[] bounds = modelBounds(root);
        assertTrue(bounds[1] >= -0.01 && bounds[1] <= 0.05,
                "augment lowest vertex must sit on the hand origin: " + bounds[1]);
        double width = bounds[3] - bounds[0];
        double height = bounds[4] - bounds[1];
        double depth = bounds[5] - bounds[2];
        assertTrue(height >= 9 && height <= 15, "augment must be held-item sized, not 4x raw: " + height);
        assertTrue(width >= 9 && width <= 15, "augment width: " + width);
        assertTrue(depth >= 4 && depth <= 9, "augment depth: " + depth);
    }

    @Test
    void benchModelAndTextureUsePackedPerFaceUvAndMatchingIcon() throws Exception {
        validateModelAndAtlas(
                "src/main/resources/Common/Blocks/Itemization/RuneCore_Enchanting_Bench.blockymodel",
                19, 512, 512, "bench_root", false, 1.0);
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

    private static void validateModelAndAtlas(String modelPath, int expectedBoxes, int atlasW, int atlasH,
                                              String expectedRoot, boolean expectPiece,
                                              double pixelsPerModelUnit) throws Exception {
        JsonObject doc = JsonParser.parseString(Files.readString(Path.of(modelPath))).getAsJsonObject();
        JsonArray roots = doc.getAsJsonArray("nodes");
        assertEquals(1, roots.size(), modelPath);
        JsonObject root = roots.get(0).getAsJsonObject();
        assertEquals(expectedRoot, root.get("name").getAsString(), modelPath + " root");
        assertEquals(expectPiece, root.getAsJsonObject("shape").getAsJsonObject("settings")
                .get("isPiece").getAsBoolean(), modelPath + " piece flag");
        JsonArray boxes = root.getAsJsonArray("children");
        int boxCount = 0;
        int faces = 0;
        for (JsonElement element : boxes) {
            JsonObject shape = element.getAsJsonObject().getAsJsonObject("shape");
            if ("none".equals(shape.get("type").getAsString())) {
                continue; // Empty anchor/placeholder nodes carry no geometry or UVs.
            }
            assertEquals("box", shape.get("type").getAsString());
            boxCount++;
            JsonObject size = shape.getAsJsonObject("settings").getAsJsonObject("size");
            JsonObject layout = shape.getAsJsonObject("textureLayout");
            for (var entry : FACE_SIZES.entrySet()) {
                JsonObject face = layout.getAsJsonObject(entry.getKey());
                assertNotNull(face, entry.getKey());
                double sizeW = size.get(entry.getValue()[0]).getAsDouble();
                double sizeH = size.get(entry.getValue()[1]).getAsDouble();
                int w = (int) Math.round(sizeW * pixelsPerModelUnit);
                int h = (int) Math.round(sizeH * pixelsPerModelUnit);
                JsonObject offset = face.getAsJsonObject("offset");
                int x = offset.get("x").getAsInt();
                int y = offset.get("y").getAsInt();
                JsonObject mirror = face.getAsJsonObject("mirror");
                assertFalse(mirror.get("x").getAsBoolean(), modelPath + " " + entry.getKey() + " mirror.x must be false");
                assertFalse(mirror.get("y").getAsBoolean(), modelPath + " " + entry.getKey() + " mirror.y must be false");
                assertTrue(w > 0 && h > 0, "face size");
                assertTrue(x >= 0 && y >= 0 && x + w <= atlasW && y + h <= atlasH,
                        "UV out of bounds: " + entry.getKey() + " " + x + "," + y + " " + w + "x" + h);
                faces++;
            }
        }
        assertEquals(expectedBoxes, boxCount, modelPath);
        assertEquals(expectedBoxes * 6, faces);
        String script = Files.readString(Path.of("scripts/generate_itemization_assets.py"));
        assertTrue(script.contains("--check"));
    }

    private static double[] modelBounds(JsonObject root) {
        double[] bounds = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE,
                -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (JsonElement element : root.getAsJsonArray("children")) {
            JsonObject node = element.getAsJsonObject();
            JsonObject shape = node.getAsJsonObject("shape");
            if (!"box".equals(shape.get("type").getAsString())) continue;
            JsonObject size = shape.getAsJsonObject("settings").getAsJsonObject("size");
            JsonObject pos = node.getAsJsonObject("position");
            JsonObject ori = node.getAsJsonObject("orientation");
            double[] q = {ori.get("x").getAsDouble(), ori.get("y").getAsDouble(),
                    ori.get("z").getAsDouble(), ori.get("w").getAsDouble()};
            double hx = size.get("x").getAsDouble() / 2;
            double hy = size.get("y").getAsDouble() / 2;
            double hz = size.get("z").getAsDouble() / 2;
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sy = -1; sy <= 1; sy += 2) {
                    for (int sz = -1; sz <= 1; sz += 2) {
                        double[] r = rotate(q, new double[]{sx * hx, sy * hy, sz * hz});
                        double[] w = {r[0] + pos.get("x").getAsDouble(),
                                r[1] + pos.get("y").getAsDouble(),
                                r[2] + pos.get("z").getAsDouble()};
                        for (int i = 0; i < 3; i++) {
                            bounds[i] = Math.min(bounds[i], w[i]);
                            bounds[i + 3] = Math.max(bounds[i + 3], w[i]);
                        }
                    }
                }
            }
        }
        return bounds;
    }

    private static double[] rotate(double[] q, double[] v) {
        double qx = q[0], qy = q[1], qz = q[2], qw = q[3];
        double vx = v[0], vy = v[1], vz = v[2];
        double cx = qy * vz - qz * vy;
        double cy = qz * vx - qx * vz;
        double cz = qx * vy - qy * vx;
        double tx = cx + qw * vx;
        double ty = cy + qw * vy;
        double tz = cz + qw * vz;
        return new double[]{
                vx + 2.0 * (qy * tz - qz * ty),
                vy + 2.0 * (qz * tx - qx * tz),
                vz + 2.0 * (qx * ty - qy * tx)
        };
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
