
package edu.course.minispring.aop;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;

/**
 * 方法调用上下文。
 *
 * 负责保存目标对象、目标方法、方法参数和拦截器链，
 * 并通过 proceed() 控制拦截器的执行顺序。
 */
public class MethodInvocation {

    // 真正执行业务逻辑的目标对象
    private final Object target;

    // 本次需要执行的目标方法
    private final Method method;

    // 调用目标方法时传入的参数
    private final Object[] arguments;

    // 本次方法调用需要经过的拦截器链
    private final List<MethodInterceptor> interceptors;

    // 当前执行到的拦截器下标，-1 表示尚未执行
    private int currentInterceptorIndex = -1;

    /**
     * 创建一次方法调用上下文。
     *
     * @param target 目标对象
     * @param method 目标方法
     * @param arguments 方法参数
     * @param interceptors 拦截器列表
     */
    public MethodInvocation(
            Object target,
            Method method,
            Object[] arguments,
            List<MethodInterceptor> interceptors) {

        this.target = Objects.requireNonNull(target, "目标对象不能为空");
        this.method = Objects.requireNonNull(method, "目标方法不能为空");
        this.arguments = arguments == null ? new Object[0] : arguments.clone();
        this.interceptors = List.copyOf(interceptors);
    }

    /**
     * 继续执行拦截器链。
     * 如果所有拦截器都执行完毕，则调用真正的目标方法。
     *
     * @return 方法执行结果
     * @throws Throwable 方法执行过程中产生的异常
     */
    public Object proceed() throws Throwable {

        // 判断是否已经执行完所有拦截器
        if (currentInterceptorIndex == interceptors.size() - 1) {
            try {
                // 所有拦截器执行完毕，反射调用真正的业务方法
                return method.invoke(target, arguments);
            } catch (InvocationTargetException e) {
                // 取出目标方法真正抛出的异常，避免包装异常向外传播
                throw e.getCause();
            }
        }

        // 获取下一个拦截器
        MethodInterceptor interceptor =
                interceptors.get(++currentInterceptorIndex);

        // 执行当前拦截器，由它决定何时继续调用 proceed()
        return interceptor.invoke(this);
    }

    public Object getTarget() {
        return target;
    }

    public Method getMethod() {
        return method;
    }

    public Object[] getArguments() {
        return arguments.clone();
    }
}
