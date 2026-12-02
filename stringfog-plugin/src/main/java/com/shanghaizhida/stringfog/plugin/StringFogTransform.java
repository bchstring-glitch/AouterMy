package com.shanghaizhida.stringfog.plugin;

import com.android.build.api.instrumentation.AsmClassVisitorFactory;
import com.android.build.api.instrumentation.ClassContext;
import com.android.build.api.instrumentation.ClassData;
import com.github.megatronking.stringfog.IKeyGenerator;
import com.github.megatronking.stringfog.StringFogWrapper;
import com.github.megatronking.stringfog.plugin.ClassVisitorFactory;
import com.github.megatronking.stringfog.plugin.kg.HardCodeKeyGenerator;
import com.github.megatronking.stringfog.plugin.kg.RandomKeyGenerator;
import com.github.megatronking.stringfog.plugin.utils.Log;

import org.objectweb.asm.ClassVisitor;

import java.util.AbstractList;
import java.util.List;

/**
 * 基于 AGP {@link AsmClassVisitorFactory} 的编译期字节码字符串加密转换器。
 */
public abstract class StringFogTransform
        implements AsmClassVisitorFactory<StringFogInstrumentationParams> {

    /**
     * 无状态丢弃型列表，避免多线程并行插桩时向共享集合追加日志引发竞态与内存堆积。
     */
    private static final List<String> NO_OP_LOGS = new AbstractList<>() {
        @Override
        public String get(int index) {
            throw new IndexOutOfBoundsException();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean add(String element) {
            return true;
        }
    };

    @Override
    public ClassVisitor createClassVisitor(
            ClassContext classContext,
            ClassVisitor nextClassVisitor
    ) {
        StringFogInstrumentationParams params = getParameters().get();
        Log.setDebug(Boolean.TRUE.equals(params.getDebug().get()));

        StringFogWrapper wrapper = new StringFogWrapper(params.getImplementation().get());
        String[] fogPackages = params.getFogPackages().get().toArray(new String[0]);
        IKeyGenerator keyGenerator = createKeyGenerator(params);

        return ClassVisitorFactory.create(
                wrapper,
                NO_OP_LOGS,
                fogPackages,
                keyGenerator,
                params.getFogClassName().get(),
                classContext.getCurrentClassData().getClassName(),
                params.getMode().get(),
                nextClassVisitor
        );
    }

    @Override
    public boolean isInstrumentable(ClassData classData) {
        return true;
    }

    /**
     * 根据可序列化配置参数在执行期还原 {@link IKeyGenerator} 实例。
     */
    private static IKeyGenerator createKeyGenerator(StringFogInstrumentationParams params) {
        String type = params.getKeyGeneratorType().get();
        if (StringFogInstrumentationParams.KG_TYPE_HARDCODE.equals(type)) {
            return new HardCodeKeyGenerator(params.getHardCodeKey().get());
        }
        if (StringFogInstrumentationParams.KG_TYPE_CUSTOM.equals(type)) {
            String customClass = params.getCustomKeyGeneratorClass().get();
            try {
                return (IKeyGenerator) Class.forName(customClass)
                        .getDeclaredConstructor()
                        .newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalArgumentException(
                        "Failed to instantiate custom IKeyGenerator: " + customClass, e
                );
            }
        }
        int length = params.getRandomKeyLength().getOrElse(8);
        return new RandomKeyGenerator(length);
    }
}
