package com.shanghaizhida.aoutermy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import com.github.megatronking.stringfog.annotation.StringFogIgnore;

import org.junit.Test;

import java.lang.reflect.Field;

/**
 * 验证 AouterMy 示例工程通过依赖接入 stringfog-plugin 后的编译期加密与运行时解密闭环。
 */
@StringFogIgnore
public class StringFogVerifyTest {

    @Test
    public void sampleSecret_decryptsCorrectlyAtRuntime() throws Exception {
        Field secretField = MainActivity.class.getDeclaredField("SAMPLE_SECRET");
        assertEquals("AOUTERMY_STRINGFOG_VERIFY_2026", secretField.get(null));
    }

    @Test
    public void generatedStringFogBridgeClass_existsInAppNamespace() throws Exception {
        Class<?> bridgeClass = Class.forName("com.shanghaizhida.aoutermy.StringFog");
        assertNotNull(bridgeClass.getDeclaredMethod("decrypt", byte[].class, byte[].class));
    }
}
