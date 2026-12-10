package edu.course.demo.library.config;

import edu.course.demo.library.adapter.SmsNoticeAdapter;
import edu.course.demo.library.thirdparty.LegacySmsClient;
import edu.course.minispring.MiniApplicationContext;

//短信渠道配置：noticeSender 绑定为短信适配器，第三方客户端一并注册。
// 与邮件配置的差异仅在 noticeSender 的实现，验证切换渠道无需修改工作流与监听器。
public final class LibrarySmsConfig {

    private LibrarySmsConfig() {
    }

    /**
     * @return 已启动（RUNNING）且预置好图书的容器，支持 try-with-resources
     */
    public static MiniApplicationContext createStartedContext() {
        MiniApplicationContext context = new MiniApplicationContext();
        LibraryAssembly.registerCoreBeans(context);
        context.register("legacySmsClient", LegacySmsClient.class);
        context.register("noticeSender", SmsNoticeAdapter.class);
        LibraryAssembly.installProxyPostProcessor(context);
        context.start();
        LibraryAssembly.seedBooks(context);
        return context;
    }
}
