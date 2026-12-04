package edu.course.minispring.bean;

/**
 * Bean 获取访问统计快照。
 *
 * 使用 record 保证统计结果不可变。
 *
 * @param total 总请求次数
 * @param successful 成功请求次数
 * @param failed 失败请求次数
 */
public record BeanAccessStats(
        long total,
        long successful,
        long failed
) {

    public BeanAccessStats {
        if (total < 0 || successful < 0 || failed < 0) {
            throw new IllegalArgumentException("统计次数不能为负数");
        }

        if (total != successful + failed) {
            throw new IllegalArgumentException(
                    "总请求次数必须等于成功次数与失败次数之和"
            );
        }
    }
}