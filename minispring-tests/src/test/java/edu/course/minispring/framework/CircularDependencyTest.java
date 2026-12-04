package edu.course.minispring.framework;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.exception.CircularDependencyException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T05：构造器循环依赖检测，异常需给出完整路径。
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
}
