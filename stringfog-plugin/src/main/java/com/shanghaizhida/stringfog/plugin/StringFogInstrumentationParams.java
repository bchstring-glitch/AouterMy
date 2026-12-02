package com.shanghaizhida.stringfog.plugin;

import com.android.build.api.instrumentation.InstrumentationParameters;
import com.github.megatronking.stringfog.plugin.StringFogMode;

import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Optional;

/**
 * StringFog ASM 字节码插桩参数契约。
 * 所有字段均采用 Gradle 原生可序列化属性，完整兼容 Configuration Cache 与增量编译校验。
 */
public interface StringFogInstrumentationParams extends InstrumentationParameters {

    String KG_TYPE_RANDOM = "RANDOM";
    String KG_TYPE_HARDCODE = "HARDCODE";
    String KG_TYPE_CUSTOM = "CUSTOM";

    @Input
    Property<String> getFogClassName();

    @Input
    Property<String> getImplementation();

    @Input
    Property<StringFogMode> getMode();

    @Input
    ListProperty<String> getFogPackages();

    @Input
    Property<Boolean> getDebug();

    @Input
    Property<String> getKeyGeneratorType();

    @Input
    @Optional
    Property<Integer> getRandomKeyLength();

    @Input
    @Optional
    Property<byte[]> getHardCodeKey();

    @Input
    @Optional
    Property<String> getCustomKeyGeneratorClass();
}
