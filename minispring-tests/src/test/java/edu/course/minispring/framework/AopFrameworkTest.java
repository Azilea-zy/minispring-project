
package edu.course.minispring.framework;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.annotation.Monitored;
import edu.course.minispring.aop.ProxyFactory;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import edu.course.minispring.exception.BeanDefinitionException;

import static org.junit.jupiter.api.Assertions.*;

class AopFrameworkTest {

    // T09、T10 使用的业务接口
    public interface TaskService {
        String execute();
    }

    public static class TaskServiceImpl implements TaskService {

        static int callCount;

        @Override
        @Monitored
        public String execute() {
            callCount++;
            System.out.println("TARGET_EXECUTED");
            return "done";
        }
    }

    // T10 使用：会抛出指定异常的业务对象
    public interface FailingService {
        void execute();
    }

    public static class FailingServiceImpl implements FailingService {

        static RuntimeException expectedException;

        @Override
        @Monitored
        public void execute() {
            throw expectedException;
        }
    }

    // T11 使用：被注入的依赖
    public interface MonitoredApi {
        String call();
    }

    public static class MonitoredApiImpl implements MonitoredApi {

        static int callCount;

        @Override
        @Monitored
        public String call() {
            callCount++;
            System.out.println("DEPENDENCY_TARGET_EXECUTED");
            return "dependency-result";
        }
    }

    // 通过构造器注入 MonitoredApi
    public static class ConsumerService {

        private final MonitoredApi api;

        public ConsumerService(MonitoredApi api) {
            this.api = api;
        }

        public MonitoredApi getApi() {
            return api;
        }
    }

    /**
     * T09：验证日志拦截器在外层、计时拦截器在内层，
     * 目标方法只执行一次。
     */
    @Test
    void t09_interceptorChainExecutesInCorrectOrder() {
        TaskServiceImpl.callCount = 0;

        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("taskService", TaskServiceImpl.class);
            context.setBeanPostProcessor(new ProxyFactory());
            context.start();

            TaskService service = context.getBean(TaskService.class);

            String output = captureOutput(() ->
                    assertEquals("done", service.execute())
            );

            int logEnter = output.indexOf("开始执行");
            int target = output.indexOf("TARGET_EXECUTED");
            int timerEnd = output.indexOf("方法耗时");
            int logExit = output.indexOf("结束执行");

            assertTrue(logEnter >= 0, "应该先输出日志进入信息");
            assertTrue(target > logEnter, "目标方法应在日志进入之后执行");
            assertTrue(timerEnd > target, "计时结束应在目标方法之后");
            assertTrue(logExit > timerEnd, "日志退出应在计时结束之后");

            assertEquals(1, TaskServiceImpl.callCount,
                    "目标方法必须且只能执行一次");
            assertEquals(1, countOccurrences(output, "TARGET_EXECUTED"));
        }
    }

    /**
     * T10：目标方法抛出运行时异常时，
     * 异常原样传播，计时和日志的 finally 仍然执行。
     */
    @Test
    void t10_originalRuntimeExceptionIsPropagated() {
        RuntimeException expected =
                new IllegalStateException("expected failure");

        FailingServiceImpl.expectedException = expected;

        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("failingService", FailingServiceImpl.class);
            context.setBeanPostProcessor(new ProxyFactory());
            context.start();

            FailingService service =
                    context.getBean(FailingService.class);

            String output = captureOutput(() -> {
                RuntimeException actual = assertThrows(
                        RuntimeException.class,
                        service::execute
                );

                assertSame(expected, actual,
                        "应该传播目标方法原本抛出的异常对象");
            });

            assertTrue(output.contains("方法耗时"),
                    "异常发生后，计时拦截器的 finally 仍应执行");

            assertTrue(output.contains("结束执行"),
                    "异常发生后，日志拦截器的 finally 仍应执行");
        } finally {
            FailingServiceImpl.expectedException = null;
        }
    }

    /**
     * T11：验证构造器注入的依赖仍然是 AOP 代理对象，
     * 调用依赖方法时也会经过拦截器链。
     */
    @Test
    void t11_injectedDependencyRemainsProxied() {
        MonitoredApiImpl.callCount = 0;

        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("monitoredApi", MonitoredApiImpl.class);
            context.register("consumerService", ConsumerService.class);
            context.setBeanPostProcessor(new ProxyFactory());
            context.start();

            ConsumerService consumer =
                    context.getBean(ConsumerService.class);

            MonitoredApi injectedApi = consumer.getApi();

            assertTrue(
                    Proxy.isProxyClass(injectedApi.getClass()),
                    "构造器注入得到的依赖应该是 JDK 动态代理"
            );

            String output = captureOutput(() ->
                    assertEquals("dependency-result", injectedApi.call())
            );

            assertEquals(1, MonitoredApiImpl.callCount,
                    "依赖的目标方法应该只执行一次");

            assertTrue(output.contains("开始执行"));
            assertTrue(output.contains("方法耗时"));
            assertTrue(output.contains("结束执行"));
        }
    }

    // 捕获 System.out，方便检查拦截器输出顺序
    private String captureOutput(Runnable action) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try (PrintStream captured = new PrintStream(
                bytes, true, StandardCharsets.UTF_8
        )) {
            System.setOut(captured);
            action.run();
        } finally {
            System.setOut(originalOut);
        }

        return bytes.toString(StandardCharsets.UTF_8);
    }

    private int countOccurrences(String text, String keyword) {
        int count = 0;
        int index = 0;

        while ((index = text.indexOf(keyword, index)) >= 0) {
            count++;
            index += keyword.length();
        }

        return count;
    }

    // 没有实现任何接口，但存在 @Monitored 方法
    public static class NoInterfaceService {

        @Monitored
        public void execute() {
            System.out.println("执行任务");
        }
    }

    /**
     * 验证没有实现接口的 Bean 如果标注了 @Monitored，
     * 在获取 Bean、触发代理创建时应抛出明确异常。
     */
    @Test
    void aopShouldRejectMonitoredBeanWithoutInterface() {

        try (MiniApplicationContext context = new MiniApplicationContext()) {

            context.register(
                    "noInterfaceService",
                    NoInterfaceService.class
            );

            context.setBeanPostProcessor(new ProxyFactory());

            context.start();

            BeanDefinitionException exception = assertThrows(
                    BeanDefinitionException.class,
                    () -> context.getBean("noInterfaceService")
            );

            assertTrue(
                    exception.getMessage().contains("没有实现任何接口"),
                    "异常信息应该明确说明无法使用 JDK 动态代理"
            );
        }
    }
}
