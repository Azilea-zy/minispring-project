package edu.course.minispring.framework;

import edu.course.minispring.ContainerState;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.annotation.Destroy;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.exception.BeanCreationException;
import edu.course.minispring.exception.BeanDefinitionException;
import edu.course.minispring.scope.ScopeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T06/T07/T08：生命周期顺序、原型销毁、BeanPostProcessor 钩子与异常场景。
 */
class LifecycleAndPostProcessorTest {

    private static final List<String> EVENTS = new ArrayList<>();

    @BeforeEach
    void resetEvents() {
        EVENTS.clear();
    }

    public static class Repository {
        @Init
        void init() {
            EVENTS.add("init:repository");
        }

        @Destroy
        void destroy() {
            EVENTS.add("destroy:repository");
        }
    }

    public static class Service {
        private final Repository repository;

        public Service(Repository repository) {
            this.repository = repository;
        }

        @Init
        void init() {
            EVENTS.add("init:service");
        }

        @Destroy
        void destroy() {
            EVENTS.add("destroy:service");
        }
    }

    public static class BadInit {
        @Init
        void init(int value) {
        }
    }

    public static class PrototypeBean {
        @Init
        void init() {
            EVENTS.add("init:prototype");
        }

        @Destroy
        void destroy() {
            EVENTS.add("destroy:prototype");
        }
    }

    public interface Greeting {
        String greet();
    }

    public static class GreetingImpl implements Greeting {
        @Override
        public String greet() {
            return "hello";
        }
    }

    public static class PlainService {
    }

    public static class FailingDestroy {
        @Destroy
        void destroy() {
            EVENTS.add("destroy:failing");
            throw new IllegalStateException("boom");
        }
    }

    public static class HealthyDestroy {
        @Destroy
        void destroy() {
            EVENTS.add("destroy:healthy");
        }
    }

    @Test
    void t01_initRunsOnceAfterConstructorInjection() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("repository", Repository.class);
            context.register("service", Service.class);
            context.start();

            context.getBean("service");
            context.getBean("service");

            assertEquals(List.of("init:repository", "init:service"), EVENTS,
                    "依赖应先初始化，且单例只初始化一次");
        }
    }

    @Test
    void t02_destroyRunsInReverseOrder() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("repository", Repository.class);
        context.register("service", Service.class);
        context.start();
        context.getBean("service");

        EVENTS.clear();
        context.close();

        assertEquals(List.of("destroy:service", "destroy:repository"), EVENTS);
    }

    @Test
    void t03_prototypeIsNotTrackedForDestruction() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("prototype", PrototypeBean.class, ScopeType.PROTOTYPE);
        context.start();

        Object first = context.getBean("prototype");
        Object second = context.getBean("prototype");

        assertNotSame(first, second);
        assertEquals(List.of("init:prototype", "init:prototype"), EVENTS);

        EVENTS.clear();
        context.close();
        assertTrue(EVENTS.isEmpty(), "原型 Bean 不由容器销毁");
    }

    @Test
    void t04_initMethodWithParametersIsRejected() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("badInit", BadInit.class);
            context.start();

            assertThrows(BeanDefinitionException.class, () -> context.getBean("badInit"));
        }
    }

    @Test
    void t05_postProcessorCanReplaceExposedObject() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("greeting", GreetingImpl.class);
            context.setBeanPostProcessor((name, bean, type) -> {
                if ("greeting".equals(name)) {
                    return new Greeting() {
                        @Override
                        public String greet() {
                            return "proxied:" + ((Greeting) bean).greet();
                        }
                    };
                }
                return bean;
            });
            context.start();

            Greeting greeting = context.getBean(Greeting.class);

            assertEquals("proxied:hello", greeting.greet());
            assertNotEquals(GreetingImpl.class, greeting.getClass());
        }
    }

    @Test
    void t06_incompatibleExposedTypeIsReportedClearly() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("plain", PlainService.class);
            context.setBeanPostProcessor((name, bean, type) ->
                    "plain".equals(name) ? new Object() : bean);
            context.start();

            Object exposed = context.getBean("plain");
            assertFalse(exposed instanceof PlainService);

            assertThrows(BeanDefinitionException.class,
                    () -> context.getBean(PlainService.class));
        }
    }

    @Test
    void t07_postProcessorReturningNullFailsCreation() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("plain", PlainService.class);
            context.setBeanPostProcessor((name, bean, type) -> null);
            context.start();

            assertThrows(BeanCreationException.class, () -> context.getBean("plain"));
        }
    }

    @Test
    void t08_failingDestroyDoesNotBlockOthers() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("failing", FailingDestroy.class);
        context.register("healthy", HealthyDestroy.class);
        context.start();
        context.getBean("failing");
        context.getBean("healthy");

        EVENTS.clear();
        assertDoesNotThrow(context::close);

        assertEquals(List.of("destroy:healthy", "destroy:failing"), EVENTS,
                "逆序销毁，且前一个 Bean 的销毁异常不应阻断后一个");
        assertEquals(ContainerState.CLOSED, context.getState());
    }
}
