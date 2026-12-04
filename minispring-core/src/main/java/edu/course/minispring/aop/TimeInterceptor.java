
package edu.course.minispring.aop;

/**
 * 耗时统计拦截器。
 *
 * 记录目标方法执行前后的时间，
 * 计算并输出方法执行耗时。
 */
public class TimeInterceptor implements MethodInterceptor {

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {

        // 获取目标类名称和方法名称
        String className = invocation.getTarget()
                .getClass().getSimpleName();

        String methodName = invocation.getMethod().getName();

        String methodInfo = className + "." + methodName;

        // 记录方法开始执行的时间（纳秒）
        long startTime = System.nanoTime();

        try {
            // 继续执行后续拦截器，最终执行目标方法
            return invocation.proceed();

        } finally {
            // 记录方法结束执行的时间
            long endTime = System.nanoTime();

            // 计算执行耗时
            long elapsedTime = endTime - startTime;

            // 将纳秒转换为毫秒
            double elapsedMillis = elapsedTime / 1_000_000.0;

            System.out.printf(
                    "[MiniSpring-AOP] 方法耗时：%s，%.3f ms%n",
                    methodInfo,
                    elapsedMillis
            );
        }
    }
}
