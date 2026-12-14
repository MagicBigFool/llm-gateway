package com.relearn.practice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * 第 3 周练习：Spring Boot IOC 实战 —— LLM 网关骨架雏形
 *
 * 场景：LLM 统一网关的核心设计——定义统一的模型接口，接多个模型实现，
 *      通过 Spring IOC 注入，主模型失败时降级到备用模型。
 *      这正是后面真实项目（阶段 1）的骨架，先把设计跑通，后面接真模型只是往里填。
 *
 * 任务：补全下面 4 个 TODO（答案见 学习/第3周_...md 折叠块）。
 * 运行：直接 run main 方法（不需要启动 Web 服务）。
 */
public class Week3Practice {

    /** 统一的模型调用接口（网关抽象层） */
    interface ChatModel {
        String name();
        String chat(String prompt);
    }

    /** 模型实现一：模拟国内 API */
    @Component("aliyun")
    static class AliyunModel implements ChatModel {
        public String name() { return "Aliyun"; }
        public String chat(String prompt) {
            if ("fail".equals(prompt)) throw new RuntimeException("主模型调用失败");
            return "[Aliyun] " + prompt;
        }
    }

    /** 模型实现二：模拟 Ollama 本地兜底 */
    @Component("ollama")
    static class OllamaModel implements ChatModel {
        public String name() { return "Ollama"; }
        public String chat(String prompt) {
            return "[Ollama] " + prompt;
        }
    }

    /** 网关服务：依赖注入 + 降级——TODO 在这里 */
    @Service
    static class GatewayService {
        private ChatModel primary;
        private ChatModel fallback;

        // TODO 1: 用构造器 + @Autowired + @Qualifier 注入两个模型实现
        // 提示：primary 注入 aliyun，fallback 注入 ollama

        public String chat(String prompt) {
            // TODO 2: 先调 primary，失败则降级调 fallback，返回实际响应的模型名
            return null;
        }
    }

    /** 配置类：开启组件扫描 */
    @Configuration
    @ComponentScan(basePackageClasses = Week3Practice.class)
    static class AppConfig {}

    public static void main(String[] args) {
        // TODO 3: 用 AnnotationConfigApplicationContext 启动 Spring 容器（传 AppConfig.class）
        // TODO 4: 从容器里拿 GatewayService，调用两次 chat：一次正常、一次传 "fail" 触发降级，打印结果
    }
}
