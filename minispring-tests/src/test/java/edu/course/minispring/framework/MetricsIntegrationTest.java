package edu.course.minispring.framework;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.aop.ProxyFactory;
import edu.course.minispring.bean.BeanAccessStats;
import edu.course.minispring.exception.BeanDefinitionException;
import edu.course.minispring.exception.NoSuchBeanException;
import edu.course.minispring.scope.ScopeType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T12/T13：验证 MetricsBeanFactory 经 MiniApplicationContext 接入后的统计语义。
 */
class MetricsIntegrationTest {

    public static class SimpleService {
    }

    public static class Dependency {
    }

    public static class ServiceWithDependency {

        private final Dependency dependency;

        public ServiceWithDependency(Dependency dependency) {
            this.dependency = dependency;
        }
    }

    public interface Greeter {

        @Monitored
        String greet(String name);
    }

    public static class GreeterImpl implements Greeter {

        @Override
        public String greet(String name) {
            return "hello " + name;
        }
    }

    public static class Worker {
    }

    @Test
    void t12_externalRequestsAreCountedAndExceptionIsNotSwallowed() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("simpleService", SimpleService.class);
            context.start();

            // 2 次成功：按名、按类型
            assertNotNull(context.getBean("simpleService"));
            assertNotNull(context.getBean(SimpleService.class));

            // 1 次失败：异常必须原样抛出，不能被装饰器吞掉
            assertThrows(NoSuchBeanException.class, () -> context.getBean("missing"));

            BeanAccessStats stats = context.getBeanAccessStats();
            assertEquals(3, stats.total());
            assertEquals(2, stats.successful());
            assertEquals(1, stats.failed());

            // 读取统计快照本身不计数
            context.getBeanAccessStats();
            BeanAccessStats again = context.getBeanAccessStats();
            assertEquals(3, again.total());
        }
    }

    @Test
    void t13_recursiveDependencyCreationIsNotCounted() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("dependency", Dependency.class);
            context.register("serviceWithDependency", ServiceWithDependency.class);
            context.start();

            assertNotNull(context.getBean("serviceWithDependency"));

            // 内部递归创建 dependency 不经过装饰器，对外只应记录 1 次请求
            BeanAccessStats stats = context.getBeanAccessStats();
            assertEquals(1, stats.total());
            assertEquals(1, stats.successful());
            assertEquals(0, stats.failed());
        }
    }

    @Test
    void t13_decoratorPreservesScopeAndProxySemantics() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.setBeanPostProcessor(new ProxyFactory());
            context.register("greeter", GreeterImpl.class);
            context.register("worker", Worker.class, ScopeType.PROTOTYPE);
            context.start();

            // 代理语义：按接口获取到 JDK 动态代理，业务调用正常
            Greeter greeter = context.getBean(Greeter.class);
            assertTrue(Proxy.isProxyClass(greeter.getClass()), "对外应返回 JDK 动态代理");
            assertEquals("hello A10", greeter.greet("A10"));

            // 代理后按实现类获取必须明确失败
            assertThrows(BeanDefinitionException.class,
                    () -> context.getBean(GreeterImpl.class));

            // 作用域语义不受装饰器影响：prototype 每次返回不同实例
            Worker first = context.getBean(Worker.class);
            Worker second = context.getBean(Worker.class);
            assertNotSame(first, second);

            // 统计只记录 4 次外部 getBean：3 次成功（代理 Bean 1 次 + prototype 2 次）、1 次失败
            BeanAccessStats stats = context.getBeanAccessStats();
            assertEquals(4, stats.total());
            assertEquals(3, stats.successful());
            assertEquals(1, stats.failed());
        }
    }
}
