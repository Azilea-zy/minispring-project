
package edu.course.minispring.aop;

/**
 * 日志拦截器。
 *
 * 在目标方法执行前后记录日志，
 * 不修改目标方法原有的业务逻辑。
 */
public class LogInterceptor implements MethodInterceptor {

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {

        // 获取目标类名称和方法名称
        String className = invocation.getTarget()
                .getClass().getSimpleName();

        String methodName = invocation.getMethod().getName();

        String methodInfo = className + "." + methodName;

        // 记录方法开始执行
        System.out.println("[MiniSpring-AOP] 开始执行：" + methodInfo);

        try {
            // 继续执行后续拦截器，最终执行目标方法
            return invocation.proceed();

        } finally {
            // 无论方法正常结束还是抛出异常，都会执行
            System.out.println("[MiniSpring-AOP] 结束执行：" + methodInfo);
        }
    }
}
