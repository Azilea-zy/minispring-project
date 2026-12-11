package edu.course.demo.library.thirdparty;

import java.util.concurrent.atomic.AtomicInteger;

// 第三方模拟短信网关客户端
public final class LegacySmsClient {

  //AtomicInteger提供原子操作
    private final AtomicInteger pushedCount = new AtomicInteger();

    public boolean pushText(String phone, String text) {
        // 模拟短信网关并记录调用
        pushedCount.incrementAndGet();
        return true;
    }

    //已发生的 pushText 调用次数，供测试核对（只读）。
    public int pushedCount() {
        return pushedCount.get();
    }
}
