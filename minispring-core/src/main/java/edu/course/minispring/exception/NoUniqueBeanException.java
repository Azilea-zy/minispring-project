package edu.course.minispring.exception;

/**
 * 按类型获取 Bean 时存在多个候选，且没有使用 @Qualifier 消除歧义。
 */
public class NoUniqueBeanException extends MiniSpringException {

    public NoUniqueBeanException(String message) {
        super(message);
    }
}
