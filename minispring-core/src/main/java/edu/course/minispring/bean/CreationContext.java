package edu.course.minispring.bean;

import edu.course.minispring.exception.CircularDependencyException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 记录当前线程的 Bean 创建链，用于检测构造器循环依赖并生成完整路径。
 * 本课程项目按单线程使用。
 */
public final class CreationContext {

    private final Deque<String> stack = new ArrayDeque<>();
    private final Set<String> creating = new HashSet<>();

    /**
     * 进入创建流程；若该 Bean 已在创建链中，抛出带路径的循环依赖异常。
     */
    public void enter(String beanName) {
        if (!creating.add(beanName)) {
            List<String> path = new ArrayList<>(stack);
            path.add(beanName);
            throw new CircularDependencyException("检测到循环依赖: " + String.join(" -> ", path));
        }
        stack.addLast(beanName);
    }

    public void exit() {
        if (stack.isEmpty()) {
            return;
        }
        String beanName = stack.removeLast();
        creating.remove(beanName);
    }

    public void reset() {
        stack.clear();
        creating.clear();
    }
}
