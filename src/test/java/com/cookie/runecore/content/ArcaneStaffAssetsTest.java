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
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArcaneStaffAssetsTest {

    private static final Map<String, String[]> FACE_SIZES = Map.of(
            "front", new String[]{"x", "y"},
            "back", new String[]{"x", "y"},
            "left", new String[]{"z", "y"},
            "right", new String[]{"z", "y"},
            "top", new String[]{"x", "z"},
            "bottom", new String[]{"x", "z"});

    @Test
    void staffJsonKeepsItemizationAndUsesNativeStaffHoldContract() throws Exception {
        JsonObject json = parse("src/main/resources/Server/Item/Items/Custom/Itemization/RuneCore_Weapon_Arcane_Staff.json");
        assertEquals("Weapon_Staff_Wizard", json.get("Parent").getAsString());
        assertEquals("Staff", json.get("PlayerAnimationsId").getAsString());
        assertEquals("Staff_Primary", json.getAsJsonObject("Interactions").get("Primary").getAsString());
        assertEquals("Staff_Primary", json.getAsJsonObject("Interactions").get("Secondary").getAsString());
        assertEquals("Items/Animations/Dropped/Dropped_Diagonal_Left.blockyanim",
                json.get("DroppedItemAnimation").getAsString());
        assertEquals("Weapon", json.getAsJsonObject("Tags").getAsJsonArray("Type").get(0).getAsString());
        assertEquals("Staff", json.getAsJsonObject("Tags").getAsJsonArray("Family").get(0).getAsString());
        assertTrue(json.has("Weapon"));
        assertTrue(json.has("Itemization"), "itemization contract must remain");
        assertTrue(json.has("Recipe"), "recipe must remain");
        assertEquals("Items/Itemization/RuneCore_Arcane_Staff.blockymodel", json.get("Model").getAsString());
        assertEquals("Items/Itemization/RuneCore_Arcane_Staff_Texture.png", json.get("Texture").getAsString());
        assertEquals("Icons/Items/RuneCore/RuneAlchemy/RuneCore_Weapon_Arcane_Staff.png", json.get("Icon").getAsString());
        JsonObject iconProps = json.getAsJsonObject("IconProperties");
        assertEquals(0.23, iconProps.get("Scale").getAsDouble(), 0.001);
        assertEquals(45.0, iconProps.getAsJsonArray("Rotation").get(0).getAsDouble(), 0.001);
        assertEquals(-65.0, iconProps.getAsJsonArray("Translation").get(0).getAsDouble(), 0.001);
    }

    @Test
    void staffModelUsesNativeAttachmentScaleAndPackedUvAtlas() throws Exception {
        String raw = Files.readString(Path.of(
                "src/main/resources/Common/Items/Itemization/RuneCore_Arcane_Staff.blockymodel"));
        JsonObject doc = JsonParser.parseString(raw).getAsJsonObject();
        JsonArray roots = doc.getAsJsonArray("nodes");
        assertEquals(1, roots.size());
        JsonObject root = roots.get(0).getAsJsonObject();
        assertEquals("R-Attachment", root.get("name").getAsString());
        assertTrue(root.getAsJsonObject("shape").getAsJsonObject("settings").get("isPiece").getAsBoolean());
        JsonArray children = root.getAsJsonArray("children");
        Set<String> ids = new HashSet<>();
        ids.add(root.get("id").getAsString());
        Set<String> socketNames = new HashSet<>();
        int boxes = 0;
        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        double minZ = Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (JsonElement element : children) {
            JsonObject node = element.getAsJsonObject();
            assertTrue(ids.add(node.get("id").getAsString()), "duplicate node id");
            JsonObject shape = node.getAsJsonObject("shape");
            String type = shape.get("type").getAsString();
            JsonObject pos = node.getAsJsonObject("position");
            if ("none".equals(type)) {
                socketNames.add(node.get("name").getAsString());
                continue;
            }
            assertEquals("box", type);
            boxes++;
            JsonObject size = shape.getAsJsonObject("settings").getAsJsonObject("size");
            double sx = size.get("x").getAsDouble();
            double sy = size.get("y").getAsDouble();
            double sz = size.get("z").getAsDouble();
            double x = pos.get("x").getAsDouble();
            double y = pos.get("y").getAsDouble();
            double z = pos.get("z").getAsDouble();
            minX = Math.min(minX, x - sx / 2);
            maxX = Math.max(maxX, x + sx / 2);
            minY = Math.min(minY, y - sy / 2);
            maxY = Math.max(maxY, y + sy / 2);
            minZ = Math.min(minZ, z - sz / 2);
            maxZ = Math.max(maxZ, z + sz / 2);
            JsonObject layout = shape.getAsJsonObject("textureLayout");
            for (var entry : FACE_SIZES.entrySet()) {
                JsonObject face = layout.getAsJsonObject(entry.getKey());
                assertNotNull(face, entry.getKey());
                // Staff geometry is authored in native model units while the atlas
                // packs 2 pixels per authored unit.
                double sizeW = size.get(entry.getValue()[0]).getAsDouble();
                double sizeH = size.get(entry.getValue()[1]).getAsDouble();
                int w = (int) Math.round(sizeW * 2.0);
                int h = (int) Math.round(sizeH * 2.0);
                JsonObject offset = face.getAsJsonObject("offset");
                int ox = offset.get("x").getAsInt();
                int oy = offset.get("y").getAsInt();
                JsonObject mirror = face.getAsJsonObject("mirror");
                assertFalse(mirror.get("x").getAsBoolean(), "staff " + entry.getKey() + " mirror.x");
                assertFalse(mirror.get("y").getAsBoolean(), "staff " + entry.getKey() + " mirror.y");
                assertTrue(w > 0 && h > 0);
                assertTrue(ox >= 0 && oy >= 0 && ox + w <= 256 && oy + h <= 256,
                        "UV out of bounds: " + entry.getKey() + " " + ox + "," + oy + " " + w + "x" + h);
            }
        }
        assertEquals(18, boxes, "staff box count");
        assertTrue(socketNames.contains("Origin_Projectile"), "staff must expose Origin_Projectile");
        assertTrue(socketNames.contains("Origin_Item"), "staff must expose Origin_Item");
        double width = maxX - minX;
        double height = maxY - minY;
        double depth = maxZ - minZ;
        assertTrue(height >= 125 && height <= 155, "staff height should match native staffs (~140): " + height);
        assertTrue(width >= 20 && width <= 35, "staff width should match native staffs: " + width);
        assertTrue(depth >= 6 && depth <= 16, "staff depth should stay slender: " + depth);
        assertTrue(raw.matches("(?s).*\\\"name\\\": \\\"R-Attachment\\\".*"));
        assertTrue(Files.exists(Path.of("scripts/generate_arcane_staff_assets.py")));
        assertTrue(Files.readString(Path.of("scripts/generate_arcane_staff_assets.py")).contains("--check"));
    }

    @Test
    void staffTextureAndIconAreDistinctAndGalleryMatches() throws Exception {
        Path texture = Path.of("src/main/resources/Common/Items/Itemization/RuneCore_Arcane_Staff_Texture.png");
        BufferedImage atlas = ImageIO.read(texture.toFile());
        assertNotNull(atlas);
        assertEquals(256, atlas.getWidth());
        assertEquals(256, atlas.getHeight());
        long opaque = 0;
        for (int y = 0; y < atlas.getHeight(); y++) {
            for (int x = 0; x < atlas.getWidth(); x++) {
                if (((atlas.getRGB(x, y) >>> 24) & 0xFF) > 0) opaque++;
            }
        }
        assertTrue(opaque > 15_000, "staff atlas should be densely painted");
        Path icon = Path.of("src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Weapon_Arcane_Staff.png");
        Path gallery = Path.of("icons/runealchemy/RuneCore_Weapon_Arcane_Staff.png");
        BufferedImage image = ImageIO.read(icon.toFile());
        assertNotNull(image);
        assertEquals(64, image.getWidth());
        assertEquals(64, image.getHeight());
        assertArrayEquals(Files.readAllBytes(icon), Files.readAllBytes(gallery));
    }

    private static JsonObject parse(String path) throws Exception {
        return JsonParser.parseString(Files.readString(Path.of(path))).getAsJsonObject();
    }
}
