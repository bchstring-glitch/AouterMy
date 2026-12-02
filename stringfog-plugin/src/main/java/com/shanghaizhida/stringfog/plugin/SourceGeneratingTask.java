package com.shanghaizhida.stringfog.plugin;

import com.github.megatronking.stringfog.plugin.StringFogClassGenerator;
import com.github.megatronking.stringfog.plugin.StringFogMode;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.CacheableTask;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.TaskAction;

import java.io.File;
import java.io.IOException;

import javax.inject.Inject;

/**
 * 按构建变体生成 {@code StringFog.java} 静态解密桥接源码的可缓存任务。
 */
@CacheableTask
public abstract class SourceGeneratingTask extends DefaultTask {

    public static final String FOG_CLASS_NAME = "StringFog";

    @Inject
    public SourceGeneratingTask() {
    }

    @OutputDirectory
    public abstract DirectoryProperty getGenDir();

    @Input
    public abstract Property<String> getPackageName();

    @Input
    public abstract Property<String> getImplementation();

    @Input
    public abstract Property<StringFogMode> getMode();

    @TaskAction
    public void injectSource() throws IOException {
        File outputDir = getGenDir().get().getAsFile();
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new IOException("Failed to create StringFog source directory: " + outputDir);
        }

        String pkg = getPackageName().get();
        String relativePath = pkg.replace('.', File.separatorChar)
                + File.separatorChar + FOG_CLASS_NAME + ".java";
        File outputFile = new File(outputDir, relativePath);
        StringFogClassGenerator.generate(
                outputFile,
                pkg,
                FOG_CLASS_NAME,
                getImplementation().get(),
                getMode().get()
        );
    }
}
