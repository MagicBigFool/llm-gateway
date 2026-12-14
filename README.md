# LLM Gateway · Java AI 重学实战项目

一个基于 Java 21 + Spring Boot 4 的企业级 LLM 统一网关，从零开始构建：多模型接入、限流降级、语义缓存，目标是支撑"Java 后端 + AI 应用"复合型岗位的技术展示。

## 技术栈

| 类别 | 选型 |
|---|---|
| 语言 | Java 21（LTS） |
| 框架 | Spring Boot 4.1.x + Spring AI 2.0.x |
| 构建 | Maven（Wrapper 自带，无需本地安装） |
| 中间件 | Redis（语义缓存 / 分布式锁）、MySQL |
| 模型接入 | 国内大模型 API（主）+ Ollama 本地模型（降级兜底） |

## 功能规划（随学习进度推进）

- [x] 项目骨架：Spring Boot 4 + Web MVC
- [x] 集合与 Stream 练习（W1）
- [x] 并发编程练习：线程池 / JUC / CompletableFuture（W2）
- [ ] 统一 ChatModel 接口 + 多模型接入（阶段 1）
- [ ] 限流 + 熔断降级（Resilience4j，阶段 2）
- [ ] 语义缓存：问题向量化 + 相似度命中直接返回（阶段 3）
- [ ] 压测出基线数据：QPS / P99 / 缓存命中率（阶段 4）

## 运行

```bash
# 使用自带的 Maven Wrapper（无需安装 Maven）
./mvnw spring-boot:run

# 验证
curl http://localhost:8080/api/hello
```

## 说明

本仓库同时承载学习过程：`src/main/java/com/relearn/practice/` 下的各周练习代码是重新系统学习 Java 的记录，与网关项目主线并存。
