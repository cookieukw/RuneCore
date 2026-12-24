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
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Contracts for the rebuilt 3D projectile models, atlases, hitboxes and spawn offsets. */
class ProjectileAssetContractTest {

    private static final int ATLAS = 512;
    // Model boxes are authored at 4x units with 1 model unit == 1 atlas pixel,
    // then rendered at native 0.25 projectile scale (UseModelScale).
    private static final int PIXELS_PER_UNIT = 1;
    private static final double RENDER_SCALE = 0.25;
    private static final List<String> NAMES = List.of(
            "Fireball", "Toxic_Bolt", "Frost_Bolt", "Ice_Lance", "Wind_Blade", "Corruption_Orb");
    private static final Set<String> FACES = Set.of("front", "back", "left", "right", "top", "bottom");

    private static JsonObject json(String path) throws Exception {
        return JsonParser.parseString(Files.readString(Path.of(path))).getAsJsonObject();
    }

    private static JsonObject config(String name) throws Exception {
        return json("src/main/resources/Server/ProjectileConfigs/RuneCore/RuneCore_" + name + ".json");
    }

    private static JsonObject wrapper(String name) throws Exception {
        return json("src/main/resources/Server/Models/Projectiles/RuneCore/RuneCore_" + name + ".json");
    }

    private static JsonObject model(String name) throws Exception {
        return json("src/main/resources/Common/VFX/Projectiles/RuneCore_" + name + ".blockymodel");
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

    private static double[] xy(JsonObject o, double fallback) {
        return new double[]{o.has("x") ? o.get("x").getAsDouble() : fallback,
                o.has("y") ? o.get("y").getAsDouble() : fallback};
    }

    @Test
    void projectileModelsArePacked3dBoxesWithValidAtlasLayouts() throws Exception {
        for (String name : NAMES) {
            JsonObject doc = model(name);
            assertEquals("auto", doc.get("lod").getAsString(), name);
            JsonObject root = doc.getAsJsonArray("nodes").get(0).getAsJsonObject();
            assertEquals("RuneCore_" + name, root.get("name").getAsString(), name);
            JsonArray children = root.getAsJsonArray("children");
            assertTrue(children.size() >= 10, name + " should be a multi-box 3D model, got " + children.size());

            BufferedImage texture = ImageIO.read(
                    Path.of("src/main/resources/Common/VFX/Projectiles/RuneCore_" + name + ".png").toFile());
            assertEquals(ATLAS, texture.getWidth(), name + " atlas width");
            assertEquals(ATLAS, texture.getHeight(), name + " atlas height");
            Set<Integer> distinct = new HashSet<>();
            for (int y = 0; y < texture.getHeight(); y += 3) {
                for (int x = 0; x < texture.getWidth(); x += 3) {
                    int argb = texture.getRGB(x, y);
                    if ((argb >>> 24) > 0) distinct.add(argb);
                }
            }
            assertTrue(distinct.size() > 80, name + " atlas should be richly painted, got " + distinct.size());

            for (JsonElement element : children) {
                JsonObject node = element.getAsJsonObject();
                JsonObject shape = node.getAsJsonObject("shape");
                assertEquals("box", shape.get("type").getAsString(), name + " " + node.get("name"));
                assertEquals("fullbright", shape.get("shadingMode").getAsString(), name + " " + node.get("name"));
                JsonObject size = shape.getAsJsonObject("settings").getAsJsonObject("size");
                double sx = size.get("x").getAsDouble();
                double sy = size.get("y").getAsDouble();
                double sz = size.get("z").getAsDouble();
                assertTrue(sx > 0 && sy > 0 && sz > 0, name + " box size");
                JsonObject layout = shape.getAsJsonObject("textureLayout");
                assertEquals(FACES, layout.keySet(), name + " " + node.get("name") + " faces");
                for (Map.Entry<String, JsonElement> face : layout.entrySet()) {
                    JsonObject tl = face.getValue().getAsJsonObject();
                    JsonObject mirror = tl.getAsJsonObject("mirror");
                    assertFalse(mirror.get("x").getAsBoolean(),
                            name + " " + node.get("name") + "/" + face.getKey() + " mirror.x must be false");
                    assertFalse(mirror.get("y").getAsBoolean(),
                            name + " " + node.get("name") + "/" + face.getKey() + " mirror.y must be false");
                    assertEquals(0, tl.get("angle").getAsInt(),
                            name + " " + node.get("name") + "/" + face.getKey() + " UV angle");
                    double ox = tl.getAsJsonObject("offset").get("x").getAsDouble();
                    double oy = tl.getAsJsonObject("offset").get("y").getAsDouble();
                    int fw = (int) Math.round((face.getKey().equals("left") || face.getKey().equals("right") ? sz : sx)
                            * PIXELS_PER_UNIT);
                    int fh = (int) Math.round((face.getKey().equals("top") || face.getKey().equals("bottom") ? sz : sy)
                            * PIXELS_PER_UNIT);
                    assertTrue(ox >= 0 && oy >= 0 && ox + fw <= ATLAS && oy + fh <= ATLAS,
                            name + " " + node.get("name") + "/" + face.getKey() + " UV out of atlas");
                    // every face rectangle is opaque and painted
                    long opaque = 0;
                    long total = (long) fw * fh;
                    for (int yy = 0; yy < fh; yy++) {
                        for (int xx = 0; xx < fw; xx++) {
                            int argb = texture.getRGB((int) ox + xx, (int) oy + yy);
                            if ((argb >>> 24) == 255) opaque++;
                        }
                    }
                    assertTrue(opaque >= total * 0.98,
                            name + " " + node.get("name") + "/" + face.getKey() + " atlas face not fully painted");
                }
            }
        }
    }

    @Test
    void projectileGeometryFitsHitboxesAndPointsForwardAlongNegativeZ() throws Exception {
        for (String name : NAMES) {
            JsonObject wrapper = wrapper(name);
            JsonObject hitBox = wrapper.getAsJsonObject("HitBox");
            JsonObject max = hitBox.getAsJsonObject("Max");
            JsonObject min = hitBox.getAsJsonObject("Min");
            double[] lo = {Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};
            double[] hi = {Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY};

            JsonObject root = model(name).getAsJsonArray("nodes").get(0).getAsJsonObject();
            for (JsonElement element : root.getAsJsonArray("children")) {
                JsonObject node = element.getAsJsonObject();
                JsonObject shape = node.getAsJsonObject("shape");
                JsonObject size = shape.getAsJsonObject("settings").getAsJsonObject("size");
                JsonObject pos = node.getAsJsonObject("position");
                JsonObject ori = node.getAsJsonObject("orientation");
                double[] q = {ori.get("x").getAsDouble(), ori.get("y").getAsDouble(),
                        ori.get("z").getAsDouble(), ori.get("w").getAsDouble()};
                double qlen = Math.sqrt(q[0] * q[0] + q[1] * q[1] + q[2] * q[2] + q[3] * q[3]);
                assertEquals(1.0, qlen, 0.002, name + " " + node.get("name") + " unit quaternion");
                double hx = size.get("x").getAsDouble() / 2.0;
                double hy = size.get("y").getAsDouble() / 2.0;
                double hz = size.get("z").getAsDouble() / 2.0;
                for (int sx = -1; sx <= 1; sx += 2) {
                    for (int sy = -1; sy <= 1; sy += 2) {
                        for (int sz = -1; sz <= 1; sz += 2) {
                            double[] r = rotate(q, new double[]{sx * hx, sy * hy, sz * hz});
                            double[] w = {r[0] + pos.get("x").getAsDouble(),
                                    r[1] + pos.get("y").getAsDouble(),
                                    r[2] + pos.get("z").getAsDouble()};
                            for (int i = 0; i < 3; i++) {
                                lo[i] = Math.min(lo[i], w[i]);
                                hi[i] = Math.max(hi[i], w[i]);
                            }
                        }
                    }
                }
            }
            // wrapper HitBox is in world blocks; blockymodel geometry is in 1/32 block units.
            double eps = 1e-3;
            double unit = 32.0;
            assertTrue(lo[0] >= min.get("X").getAsDouble() * unit - eps && hi[0] <= max.get("X").getAsDouble() * unit + eps,
                    name + " X bounds outside hitbox: " + lo[0] + ".." + hi[0]);
            assertTrue(lo[1] >= min.get("Y").getAsDouble() * unit - eps && hi[1] <= max.get("Y").getAsDouble() * unit + eps,
                    name + " Y bounds outside hitbox: " + lo[1] + ".." + hi[1]);
            assertTrue(lo[2] >= min.get("Z").getAsDouble() * unit - eps && hi[2] <= max.get("Z").getAsDouble() * unit + eps,
                    name + " Z bounds outside hitbox: " + lo[2] + ".." + hi[2]);
            // forward = -Z: the model must extend ahead and behind its pivot and use most of the hitbox length/width
            assertTrue(lo[2] <= -4.0, name + " should have geometry ahead along -Z, got " + lo[2]);
            assertTrue(hi[2] >= 8.0, name + " should have geometry behind along +Z, got " + hi[2]);
            double visualSpan = Math.max(hi[0] - lo[0], Math.max(hi[1] - lo[1], hi[2] - lo[2]))
                    / 32.0 * RENDER_SCALE;
            double hitSpan = Math.max(max.get("X").getAsDouble() - min.get("X").getAsDouble(),
                    Math.max(max.get("Y").getAsDouble() - min.get("Y").getAsDouble(),
                            max.get("Z").getAsDouble() - min.get("Z").getAsDouble())) * RENDER_SCALE;
            assertTrue(visualSpan >= hitSpan * 0.70,
                    name + " visual size " + visualSpan + " too small for hitbox span " + hitSpan);

            assertEquals("VFX/Projectiles/RuneCore_" + name + ".blockymodel", wrapper.get("Model").getAsString());
            assertEquals("VFX/Projectiles/RuneCore_" + name + ".png", wrapper.get("Texture").getAsString());
            assertEquals(RENDER_SCALE, wrapper.get("MinScale").getAsDouble(), 1e-6, name);
            assertEquals(RENDER_SCALE, wrapper.get("MaxScale").getAsDouble(), 1e-6, name);
            // Scaling compensation must keep the original effective world hitboxes and particle sizes.
            Map<String, double[]> expectedHitBox = Map.of(
                    "Fireball", new double[]{0.4375, -0.375, 0.75},
                    "Toxic_Bolt", new double[]{0.3675, -0.315, 0.63},
                    "Frost_Bolt", new double[]{0.4025, -0.345, 0.69},
                    "Ice_Lance", new double[]{0.5425, -0.465, 0.93},
                    "Wind_Blade", new double[]{0.4375, -0.375, 0.75},
                    "Corruption_Orb", new double[]{0.42, -0.36, 0.72});
            double[] expected = expectedHitBox.get(name);
            assertEquals(expected[0], max.get("X").getAsDouble() * RENDER_SCALE, 1e-6, name + " effective X hitbox");
            assertEquals(expected[1], min.get("Z").getAsDouble() * RENDER_SCALE, 1e-6, name + " effective min Z hitbox");
            assertEquals(expected[2], max.get("Z").getAsDouble() * RENDER_SCALE, 1e-6, name + " effective max Z hitbox");
            Map<String, Double> expectedParticle = Map.of(
                    "Fireball", 0.45, "Toxic_Bolt", 0.28, "Frost_Bolt", 0.35,
                    "Ice_Lance", 0.22, "Wind_Blade", 0.2, "Corruption_Orb", 0.35);
            double particle = wrapper.getAsJsonArray("Particles").get(0).getAsJsonObject().get("Scale").getAsDouble();
            assertEquals(expectedParticle.get(name), particle * RENDER_SCALE, 1e-6, name + " effective particle scale");
        }
    }

    @Test
    void spawnOffsetsAreForwardAndGameplayPayloadsStayIntact() throws Exception {
        for (String name : NAMES) {
            JsonObject cfg = config(name);
            assertEquals("RuneCore_" + name, cfg.get("Model").getAsString(), name);
            assertTrue(cfg.get("UseModelScale").getAsBoolean(), name + " must use the native model scale");
            JsonObject spawn = cfg.getAsJsonObject("SpawnOffset");
            double z = spawn.get("Z").getAsDouble();
            double y = spawn.get("Y").getAsDouble();
            assertTrue(z <= -0.5, name + " SpawnOffset.Z must be forward (-Z), got " + z);
            assertTrue(y <= 0.0, name + " SpawnOffset.Y must not raise the projectile above the look origin, got " + y);
            JsonObject rot = cfg.getAsJsonObject("SpawnRotationOffset");
            assertEquals(0.0, rot.get("Pitch").getAsDouble(), 1e-6, name);
            assertEquals(0.0, rot.get("Yaw").getAsDouble(), 1e-6, name);
            assertEquals(0.0, rot.get("Roll").getAsDouble(), 1e-6, name);
        }

        JsonObject fireball = config("Fireball");
        assertTrue(fireball.toString().replace(" ", "").contains("\"Fire\":15"), "fireball damage");
        assertTrue(fireball.toString().contains("RuneCore_ApplyEffect"), "fireball owner-safe effect interaction");
        assertTrue(fireball.toString().contains("RuneCore_FlameBurn"), "fireball burn");
        assertFalse(fireball.toString().contains("Flame_Staff_Burn"),
                "fireball must use the safe burn asset without the Hurt animation");
        assertTrue(fireball.toString().contains("SFX_Fireball_Death"), "fireball impact sound");
        assertFalse(fireball.toString().contains("DamageEntityParent_Hit_Interrupt"),
                "projectiles must not trigger the vanilla hit-interrupt fork chain");

        JsonObject toxic = config("Toxic_Bolt");
        assertTrue(toxic.toString().replace(" ", "").contains("\"Poison\":6"), "toxic damage");
        assertTrue(toxic.toString().replace(" ", "").contains("\"EffectId\":\"Poison_T1\""), "toxic effect");
        assertTrue(toxic.toString().contains("RuneCore_ApplyEffect"), "toxic effect interaction");

        JsonObject frost = config("Frost_Bolt");
        assertTrue(frost.toString().replace(" ", "").contains("\"Ice\":8"), "frost damage");
        assertTrue(frost.toString().contains("Ability_Frost_Freeze"), "frost freeze");
        assertTrue(frost.toString().contains("Ability_Frost_Slow"), "frost slow");
        assertTrue(frost.toString().contains("SFX_Ice_Ball_Death"), "frost impact sound");

        JsonObject lance = config("Ice_Lance");
        assertTrue(lance.toString().replace(" ", "").contains("\"Ice\":10"), "lance damage");
        assertTrue(lance.toString().replace(" ", "").contains("\"Duration\":3.0"), "lance freeze duration");
        assertTrue(lance.toString().contains("SFX_Ice_Break"), "lance impact sound");

        JsonObject wind = config("Wind_Blade");
        assertTrue(wind.toString().replace(" ", "").contains("\"Wind\":8"), "wind damage");
        assertTrue(wind.toString().replace(" ", "").contains("\"EffectId\":\"Slow\""), "wind slow");
        assertTrue(wind.toString().contains("SFX_Ability_Wind_Strike_Slash"), "wind impact sound");

        JsonObject corruption = config("Corruption_Orb");
        assertTrue(corruption.toString().replace(" ", "").contains("\"Poison\":6"), "corruption damage");
        assertTrue(corruption.toString().replace(" ", "").contains("\"EffectId\":\"RuneCore_Corruption\""), "corruption effect");
        assertTrue(corruption.toString().contains("Dungeon_Goblin_Void_Rift"), "corruption impact particles");
        assertTrue(corruption.toString().contains("SFX_Eye_Void_Attack_Blast"), "corruption impact sound");
    }

    @Test
    void atlasesCarryTheApprovedElementPalettes() throws Exception {
        // Each projectile atlas must contain its approved signature colours with strong contrast.
        Map<String, PaletteRule> rules = Map.of(
                "Fireball", new PaletteRule(
                        c -> c[0] > 0.78 && c[1] > 0.20 && c[1] < 0.62 && c[2] < 0.35,
                        c -> c[0] > 0.55 && c[1] < 0.40 && c[2] < 0.25),
                "Toxic_Bolt", new PaletteRule(
                        c -> c[0] > 0.85 && c[1] > 0.55 && c[2] < 0.40,
                        c -> c[2] > 0.55 && c[0] > 0.30 && c[1] < 0.55),
                "Frost_Bolt", new PaletteRule(
                        c -> c[2] > 0.75 && c[1] > 0.55 && c[0] < 0.60,
                        c -> c[0] > 0.78 && c[1] > 0.85 && c[2] > 0.88),
                "Ice_Lance", new PaletteRule(
                        c -> c[2] > 0.70 && c[1] > 0.45 && c[0] < 0.55,
                        c -> c[0] > 0.80 && c[1] > 0.88 && c[2] > 0.92),
                "Wind_Blade", new PaletteRule(
                        c -> c[1] > 0.62 && c[2] > 0.52 && c[0] < 0.50,
                        c -> c[0] > 0.45 && c[1] > 0.85 && c[2] > 0.82),
                "Corruption_Orb", new PaletteRule(
                        c -> c[0] > 0.72 && c[2] > 0.55 && c[1] < 0.55,
                        c -> c[0] < 0.25 && c[1] < 0.20 && c[2] < 0.35));
        for (String name : NAMES) {
            BufferedImage texture = ImageIO.read(
                    Path.of("src/main/resources/Common/VFX/Projectiles/RuneCore_" + name + ".png").toFile());
            int primary = 0;
            int secondary = 0;
            int dark = 0;
            int sampled = 0;
            for (int y = 0; y < texture.getHeight(); y += 2) {
                for (int x = 0; x < texture.getWidth(); x += 2) {
                    int argb = texture.getRGB(x, y);
                    if ((argb >>> 24) < 200) continue;
                    sampled++;
                    double[] c = {((argb >> 16) & 255) / 255.0, ((argb >> 8) & 255) / 255.0, (argb & 255) / 255.0};
                    PaletteRule rule = rules.get(name);
                    if (rule.primary.test(c)) primary++;
                    if (rule.secondary.test(c)) secondary++;
                    if (c[0] + c[1] + c[2] < 0.75) dark++;
                }
            }
            PaletteRule rule = rules.get(name);
            assertTrue(sampled > 2000, name + " has too few opaque pixels");
            assertTrue(primary > sampled * 0.04, name + " lacks its primary accent colour");
            assertTrue(secondary > sampled * 0.015, name + " lacks its secondary accent/glow colour");
            assertTrue(dark > sampled * 0.03, name + " lacks dark contrast pixels");
        }
    }

    private interface ColorRule {
        boolean test(double[] rgb);
    }

    private record PaletteRule(ColorRule primary, ColorRule secondary) {
    }
}
