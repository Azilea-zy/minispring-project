package edu.course.minispring.framework;

import edu.course.minispring.MiniApplicationContext;
import edu.course.minispring.annotation.Init;
import edu.course.minispring.annotation.Qualifier;
import edu.course.minispring.exception.BeanDefinitionException;
import edu.course.minispring.exception.NoSuchBeanException;
import edu.course.minispring.exception.NoUniqueBeanException;
import edu.course.minispring.scope.ScopeType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * T02/T03/T04/T06：单例与原型作用域、构造器注入、类型歧义与 @Qualifier。
 */
class ScopeAndInjectionTest {

    public static class SingletonCounter {

        static int constructions;
        static int inits;

        public SingletonCounter() {
            constructions++;
        }

        @Init
        public void init() {
            inits++;
        }
    }

    public static class PrototypeCounter {

        static int inits;

        @Init
        public void init() {
            inits++;
        }
    }

    public interface Repository {
        String name();
    }

    public static class MemoryRepository implements Repository {
        @Override
        public String name() {
            return "memory";
        }
    }

    public static class FileRepository implements Repository {
        @Override
        public String name() {
            return "file";
        }
    }

    public static class RepositoryClient {
        private final Repository repository;

        public RepositoryClient(Repository repository) {
            this.repository = repository;
        }

        Repository repository() {
            return repository;
        }
    }

    public static class QualifiedClient {
        private final Repository repository;

        public QualifiedClient(@Qualifier("fileRepo") Repository repository) {
            this.repository = repository;
        }

        Repository repository() {
            return repository;
        }
    }

    public static class AmbiguousClient {
        public AmbiguousClient(Repository repository) {
        }
    }

    public static class BlankQualifierClient {
        public BlankQualifierClient(@Qualifier("   ") Repository repository) {
        }
    }

    public static class MissingQualifierClient {
        public MissingQualifierClient(@Qualifier("nope") Repository repository) {
        }
    }

    public static class WrongTypeQualifiedClient {
        public WrongTypeQualifiedClient(@Qualifier("memoryRepo") Runnable runnable) {
        }
    }

    public static class PrimitiveDependencyClient {
        public PrimitiveDependencyClient(int value) {
        }
    }

    public static class TwoConstructors {
        public TwoConstructors() {
        }

        public TwoConstructors(Repository repository) {
        }
    }

    @Test
    void t01_singletonReturnsSameInstance() {
        SingletonCounter.constructions = 0;
        SingletonCounter.inits = 0;

        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("singleton", SingletonCounter.class);
            context.start();

            assertSame(context.getBean("singleton"), context.getBean("singleton"));
            assertEquals(1, SingletonCounter.constructions, "singleton 只应构造一次");
            assertEquals(1, SingletonCounter.inits, "singleton 只应初始化一次");
        }
    }

    @Test
    void t02_prototypeReturnsNewInstanceEachTime() {
        PrototypeCounter.inits = 0;

        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("prototype", PrototypeCounter.class, ScopeType.PROTOTYPE);
            context.start();

            assertNotSame(context.getBean("prototype"), context.getBean("prototype"));
            assertEquals(2, PrototypeCounter.inits, "prototype 每次获取都应执行一次初始化");
        }
    }

    @Test
    void t03_constructorInjectionWiresDependency() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("memoryRepo", MemoryRepository.class);
            context.register("client", RepositoryClient.class);
            context.start();

            RepositoryClient client = context.getBean(RepositoryClient.class);

            assertInstanceOf(MemoryRepository.class, client.repository());
            assertSame(context.getBean("memoryRepo"), client.repository(),
                    "注入的依赖应与容器中的单例是同一实例");
        }
    }

    @Test
    void t04_ambiguousTypeThrowsNoUniqueBean() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("memoryRepo", MemoryRepository.class);
            context.register("fileRepo", FileRepository.class);
            context.register("client", AmbiguousClient.class);
            context.start();

            assertThrows(NoUniqueBeanException.class, () -> context.getBean("client"));
        }
    }

    @Test
    void t05_qualifierSelectsBeanByName() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("memoryRepo", MemoryRepository.class);
            context.register("fileRepo", FileRepository.class);
            context.register("client", QualifiedClient.class);
            context.start();

            QualifiedClient client = context.getBean(QualifiedClient.class);

            assertEquals("file", client.repository().name());
            assertSame(context.getBean("fileRepo"), client.repository());
        }
    }

    @Test
    void t06_blankQualifierIsRejected() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("memoryRepo", MemoryRepository.class);
            context.register("client", BlankQualifierClient.class);
            context.start();

            assertThrows(BeanDefinitionException.class, () -> context.getBean("client"));
        }
    }

    @Test
    void t06_qualifierWithIncompatibleTypeIsRejected() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("memoryRepo", MemoryRepository.class);
            context.register("client", WrongTypeQualifiedClient.class);
            context.start();

            assertThrows(BeanDefinitionException.class, () -> context.getBean("client"));
        }
    }

    @Test
    void t07_qualifierTargetMissingThrowsNoSuchBean() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("client", MissingQualifierClient.class);
            context.start();

            assertThrows(NoSuchBeanException.class, () -> context.getBean("client"));
        }
    }

    @Test
    void t08_primitiveParameterIsRejected() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("client", PrimitiveDependencyClient.class);
            context.start();

            assertThrows(BeanDefinitionException.class, () -> context.getBean("client"));
        }
    }

    @Test
    void t09_multiplePublicConstructorsAreRejected() {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            context.register("twoConstructors", TwoConstructors.class);
            context.start();

            assertThrows(BeanDefinitionException.class,
                    () -> context.getBean("twoConstructors"));
        }
    }
}
