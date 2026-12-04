package edu.course.minispring.aop;

/**
 * 方法拦截器接口。
 *
 * 所有拦截器都需要实现该接口，
 * 用于在目标方法执行前后增加额外逻辑。
 */
@FunctionalInterface
public interface MethodInterceptor {

    /**
     * 执行拦截逻辑。
     *
     * @param invocation 当前方法调用上下文
     * @return 目标方法的执行结果
     * @throws Throwable 目标方法或拦截器执行过程中产生的异常
     */
    Object invoke(MethodInvocation invocation) throws Throwable;
}
