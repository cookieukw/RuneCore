package com.cookie.runecore.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.server.core.modules.entity.damage.ResistanceModifier;
import org.bson.BsonDocument;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class StatEffectAssetTest {
    private static final float EPS = 0.0001f;
    private static final String[] EFFECTS = {"Haste", "Mining_Fatigue", "Strength", "Weakness", "Resistance"};

    private static JsonObject asset(String id) throws IOException {
        try (InputStream input = StatEffectAssetTest.class.getResourceAsStream("/Server/Entity/Effects/" + id + ".json")) {
            assertNotNull(input, "missing effect asset: " + id);
            return JsonParser.parseString(new String(input.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private static float percent(JsonObject effect, String field, String cause) {
        var modifiers = effect.getAsJsonObject(field).getAsJsonArray(cause);
        assertNotNull(modifiers, cause);
        assertEquals(1, modifiers.size(), "no duplicate modifiers for the same cause");
        // Decode with Hytale's actual codec, not a made-up Java stat/enum name.
        ResistanceModifier modifier = ResistanceModifier.CODEC.decode(
                BsonDocument.parse(modifiers.get(0).toString()), new ExtraInfo());
        assertEquals(ResistanceModifier.ResistanceCalculationType.PERCENT, modifier.getCalculationType());
        return modifier.getAmount();
    }

    @Test
    void theseEffectsNeverModifyMaximumHealthOrStamina() throws IOException {
        for (String id : EFFECTS) {
            JsonObject effect = asset(id);
            assertFalse(effect.has("RawStatModifiers"), id + " must not alter Health/Stamina");
            assertEquals("Overwrite", effect.get("OverlapBehavior").getAsString());
            assertTrue(effect.get("Duration").getAsFloat() > 0f);
        }
    }

    @Test
    void hasteAndFatigueAreNotMovementSpeedPotions() throws IOException {
        for (String id : new String[]{"Haste", "Mining_Fatigue"}) {
            JsonObject application = asset(id).getAsJsonObject("ApplicationEffects");
            assertFalse(application.has("HorizontalSpeedMultiplier"), id);
        }
    }

    @Test
    void strengthIncreasesOutgoingPhysicalAndProjectileDamage() throws IOException {
        JsonObject effect = asset("Strength");
        assertEquals(0.2f, percent(effect, "OutgoingDamage", "Physical"), EPS);
        assertEquals(0.2f, percent(effect, "OutgoingDamage", "Projectile"), EPS);
        assertFalse(effect.getAsJsonObject("OutgoingDamage").has("True"));
    }

    @Test
    void weaknessReducesDamageRatherThanRemovingHealth() throws IOException {
        JsonObject effect = asset("Weakness");
        assertEquals(-0.2f, percent(effect, "OutgoingDamage", "Physical"), EPS);
        assertEquals(-0.2f, percent(effect, "OutgoingDamage", "Projectile"), EPS);
    }

    @Test
    void oppositeOutgoingEffectsCancelUsingNativeAdditivePercents() throws IOException {
        float strength = percent(asset("Strength"), "OutgoingDamage", "Physical");
        float weakness = percent(asset("Weakness"), "OutgoingDamage", "Physical");
        assertEquals(1f, 1f + strength + weakness, EPS);
    }

    @Test
    void resistanceIsTwentyPercentNotTwentyFlatDamage() throws IOException {
        JsonObject effect = asset("Resistance");
        for (String cause : new String[]{"Physical", "Projectile", "Elemental", "Environmental"}) {
            assertEquals(0.2f, percent(effect, "DamageResistance", cause), EPS);
        }
        assertFalse(effect.getAsJsonObject("DamageResistance").has("True"));
    }

    @Test
    void helperCallsWithNoEntityDoNotThrow() {
        assertDoesNotThrow(() -> {
            StatModifierEffects.applyHaste(null);
            StatModifierEffects.revertHaste(null);
            StatModifierEffects.applyMiningFatigue(null);
            StatModifierEffects.revertMiningFatigue(null);
            StatModifierEffects.applyStrength(null);
            StatModifierEffects.revertStrength(null);
            StatModifierEffects.applyWeakness(null);
            StatModifierEffects.revertWeakness(null);
            StatModifierEffects.applyResistance(null);
            StatModifierEffects.revertResistance(null);
        });
    }
}
