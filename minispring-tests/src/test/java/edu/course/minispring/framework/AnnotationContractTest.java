package edu.course.minispring.framework;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.annotation.Qualifier;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * A2 验收：四个注解必须运行期可见，且标注位置正确。
 */
class AnnotationContractTest {

    private static final List<Class<? extends Annotation>> ALL_ANNOTATIONS =
            List.of(Qualifier.class, Init.class, Destroy.class, Monitored.class);

    @Test
    void t01_allAnnotationsAreRuntimeRetained() {
        for (Class<? extends Annotation> type : ALL_ANNOTATIONS) {
            Retention retention = type.getAnnotation(Retention.class);
            assertNotNull(retention, type.getName() + " 缺少 @Retention");
            assertEquals(RetentionPolicy.RUNTIME, retention.value(),
                    type.getName() + " 必须是 RUNTIME 保留");
        }
    }

    @Test
    void t02_qualifierTargetsConstructorParameters() {
        Target target = Qualifier.class.getAnnotation(Target.class);
        assertNotNull(target);
        assertArrayEquals(new ElementType[]{ElementType.PARAMETER}, target.value());
    }

    @Test
    void t03_lifecycleAnnotationsTargetMethods() {
        for (Class<? extends Annotation> type : List.of(Init.class, Destroy.class, Monitored.class)) {
            Target target = type.getAnnotation(Target.class);
            assertNotNull(target, type.getName() + " 缺少 @Target");
            assertArrayEquals(new ElementType[]{ElementType.METHOD}, target.value(),
                    type.getName() + " 必须只能标注在方法上");
        }
    }
}
