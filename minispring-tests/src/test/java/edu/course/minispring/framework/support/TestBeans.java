package edu.course.minispring.framework.support;

import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.annotation.Monitored;

/**
 * 集中提供可复用的故障 Bean 与示例 Bean。
 */
public final class TestBeans {

    private TestBeans() {
    }

    /** 无依赖 Bean。 */
    public static class NoDependency {
        public NoDependency() {
        }
    }

    /** 单一依赖 Bean。 */
    public static class SingleDependency {
        private final Runnable dependency;

        public SingleDependency(Runnable dependency) {
            this.dependency = dependency;
        }
    }

    /** 循环依赖 A/B。 */
    public static class CircularA {
        public CircularA(CircularB b) {
        }
    }

    public static class CircularB {
        public CircularB(CircularA a) {
        }
    }

    /** 共享契约接口及其两个实现（同类型两候选）。 */
    public interface SharedContract {
        String value();
    }

    public static class ImplOne implements SharedContract {
        @Override
        public String value() {
            return "one";
        }
    }

    public static class ImplTwo implements SharedContract {
        @Override
        public String value() {
            return "two";
        }
    }

    /** 有 @Monitored 方法但不实现任何接口的 Bean。 */
    public static class NoInterfaceMonitored {
        @Monitored
        public void doWork() {
        }
    }

    /** 两个 public 构造器的 Bean。 */
    public static class MultiConstructor {
        public MultiConstructor() {
        }

        public MultiConstructor(NoDependency dependency) {
        }
    }

    /** 含 @Init/@Destroy 的 Bean，用 static 计数器记录调用次数。 */
    public static class InitDestroyCounting {

        public static int initCount;
        public static int destroyCount;

        public static void reset() {
            initCount = 0;
            destroyCount = 0;
        }

        @Init
        public void init() {
            initCount++;
        }

        @Destroy
        public void destroy() {
            destroyCount++;
        }
    }
}
