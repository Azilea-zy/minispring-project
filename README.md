# minispring-project

《软件开发框架与设计模式实践》大作业：Java 21 + Maven 多模块的迷你 IoC/AOP 框架，附场地登记与图书借阅两套示例。

## 环境要求

- JDK 21（`JAVA_HOME` 指向 JDK 21；`mvn -v` 中应显示 Java 21）
- Maven 3.9+
- 编码 UTF-8

## 模块结构

```
minispring-project/
├── pom.xml                 父工程，统一 JDK 21 / JUnit 5.10.2 / 插件版本
├── minispring-core/        框架核心（不得依赖 Spring / Guice）
├── demo-venue/             场地登记示例（C 部分）
├── demo-library/           图书借阅示例（D 部分）
└── minispring-tests/       单元测试、故障场景、跨模块集成（B/C/D 共同补充）
```

## 快速开始

```bash
mvn clean verify                    # 编译 + 运行全部测试（当前 62 个）
mvn -pl minispring-tests test       # 只跑框架与集成测试
mvn -pl demo-venue test             # 只跑场地登记测试
mvn -pl demo-library test           # 只跑图书借阅测试
```

### 运行业务示例

两个示例都先用 `compile` 编译（含依赖模块），再用 `java` 直接运行主类。

场地登记（C 部分）：

```bash
mvn -pl demo-venue -am compile
java -cp "minispring-core\target\classes;demo-venue\target\classes" edu.course.demo.venue.demo.VenueDemoMain
```

图书借阅（D 部分，含邮件与短信两种通知渠道演示）：

```bash
mvn -pl demo-library -am compile
java -cp "minispring-core\target\classes;demo-library\target\classes" edu.course.demo.library.demo.LibraryDemoMain
```

Linux / macOS 上把类路径分隔符 `;` 换成 `:`。也可在 IDE 中直接运行 `VenueDemoMain` 或 `LibraryDemoMain` 的 `main` 方法。

> 若 Windows 控制台中文显示为乱码，先执行 `chcp 65001` 切换到 UTF-8。
>
> 实际限制：两个示例均为教学演示，无数据库、无前端、无真实短信/邮件，数据仅存内存，进程结束后即丢失。未实现 `@Component` 自动扫描（属进阶选做），所有 Bean 均通过 `register(...)` 显式注册。

## 公共契约

包名统一为 `edu.course.minispring`。

### 容器 API

```java
MiniApplicationContext context = new MiniApplicationContext();
context.register("orderService", OrderService.class);                  // 默认 SINGLETON
context.register("temp", TempBean.class, ScopeType.PROTOTYPE);
context.setBeanPostProcessor(processor);                               // 仅 NEW 状态可用
context.start();
OrderService service = context.getBean(OrderService.class);
Object byName = context.getBean("orderService");
context.close();                                                       // 幂等
```

状态机：`NEW → RUNNING → CLOSED`。注册只能在 `NEW`，获取 Bean 只能在 `RUNNING`，`CLOSED` 后不可再操作。

### 注解

| 注解 | 位置 | 作用 |
|------|------|------|
| `@Qualifier("beanName")` | 构造器参数 | 同类型多候选时按名称指定 |
| `@Init` | 方法（无参） | 注入完成后调用一次 |
| `@Destroy` | 方法（无参） | `close()` 时按初始化逆序调用 |
| `@Monitored` | 实现类的 public 方法 | 经代理调用时启用日志与计时增强；标在接口方法上不生效 |

### 核心类型

- `BeanFactory`：`getBean(String)`、`<T> T getBean(Class<T>)`，供 B 做统计装饰器。
- `BeanPostProcessor`：`postProcess(String beanName, Object bean, Class<?> beanClass)`。这是 A 部分预留的**唯一代理接入点**，B 部分在此返回 JDK 动态代理对象即可。
- `Scope` / `SingletonScope` / `PrototypeScope`：作用域策略。
- 异常：`MiniSpringException` 为基类；`BeanDefinitionException`、`BeanCreationException`、`NoSuchBeanException`、`NoUniqueBeanException`、`ContainerStateException`、`CircularDependencyException`。

### Bean 编写规则

1. 每个 Bean 类必须有且只有一个 `public` 构造器。
2. 构造器参数按类型注入；同类型多候选时用 `@Qualifier` 指定名称。
3. 不支持值类型（`int`、`boolean` 等）构造器参数。
4. 构造器循环依赖会抛出 `CircularDependencyException`，消息包含完整路径，如 `a -> b -> a`。
5. 单例 Bean 在 `close()` 时逆序调用 `@Destroy`；原型 Bean 不由容器销毁。

## 当前进度

四部分代码均已合并入 main，`mvn clean verify` 全部通过。

| 部分 | 内容 | 状态 |
|------|------|------|
| A | 父工程骨架、注解、注册表、状态机、查找语义、构造器注入与 `@Qualifier`、循环依赖、Scope、生命周期、Context 接入访问统计 | 完成 |
| B | JDK 动态代理、`@Monitored`、日志与计时拦截器链、`MetricsBeanFactory` | 完成，含 T09–T11 与无接口异常测试 |
| C | 场地登记示例与 T14 集成测试 | 完成 |
| D | 图书借阅示例、五种业务模式、短信适配器与 T15–T18 测试 | 完成 |

测试分布：`minispring-tests` 42 个（框架单元测试 37 + 跨模块集成测试 5），`demo-library` 18 个，`demo-venue` 2 个，合计 62 个，0 失败 0 错误。T01–T18 全部有对应测试覆盖。

交付状态：

- 设计文档已按真实实现完成框架与两套业务说明、四张核心图、测试证据、任务分工、贡献率及四位成员的个人总结。
- 最终提交压缩包已按任务书要求生成，总 ZIP 根目录仅包含设计文档 DOCX 与源代码 ZIP；源码已在全新解压目录通过完整构建验证。

## 访问统计（A10 已接入）

`MiniApplicationContext` 内部用 `MetricsBeanFactory` 包装 `DefaultBeanFactory`，对外 `getBean(String)` 与 `getBean(Class)` 均经装饰器计数，框架内部递归解析构造器依赖不计数。

```java
BeanAccessStats stats = context.getBeanAccessStats(); // 只读快照，读取本身不计数
stats.total();      // total = successful + failed
stats.successful();
stats.failed();
```

`register`、`start`、`close`、`getBeanAccessStats` 均不计数；获取失败时沿用原有异常原样抛出，统计不吞异常。

## 协作约定

- 各成员先 `git pull` 再开发，按模块提交，避免改动 `minispring-core` 的公共 API。
- 需要新增扩展点时先与 A 确认，避免破坏已冻结契约。
- B/C/D 的测试统一放在 `minispring-tests` 对应包下。
