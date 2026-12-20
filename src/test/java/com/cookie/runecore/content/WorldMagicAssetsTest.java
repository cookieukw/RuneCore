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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldMagicAssetsTest {

    private static final Map<String, String[]> FACE_SIZES = Map.of(
            "front", new String[]{"x", "y"},
            "back", new String[]{"x", "y"},
            "left", new String[]{"z", "y"},
            "right", new String[]{"z", "y"},
            "top", new String[]{"x", "z"},
            "bottom", new String[]{"x", "z"});

    private static final Map<String, Integer> ARTIFACT_BOXES = new LinkedHashMap<>() {{
        put("EmberHeart", 7);
        put("FrostSigil", 11);
        put("GaleFeather", 12);
        put("VoidEye", 9);
    }};

    private static final Map<String, Integer> WORLD_RUNE_BOXES = new LinkedHashMap<>() {{
        put("Ember", 6);
        put("Frost", 7);
        put("Storm", 6);
        put("Void", 6);
    }};

    @Test
    void artifactsUseDedicatedModelsAtlasesAndIcons() throws Exception {
        Set<String> textureHashes = new HashSet<>();
        Set<String> iconHashes = new HashSet<>();
        for (var entry : ARTIFACT_BOXES.entrySet()) {
            String name = entry.getKey();
            JsonObject json = parse("src/main/resources/Server/Item/Items/Custom/World/RuneCore_Artifact_"
                    + name + ".json");
            assertEquals("Items/World/RuneCore_Artifact_" + name + ".blockymodel",
                    json.get("Model").getAsString(), name + " dedicated model");
            assertEquals("Items/World/RuneCore_Artifact_" + name + "_Texture.png",
                    json.get("Texture").getAsString(), name + " texture");
            assertEquals("Icons/Items/RuneCore/WorldMagic/RuneCore_Artifact_" + name + ".png",
                    json.get("Icon").getAsString(), name + " icon");
            assertEquals(1.0, json.get("Scale").getAsDouble(), 0.0001, name + " baked item scale");
            assertEquals("RuneCore_GenericItemUse", json.getAsJsonObject("Interactions")
                    .get("Primary").getAsString(), name + " primary interaction");
            assertEquals("RuneCore_GenericItemUse", json.getAsJsonObject("Interactions")
                    .get("Secondary").getAsString(), name + " secondary interaction");
            assertTrue(json.has("Recipe"), name + " recipe must remain");
            assertEquals(1, json.get("MaxStack").getAsInt(), name + " max stack");

            validateModelAndAtlas("src/main/resources/Common/Items/World/RuneCore_Artifact_"
                    + name + ".blockymodel", entry.getValue(), 256, 256, "R-Attachment", true, 5.0);
            String texture = "src/main/resources/Common/" + json.get("Texture").getAsString();
            BufferedImage atlas = ImageIO.read(Path.of(texture).toFile());
            assertNotNull(atlas, texture);
            assertEquals(256, atlas.getWidth(), name + " atlas width");
            assertEquals(256, atlas.getHeight(), name + " atlas height");
            assertTrue(opaquePixels(atlas) > 2_000, name + " atlas should be densely painted");
            textureHashes.add(digest(Path.of(texture)));
            assertIconAndGalleryMatch(json, "icons/worldmagic", "Artifact_" + name, iconHashes);
        }
        assertEquals(ARTIFACT_BOXES.size(), textureHashes.size(), "artifact textures must be distinct");
        assertFalse(Files.exists(Path.of("src/main/resources/Common/Items/World/RuneCore_Artifact.blockymodel")),
                "old shared artifact model must be removed");
    }

    @Test
    void worldRunesUseDedicatedModelsAtlasesAndIcons() throws Exception {
        Set<String> textureHashes = new HashSet<>();
        Set<String> iconHashes = new HashSet<>();
        for (var entry : WORLD_RUNE_BOXES.entrySet()) {
            String name = entry.getKey();
            JsonObject json = parse("src/main/resources/Server/Item/Items/Custom/World/RuneCore_WorldRune_"
                    + name + ".json");
            assertEquals("Items/World/RuneCore_WorldRune_" + name + ".blockymodel",
                    json.get("Model").getAsString(), name + " dedicated model");
            assertEquals("Items/World/RuneCore_WorldRune_" + name + "_Texture.png",
                    json.get("Texture").getAsString(), name + " texture");
            assertEquals("Icons/Items/RuneCore/WorldMagic/RuneCore_WorldRune_" + name + ".png",
                    json.get("Icon").getAsString(), name + " icon");
            assertEquals(1.0, json.get("Scale").getAsDouble(), 0.0001, name + " baked item scale");
            assertEquals(5, json.get("MaxStack").getAsInt(), name + " max stack");
            assertEquals("RuneCore_GenericItemUse", json.getAsJsonObject("Interactions")
                    .get("Primary").getAsString(), name + " primary interaction");
            assertEquals("RuneCore_GenericItemUse", json.getAsJsonObject("Interactions")
                    .get("Secondary").getAsString(), name + " secondary interaction");
            assertTrue(json.has("Recipe"), name + " recipe must remain");

            validateModelAndAtlas("src/main/resources/Common/Items/World/RuneCore_WorldRune_"
                    + name + ".blockymodel", entry.getValue(), 256, 256, "R-Attachment", true, 5.0);
            String texture = "src/main/resources/Common/" + json.get("Texture").getAsString();
            BufferedImage atlas = ImageIO.read(Path.of(texture).toFile());
            assertNotNull(atlas, texture);
            assertEquals(256, atlas.getWidth(), name + " atlas width");
            assertEquals(256, atlas.getHeight(), name + " atlas height");
            assertTrue(opaquePixels(atlas) > 2_000, name + " atlas should be densely painted");
            textureHashes.add(digest(Path.of(texture)));
            assertIconAndGalleryMatch(json, "icons/worldmagic", "WorldRune_" + name, iconHashes);
        }
        assertEquals(WORLD_RUNE_BOXES.size(), textureHashes.size(), "world rune textures must be distinct");
    }

    @Test
    void runeAltarUsesPackedModelAtlasAndPreservesInteraction() throws Exception {
        JsonObject json = parse("src/main/resources/Server/Item/Items/Custom/World/RuneCore_RuneAltar.json");
        JsonObject block = json.getAsJsonObject("BlockType");
        assertEquals("Blocks/RuneAltar.blockymodel", block.get("CustomModel").getAsString());
        assertEquals(0.5, block.get("CustomModelScale").getAsDouble(), 0.0001, "2x altar model scale");
        JsonArray textures = block.getAsJsonArray("CustomModelTexture");
        assertEquals(1, textures.size());
        assertEquals("Blocks/RuneAltar_texture.png",
                textures.get(0).getAsJsonObject().get("Texture").getAsString());
        assertEquals("RuneCore_UseAltar", block.getAsJsonObject("Interactions").getAsJsonObject("Use")
                .getAsJsonArray("Interactions").get(0).getAsJsonObject().get("Type").getAsString());
        assertTrue(json.has("Recipe"), "altar recipe must remain");
        assertEquals("Icons/Items/RuneCore/WorldMagic/RuneCore_RuneAltar.png", json.get("Icon").getAsString());

        validateModelAndAtlas("src/main/resources/Common/Blocks/RuneAltar.blockymodel", 21, 512, 512,
                "altar_root", false, 1.0);
        BufferedImage atlas = ImageIO.read(Path.of("src/main/resources/Common/Blocks/RuneAltar_texture.png").toFile());
        assertNotNull(atlas);
        assertEquals(512, atlas.getWidth());
        assertEquals(512, atlas.getHeight());
        assertTrue(opaquePixels(atlas) > 30_000, "altar atlas should be densely painted");
        assertIconAndGalleryMatch(json, "icons/worldmagic", "RuneAltar", new HashSet<>());
        double[] bounds = effectiveModelBounds(
                "src/main/resources/Common/Blocks/RuneAltar.blockymodel",
                block.get("CustomModelScale").getAsDouble());
        assertTrue(bounds[0] >= 66 && bounds[0] <= 74, "altar width should match native arcane benches (~70): " + bounds[0]);
        assertTrue(bounds[1] >= 56 && bounds[1] <= 68, "altar height should match native arcane benches (~62): " + bounds[1]);
        assertTrue(bounds[2] >= 36 && bounds[2] <= 44, "altar depth should stay bench-like (~40): " + bounds[2]);
    }

    @Test
    void heldArtifactsAndWorldRunesUseBakedNativeUnitsAndGroundedPivot() throws Exception {
        for (String name : ARTIFACT_BOXES.keySet()) {
            assertHeldItemBounds("src/main/resources/Common/Items/World/RuneCore_Artifact_" + name
                    + ".blockymodel", 8.0, 15.0);
        }
        for (String name : WORLD_RUNE_BOXES.keySet()) {
            assertHeldItemBounds("src/main/resources/Common/Items/World/RuneCore_WorldRune_" + name
                    + ".blockymodel", 8.0, 13.0);
        }
    }

    @Test
    void runeAltarGeometryIsSolidAndHasNoCoplanarOverlappingFaces() throws Exception {
        JsonObject doc = parse("src/main/resources/Common/Blocks/RuneAltar.blockymodel");
        JsonObject root = doc.getAsJsonArray("nodes").get(0).getAsJsonObject();
        JsonArray boxes = root.getAsJsonArray("children");
        assertEquals(21, boxes.size());
        double scale = 0.5;
        List<double[]> axisAligned = new java.util.ArrayList<>();
        List<String> names = new java.util.ArrayList<>();
        for (JsonElement element : boxes) {
            JsonObject box = element.getAsJsonObject();
            JsonObject shape = box.getAsJsonObject("shape");
            JsonObject size = shape.getAsJsonObject("settings").getAsJsonObject("size");
            JsonObject pos = box.getAsJsonObject("position");
            double sx = size.get("x").getAsDouble() * scale;
            double sy = size.get("y").getAsDouble() * scale;
            double sz = size.get("z").getAsDouble() * scale;
            double x = pos.get("x").getAsDouble() * scale;
            double y = pos.get("y").getAsDouble() * scale;
            double z = pos.get("z").getAsDouble() * scale;
            assertTrue(Math.min(sx, Math.min(sy, sz)) >= 0.99,
                    box.get("name").getAsString() + " must be at least 1 unit thick");
            assertTrue(y - sy / 2 >= -0.001, box.get("name").getAsString() + " extends below ground");
            JsonObject ori = box.getAsJsonObject("orientation");
            boolean axisAlignedBox = Math.abs(ori.get("x").getAsDouble()) < 1e-6
                    && Math.abs(ori.get("y").getAsDouble()) < 1e-6
                    && Math.abs(ori.get("z").getAsDouble()) < 1e-6;
            if (axisAlignedBox) {
                names.add(box.get("name").getAsString());
                axisAligned.add(new double[]{x - sx / 2, y - sy / 2, z - sz / 2,
                        x + sx / 2, y + sy / 2, z + sz / 2});
            }
        }
        for (int i = 0; i < axisAligned.size(); i++) {
            double[] a = axisAligned.get(i);
            for (int j = i + 1; j < axisAligned.size(); j++) {
                double[] b = axisAligned.get(j);
                for (int axis = 0; axis < 3; axis++) {
                    int[] other = new int[2];
                    int k = 0;
                    for (int c = 0; c < 3; c++) if (c != axis) other[k++] = c;
                    for (double fa : new double[]{a[axis], a[axis + 3]}) {
                        for (double fb : new double[]{b[axis], b[axis + 3]}) {
                            if (Math.abs(fa - fb) >= 1e-6) continue;
                            boolean overlaps = true;
                            for (int c : other) {
                                if (Math.min(a[c + 3], b[c + 3]) - Math.max(a[c], b[c]) <= 1e-6) {
                                    overlaps = false;
                                }
                            }
                            assertFalse(overlaps, "coplanar overlapping faces between "
                                    + names.get(i) + " and " + names.get(j) + " axis " + axis);
                        }
                    }
                }
            }
        }
    }

    @Test
    void allWorldMagicIconsAreDistinctAndGeneratorIsRepeatable() throws Exception {
        Set<String> hashes = new HashSet<>();
        for (String name : ARTIFACT_BOXES.keySet()) {
            hashes.add(digest(Path.of("src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_Artifact_"
                    + name + ".png")));
        }
        for (String name : WORLD_RUNE_BOXES.keySet()) {
            hashes.add(digest(Path.of("src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_WorldRune_"
                    + name + ".png")));
        }
        hashes.add(digest(Path.of("src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_RuneAltar.png")));
        assertEquals(9, hashes.size(), "all 9 World Magic icons must be visually distinct");
        String script = Files.readString(Path.of("scripts/generate_artifact_assets.py"));
        assertTrue(script.contains("--check"), "generator must support --check");
        assertTrue(script.contains("RuneCore_WorldRune_"), "generator must own world rune assets");
        assertTrue(script.contains("RuneCore_RuneAltar"), "generator must own altar assets");
    }

    private static void validateModelAndAtlas(String modelPath, int expectedBoxes, int atlasW, int atlasH,
                                               String expectedRoot, boolean expectPiece,
                                               double pixelsPerModelUnit) throws Exception {
        JsonObject doc = JsonParser.parseString(Files.readString(Path.of(modelPath))).getAsJsonObject();
        assertFalse(Pattern.compile(":\\s*-0\\.0\\s*[,}\\n]").matcher(Files.readString(Path.of(modelPath))).find(),
                modelPath + " must not serialize negative zero coordinates");
        JsonArray roots = doc.getAsJsonArray("nodes");
        assertEquals(1, roots.size(), modelPath);
        JsonObject root = roots.get(0).getAsJsonObject();
        assertEquals(expectedRoot, root.get("name").getAsString(), modelPath + " root");
        assertEquals(expectPiece, root.getAsJsonObject("shape").getAsJsonObject("settings")
                .get("isPiece").getAsBoolean(), modelPath + " root piece flag");
        JsonArray boxes = root.getAsJsonArray("children");
        assertEquals(expectedBoxes, boxes.size(), modelPath);
        Set<String> ids = new HashSet<>();
        ids.add(root.get("id").getAsString());
        int faces = 0;
        for (JsonElement element : boxes) {
            JsonObject box = element.getAsJsonObject();
            assertTrue(ids.add(box.get("id").getAsString()), "duplicate node id in " + modelPath);
            JsonObject shape = box.getAsJsonObject("shape");
            assertEquals("box", shape.get("type").getAsString());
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
                assertFalse(mirror.get("x").getAsBoolean(),
                        modelPath + " " + box.get("name").getAsString() + "/" + entry.getKey() + " mirror.x");
                assertFalse(mirror.get("y").getAsBoolean(),
                        modelPath + " " + box.get("name").getAsString() + "/" + entry.getKey() + " mirror.y");
                assertTrue(w > 0 && h > 0, "face size");
                assertTrue(x >= 0 && y >= 0 && x + w <= atlasW && y + h <= atlasH,
                        "UV out of bounds: " + entry.getKey() + " " + x + "," + y + " " + w + "x" + h);
                faces++;
            }
        }
        assertEquals(expectedBoxes * 6, faces);
    }

    private static void assertHeldItemBounds(String modelPath, double minHeight, double maxHeight)
            throws Exception {
        JsonObject doc = parse(modelPath);
        JsonObject root = doc.getAsJsonArray("nodes").get(0).getAsJsonObject();
        assertEquals("R-Attachment", root.get("name").getAsString(), modelPath);
        assertTrue(root.getAsJsonObject("shape").getAsJsonObject("settings").get("isPiece").getAsBoolean());
        double[] bounds = modelBounds(root);
        assertTrue(bounds[1] >= -0.02 && bounds[1] <= 0.05,
                modelPath + " lowest vertex must be grounded at pivot: " + bounds[1]);
        double height = bounds[4] - bounds[1];
        double width = bounds[3] - bounds[0];
        double depth = bounds[5] - bounds[2];
        assertTrue(height >= minHeight && height <= maxHeight,
                modelPath + " held height must be native item units: " + height);
        assertTrue(width >= 7 && width <= 16, modelPath + " held width: " + width);
        assertTrue(depth >= 1 && depth <= 8, modelPath + " held depth: " + depth);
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

    private static void assertIconAndGalleryMatch(JsonObject json, String galleryDir, String context,
                                                  Set<String> iconHashes) throws Exception {
        String iconRel = json.get("Icon").getAsString();
        String iconName = Path.of(iconRel).getFileName().toString();
        Path icon = Path.of("src/main/resources/Common", iconRel);
        Path gallery = Path.of(galleryDir, iconName);
        assertTrue(Files.exists(icon), icon.toString());
        assertTrue(Files.exists(gallery), gallery.toString());
        BufferedImage image = ImageIO.read(icon.toFile());
        assertNotNull(image, icon.toString());
        assertEquals(64, image.getWidth(), context);
        assertEquals(64, image.getHeight(), context);
        assertArrayEquals(Files.readAllBytes(icon), Files.readAllBytes(gallery), context + " gallery copy");
        iconHashes.add(digest(icon));
    }

    private static JsonObject parse(String path) throws Exception {
        return JsonParser.parseString(Files.readString(Path.of(path))).getAsJsonObject();
    }

    private static double[] effectiveModelBounds(String modelPath, double modelScale) throws Exception {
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
