package com.relearn.practice;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 第 2 周练习：并发唤醒
 *
 * 场景：增值服务（VAS）订单并发统计 —— 用 4 种方式实现线程安全。
 * 任务：补全下面 5 个 TODO。
 *
 * 要求：先自己写，卡住再看 学习/第2周_并发.md 的折叠答案。
 * 写完运行 main，把输出和代码发我 review。
 */
public class Week2Practice {

    /** TODO 1: 用 synchronized 实现线程安全的计数器 */
    static class SyncCounter {
        private int count = 0;

        public synchronized void increment() {
            // TODO: 用 synchronized 保证 count++ 的原子性
            count++;
        }

        public synchronized int getCount() {
            return count;
        }
    }

    /** TODO 2: 用 AtomicInteger（CAS）实现同一个计数器 */
    static class AtomicCounter {
        private AtomicInteger count = new AtomicInteger(0);

        public void increment() {
            // TODO: 用 AtomicInteger 的原子自增方法
            count.incrementAndGet();
        }

        public int getCount() {
            return count.get();
        }
    }

    /** TODO 3: 用 ConcurrentHashMap 实现线程安全的本地缓存 */
    static class LocalCache {
        private ConcurrentHashMap<String, Double> cache = new ConcurrentHashMap<>();

        public void put(String productType, double amount) {
            // TODO: 放入缓存
            cache.put(productType, amount);
        }

        public double get(String productType) {
            // TODO: 读取，不存在返回 0.0
            return cache.getOrDefault(
                    productType, 0.0);
        }

        /** 返回缓存快照，方便打印验证（已实现，不用改） */
        public Map<String, Double> snapshot() {
            return new java.util.TreeMap<>(cache);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int threads = 10;
        int perThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        // --- TODO 1 & 2: 两种计数器的并发测试 ---
        SyncCounter syncCounter = new SyncCounter();
        AtomicCounter atomicCounter = new AtomicCounter();

        // --- TODO 4: 用 CountDownLatch 等所有线程完成 ---
        CountDownLatch latch = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < perThread; j++) {
                        syncCounter.increment();
                        atomicCounter.increment();
                    }
                } finally {
                    // TODO: 任务完成后让 latch 减一
                    latch.countDown();
                }
            });
        }

        latch.await();

        // TODO: 主线程等待 latch 归零
        // 预期：两个计数器都应该是 10000
        System.out.println("1. synchronized 计数 = " + syncCounter.getCount() + "（预期 10000）");
        System.out.println("2. AtomicInteger 计数 = " + atomicCounter.getCount() + "（预期 10000）");

        // --- TODO 3: 本地缓存并发读写 ---
        LocalCache cache = new LocalCache();
        for (int i = 0; i < threads; i++) {
            final int n = i;
            executor.submit(() -> cache.put("类型" + (n % 3), n));
        }
        Thread.sleep(200); // 简单等待写入完成
        System.out.println("3. 缓存内容 = " + cache.snapshot());

        // --- TODO 5: CompletableFuture 并发查询聚合 ---
        List<String> types = List.of("云存储", "设备防护", "上门安装");
        double total = queryAllConcurrently(types, executor);
        System.out.println("5. 并发查询总额 = " + total + "（预期 327.9）");

        executor.shutdown();
    }

    /** TODO 5: 用 CompletableFuture 并发查多个类型并求和 */
    static double queryAllConcurrently(List<String> types, ExecutorService executor) {
        // TODO: 每个类型一个 supplyAsync 任务，allOf 等待全部完成，再 join 求和
        List<CompletableFuture<Double>> list = types.stream().map(type -> CompletableFuture.supplyAsync(() -> query(type), executor)).toList();
        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        return list.stream().mapToDouble(CompletableFuture::join).sum();
    }

    /** 模拟查询单个商品类型的销售额 */
    static double query(String type) {
        double result = switch (type) {
            case "云存储" -> 29.9;
            case "设备防护" -> 99.0;
            case "上门安装" -> 199.0;
            default -> 0.0;
        };
        try {
            Thread.sleep(50); // 模拟 IO 耗时
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return result;
    }
}
