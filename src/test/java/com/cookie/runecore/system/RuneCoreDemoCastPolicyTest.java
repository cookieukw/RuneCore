package com.cookie.runecore.system;

import com.cookie.runecore.api.CastContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuneCoreDemoCastPolicyTest {

    @Test
    void freeCastOnlyWhenExplicitlyFlaggedByNativeAbilityOrDemo() {
        CastContext plain = new CastContext(null, null, null, 1.0);
        assertFalse(RuneCore.isFreeCast(plain));
        assertFalse(RuneCore.isFreeCast(null));

        CastContext nativeAbility = new CastContext(null, null, null, 1.0);
        nativeAbility.metadata.put("nativeAbility", Boolean.TRUE);
        assertTrue(RuneCore.isFreeCast(nativeAbility));

        CastContext demo = new CastContext(null, null, null, 1.0);
        demo.metadata.put("demoCast", Boolean.TRUE);
        assertTrue(RuneCore.isFreeCast(demo));

        CastContext falseFlag = new CastContext(null, null, null, 1.0);
        falseFlag.metadata.put("demoCast", Boolean.FALSE);
        assertFalse(RuneCore.isFreeCast(falseFlag));
    }
}
