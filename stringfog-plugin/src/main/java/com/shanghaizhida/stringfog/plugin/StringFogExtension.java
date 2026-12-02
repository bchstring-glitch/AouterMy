package com.shanghaizhida.stringfog.plugin;

import com.github.megatronking.stringfog.IKeyGenerator;
import com.github.megatronking.stringfog.plugin.StringFogMode;
import com.github.megatronking.stringfog.plugin.kg.RandomKeyGenerator;

/**
 * StringFog Gradle DSL 配置扩展类。
 * 兼容官方 Groovy 属性赋值与方法调用两种配置语法。
 */
public class StringFogExtension {

    private String packageName;
    private String implementation;
    private IKeyGenerator kg = new RandomKeyGenerator();
    private StringFogMode mode = StringFogMode.base64;
    private boolean enable = true;
    private boolean debug = false;
    private String[] fogPackages = new String[0];

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public void packageName(String packageName) {
        this.packageName = packageName;
    }

    public String getImplementation() {
        return implementation;
    }

    public void setImplementation(String implementation) {
        this.implementation = implementation;
    }

    public void implementation(String implementation) {
        this.implementation = implementation;
    }

    public IKeyGenerator getKg() {
        return kg;
    }

    public void setKg(IKeyGenerator kg) {
        this.kg = kg;
    }

    public void kg(IKeyGenerator kg) {
        this.kg = kg;
    }

    public StringFogMode getMode() {
        return mode;
    }

    public void setMode(StringFogMode mode) {
        this.mode = mode;
    }

    public void mode(StringFogMode mode) {
        this.mode = mode;
    }

    public boolean isEnable() {
        return enable;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
    }

    public void enable(boolean enable) {
        this.enable = enable;
    }

    public boolean isDebug() {
        return debug;
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    public void debug(boolean debug) {
        this.debug = debug;
    }

    public String[] getFogPackages() {
        return fogPackages;
    }

    public void setFogPackages(String[] fogPackages) {
        this.fogPackages = fogPackages != null ? fogPackages : new String[0];
    }

    public void fogPackages(String... fogPackages) {
        setFogPackages(fogPackages);
    }
}
