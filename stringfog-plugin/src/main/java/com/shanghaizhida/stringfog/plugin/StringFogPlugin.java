package com.shanghaizhida.stringfog.plugin;

import com.android.build.api.instrumentation.FramesComputationMode;
import com.android.build.api.instrumentation.InstrumentationScope;
import com.android.build.api.variant.AndroidComponentsExtension;
import com.android.build.api.variant.SourceDirectories;
import com.android.build.api.variant.Variant;
import com.github.megatronking.stringfog.IKeyGenerator;
import com.github.megatronking.stringfog.plugin.StringFogMode;
import com.github.megatronking.stringfog.plugin.kg.HardCodeKeyGenerator;
import com.github.megatronking.stringfog.plugin.kg.RandomKeyGenerator;

import org.gradle.api.Action;
import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.file.Directory;
import org.gradle.api.provider.Provider;
import org.gradle.api.tasks.TaskProvider;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 适配 AGP 9.x / Gradle 9.x 与 Configuration Cache 的 StringFog Gradle 插件入口。
 */
public class StringFogPlugin implements Plugin<Project> {

    private static final String PLUGIN_EXTENSION_NAME = "stringfog";

    @Override
    public void apply(Project project) {
        StringFogExtension extension = project.getExtensions().create(
                PLUGIN_EXTENSION_NAME,
                StringFogExtension.class
        );

        @SuppressWarnings("unchecked")
        AndroidComponentsExtension<?, ?, Variant> androidComponents =
                project.getExtensions().findByType(AndroidComponentsExtension.class);
        if (androidComponents == null) {
            throw new GradleException(
                    "StringFog plugin must be applied after com.android.application or com.android.library"
            );
        }

        Action<Variant> variantAction = variant -> configureVariant(project, extension, variant);
        androidComponents.onVariants(androidComponents.selector().all(), variantAction);
    }

    /**
     * 为单个构建变体注册 {@code StringFog.java} 生成任务及 ASM 字节码加密管道。
     */
    private void configureVariant(
            Project project,
            StringFogExtension stringfog,
            Variant variant
    ) {
        if (!stringfog.isEnable()) {
            return;
        }
        String impl = stringfog.getImplementation();
        if (impl == null || impl.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing stringfog.implementation config");
        }

        String explicitPkg = stringfog.getPackageName();
        Provider<String> packageNameProvider = (explicitPkg != null && !explicitPkg.trim().isEmpty())
                ? project.getProviders().provider(explicitPkg::trim)
                : variant.getNamespace();

        String variantName = variant.getName();
        String taskSuffix = capitalize(variantName);
        String generateTaskName = "generateStringFog" + taskSuffix;
        Provider<Directory> outputDir = project.getLayout().getBuildDirectory().dir(
                "generated/source/stringFog/" + variantName
        );

        StringFogMode mode = stringfog.getMode();
        TaskProvider<SourceGeneratingTask> generateTask = project.getTasks().register(
                generateTaskName,
                SourceGeneratingTask.class,
                task -> {
                    task.getGenDir().set(outputDir);
                    task.getPackageName().set(packageNameProvider);
                    task.getImplementation().set(impl);
                    task.getMode().set(mode);
                }
        );

        SourceDirectories.Flat javaSources = variant.getSources().getJava();
        if (javaSources != null) {
            javaSources.addGeneratedSourceDirectory(generateTask, SourceGeneratingTask::getGenDir);
        }

        List<String> fogPackages = stringfog.getFogPackages() != null
                ? Arrays.asList(stringfog.getFogPackages())
                : Collections.emptyList();
        boolean debugEnabled = stringfog.isDebug();
        IKeyGenerator kg = stringfog.getKg();

        variant.getInstrumentation().transformClassesWith(
                StringFogTransform.class,
                InstrumentationScope.PROJECT,
                params -> {
                    params.getFogClassName().set(
                            packageNameProvider.map(pkg -> pkg + "." + SourceGeneratingTask.FOG_CLASS_NAME)
                    );
                    params.getImplementation().set(impl);
                    params.getMode().set(mode);
                    params.getFogPackages().set(fogPackages);
                    params.getDebug().set(debugEnabled);
                    applyKeyGeneratorParams(kg, params);
                    return null;
                }
        );
        variant.getInstrumentation().setAsmFramesComputationMode(
                FramesComputationMode.COMPUTE_FRAMES_FOR_INSTRUMENTED_METHODS
        );
    }

    /**
     * 提取 {@link IKeyGenerator} 的配置状态写入可序列化插桩参数中。
     */
    private static void applyKeyGeneratorParams(
            IKeyGenerator kg,
            StringFogInstrumentationParams params
    ) {
        if (kg instanceof RandomKeyGenerator) {
            params.getKeyGeneratorType().set(StringFogInstrumentationParams.KG_TYPE_RANDOM);
            params.getRandomKeyLength().set(readIntField(kg, "mLength", 8));
        } else if (kg instanceof HardCodeKeyGenerator) {
            params.getKeyGeneratorType().set(StringFogInstrumentationParams.KG_TYPE_HARDCODE);
            params.getHardCodeKey().set(readBytesField(kg, "mKey"));
        } else if (kg != null) {
            params.getKeyGeneratorType().set(StringFogInstrumentationParams.KG_TYPE_CUSTOM);
            params.getCustomKeyGeneratorClass().set(kg.getClass().getName());
        } else {
            params.getKeyGeneratorType().set(StringFogInstrumentationParams.KG_TYPE_RANDOM);
            params.getRandomKeyLength().set(8);
        }
    }

    private static int readIntField(Object target, String fieldName, int fallback) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.getInt(target);
        } catch (ReflectiveOperationException e) {
            return fallback;
        }
    }

    private static byte[] readBytesField(Object target, String fieldName) {
        try {
            Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return (byte[]) field.get(target);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to extract HardCodeKeyGenerator key bytes", e);
        }
    }

    private static String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        char first = text.charAt(0);
        if (Character.isUpperCase(first)) {
            return text;
        }
        return Character.toUpperCase(first) + text.substring(1);
    }
}
