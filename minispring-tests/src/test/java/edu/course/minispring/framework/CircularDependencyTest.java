package edu.course.minispring.framework;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.exception.BeanCreationException;
import edu.course.minispring.exception.CircularDependencyException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T05：构造器循环依赖检测，异常需给出完整路径。
 * A7：创建失败后创建链必须复位，失败对象不得进入单例缓存。
 */
class CircularDependencyTest {

    public static class CycleA {
        public CycleA(CycleB b) {
        }
    }

    public static class CycleB {
        public CycleB(CycleA a) {
        }
    }

    public static class SelfCycle {
        public SelfCycle(SelfCycle self) {
        }
    }

    public static class BrokenBean {
        public BrokenBean() {
            throw new IllegalStateException("构造失败");
        }
    }

    public static class HealthyBean {
    }

    @Test
    void t01_twoBeanCycleReportsFullPath() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("a", CycleA.class);
            context.register("b", CycleB.class);
            context.start();

            CircularDependencyException ex = assertThrows(CircularDependencyException.class,
                    () -> context.getBean("a"));

            assertTrue(ex.getMessage().contains("检测到循环依赖"), ex.getMessage());
            assertTrue(ex.getMessage().contains("a -> b -> a"), ex.getMessage());
        }
    }

    @Test
    void t02_selfCycleIsDetected() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("self", SelfCycle.class);
            context.start();

            CircularDependencyException ex = assertThrows(CircularDependencyException.class,
                    () -> context.getBean("self"));

            assertTrue(ex.getMessage().contains("self -> self"), ex.getMessage());
        }
    }

    @Test
    void t03_failedCreationDoesNotPoisonContainer() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("broken", BrokenBean.class);
            context.register("healthy", HealthyBean.class);
            context.start();

            assertThrows(BeanCreationException.class, () -> context.getBean("broken"));

            // 创建链已复位：后续无关 Bean 仍能正常创建
            assertInstanceOf(HealthyBean.class, context.getBean("healthy"));

            // 失败对象未进入单例缓存：重试仍失败，且异常信息指向该 Bean
            BeanCreationException retry = assertThrows(BeanCreationException.class,
                    () -> context.getBean("broken"));
            assertTrue(retry.getMessage().contains("broken"), retry.getMessage());
        }
    }
}
