package edu.course.minispring.framework;

import edu.course.minispring.ContainerState;
import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.exception.BeanDefinitionException;
import edu.course.minispring.exception.ContainerStateException;
import edu.course.minispring.exception.NoSuchBeanException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * T01/T02：注册、按名/按类型获取、状态机与基础校验。
 */
class ContainerBasicsTest {

    public static class SimpleService {
    }

    @Test
    void t01_registerStartGetBeanByNameAndType() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("simpleService", SimpleService.class);
            context.start();

            Object byName = context.getBean("simpleService");
            SimpleService byType = context.getBean(SimpleService.class);

            assertNotNull(byName);
            assertSame(byName, byType, "单例 Bean 按名与按类型应返回同一实例");
        }
    }

    @Test
    void t02_stateMachineRejectsIllegalOperations() {
        MiniApplicationContext context = new MiniApplicationContext();
        assertEquals(ContainerState.NEW, context.getState());

        // NEW 状态不允许获取 Bean
        assertThrows(ContainerStateException.class, () -> context.getBean("any"));

        context.register("simpleService", SimpleService.class);
        context.start();
        assertEquals(ContainerState.RUNNING, context.getState());

        // 重复 start 为空操作
        context.start();
        assertEquals(ContainerState.RUNNING, context.getState());

        // RUNNING 状态不允许继续注册
        assertThrows(ContainerStateException.class,
                () -> context.register("late", SimpleService.class));

        context.close();
        assertEquals(ContainerState.CLOSED, context.getState());
        // 关闭后不能再获取 Bean、注册或启动
        assertThrows(ContainerStateException.class, () -> context.getBean("simpleService"));
        assertThrows(ContainerStateException.class,
                () -> context.register("afterClose", SimpleService.class));
        assertThrows(ContainerStateException.class, context::start);
    }

    @Test
    void t03_closeIsIdempotent() {
        MiniApplicationContext context = new MiniApplicationContext();
        context.register("simpleService", SimpleService.class);
        context.start();
        context.getBean("simpleService");

        assertDoesNotThrow(context::close);
        assertDoesNotThrow(context::close);
        assertEquals(ContainerState.CLOSED, context.getState());
    }

    @Test
    void t04_registrationValidation() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            assertThrows(BeanDefinitionException.class,
                    () -> context.register("", SimpleService.class));
            assertThrows(BeanDefinitionException.class,
                    () -> context.register("   ", SimpleService.class));
            assertThrows(NullPointerException.class,
                    () -> context.register("nullClass", null));

            context.register("simpleService", SimpleService.class);
            assertThrows(BeanDefinitionException.class,
                    () -> context.register("simpleService", SimpleService.class));
        }
    }

    @Test
    void t05_missingBeansThrowNoSuchBean() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("simpleService", SimpleService.class);
            context.start();

            assertThrows(NoSuchBeanException.class, () -> context.getBean("missing"));
            assertThrows(NoSuchBeanException.class,
                    () -> context.getBean(Runnable.class));
        }
    }

    @Test
    void t06_postProcessorCanOnlyBeInstalledBeforeStart() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("simpleService", SimpleService.class);
            context.start();

            assertThrows(ContainerStateException.class,
                    () -> context.setBeanPostProcessor((name, bean, type) -> bean));
        }
    }
}
