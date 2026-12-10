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
mvn clean verify     # 编译 + 运行全部测试
mvn -pl minispring-core -am test   # 只跑核心模块
```

### 运行业务示例

场地登记（C 部分）：

```bash
mvn -pl demo-venue -am exec:java -Dexec.mainClass=edu.course.demo.venue.demo.VenueDemoMain
```

也可在 IDE 中直接运行 `edu.course.demo.venue.demo.VenueDemoMain` 的 `main` 方法。

图书借阅（D 部分）：运行命令待 D 完成后补充。

> 实际限制：两个示例均为教学演示，无数据库、无前端、无真实短信/邮件，数据仅存内存，进程结束后即丢失。

## 公共契约（已冻结，B/C/D 请勿修改）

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
| `@Monitored` | 方法 | B 部分 AOP 的拦截标记 |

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

- [x] A1 父工程与模块骨架、`.gitignore`
- [x] A2 注解（含运行期保留与标注位置测试）
- [x] A3 Bean 定义注册表（重复注册报错）
- [x] A4 容器状态机与外观
- [x] A5 按名 / 按类型查找语义
- [x] A6 构造器依赖注入与 `@Qualifier`
- [x] A7 循环依赖检测与创建失败恢复
- [x] A8 Scope 策略与缓存
- [x] A9 生命周期（`@Init` / `@Destroy`，销毁异常汇总）
- [x] T01–T08 共 29 个测试（`mvn clean verify` 全部通过）
- [ ] A10 Context 接入 `MetricsBeanFactory`（依赖 B 的统计组件）
- [ ] B：动态代理与访问统计装饰器
- [ ] C：场地登记示例
- [ ] D：图书借阅示例
- [ ] 设计文档与最终打包

## A10 联调契约（待 B 提供）

A 的 Context 目前直接持有 `DefaultBeanFactory`。B 完成以下类型后，A 只需在 `MiniApplicationContext` 构造处把工厂包一层，查找与创建逻辑不动：

- `BeanAccessStats`：不可变 record，字段 `total`、`successful`、`failed`，满足 `total = successful + failed`。
- `MetricsBeanFactory implements BeanFactory`：组合 `DefaultBeanFactory`；对外 `getBean(String)` 与 `getBean(Class)` 每次调用各计一次，失败也计数并原样抛出异常；内部依赖解析不重复计数。
- `MiniApplicationContext.getBeanAccessStats()`：返回当前快照；`register`、`start`、`close`、`getBeanAccessStats` 本身不计数。

联调验收：T12、T13。

## 协作约定

- 各成员先 `git pull` 再开发，按模块提交，避免改动 `minispring-core` 的公共 API。
- 需要新增扩展点时先与 A 确认，避免破坏已冻结契约。
- B/C/D 的测试统一放在 `minispring-tests` 对应包下。
