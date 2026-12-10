package edu.course.demo.library.config;

import edu.course.demo.library.notice.MockEmailNoticeSender;
import edu.course.minispring.MiniApplicationContext;

//邮件渠道配置：noticeSender 绑定为模拟邮件。
 // 与短信配置共用同一套核心 Bean 注册与 NoticeListener，仅替换通知渠道实现。
 
public final class LibraryEmailConfig {

    private LibraryEmailConfig() {
    }

    /**
     * @return 已启动（RUNNING）且预置好图书的容器，支持 try-with-resources
     */
    public static MiniApplicationContext createStartedContext() {
        MiniApplicationContext context = new MiniApplicationContext();
        LibraryAssembly.registerCoreBeans(context);
        context.register("noticeSender", MockEmailNoticeSender.class);
        LibraryAssembly.installProxyPostProcessor(context);
        context.start();
        LibraryAssembly.seedBooks(context);
        return context;
    }
}
