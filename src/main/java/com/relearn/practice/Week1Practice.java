package com.relearn.practice;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 第 1 周练习：集合与 Stream 唤醒
 *
 * 场景：增值服务（VAS）订单统计 —— 正好是你当年在涂鸦做的业务。
 * 任务：补全下面 5 个 TODO，用 Stream API 实现。
 *
 * 要求：先自己写，卡住再看 学习/第1周_集合与Stream.md 的提示。
 * 写完运行 main 方法，把输出和代码发给我 review。
 */
public class Week1Practice {

    /** 订单：商品类型、金额、是否有效 */
    record Order(String productType, double amount, boolean valid) {
        @Override
        public String toString() {
            return productType + " ¥" + amount;
        }
    }

    public static void main(String[] args) {
        List<Order> orders = List.of(
                new Order("云存储", 29.9, true),
                new Order("云存储", 29.9, true),
                new Order("设备防护", 99.0, true),
                new Order("设备防护", 99.0, false), // 无效订单，应被过滤
                new Order("云存储", 29.9, true),
                new Order("上门安装", 199.0, true),
                new Order("设备防护", 99.0, true)
        );

        System.out.println("1. 有效订单总金额 = " + totalValidAmount(orders));
        System.out.println("2. 按类型分组销售额 = " + salesByType(orders));
        System.out.println("3. 销售额最高的类型 = " + topProductType(orders));
        System.out.println("4. 商品类型数(去重) = " + distinctTypeCount(orders));
        System.out.println("5. 金额>50的订单(降序) = " + bigOrdersDesc(orders));
        System.out.println("6. 按销售额降序(面试追问) = " + salesByTypeSortedDesc(orders));
    }

    /** 面试追问：按销售额(value)降序返回有序 Map —— 注意 toMap 默认不保序的坑 */
    static Map<String, Double> salesByTypeSortedDesc(List<Order> orders) {
        return salesByType(orders).entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed()) // 按 value 降序
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,          // key 冲突合并函数（这里不会触发）
                        LinkedHashMap::new)); // 关键：指定保序容器，否则默认 HashMap 顺序丢失
    }

    /** TODO 1: 计算所有【有效】订单的总金额 */
    static double totalValidAmount(List<Order> orders) {
        // 提示：stream().filter(...).mapToDouble(...).sum()
        return orders.stream().filter(order -> order.valid).mapToDouble(Order::amount).sum();
    }

    /** TODO 2: 按商品类型分组，统计每类的销售额（只算有效订单） */
    static Map<String, Double> salesByType(List<Order> orders) {
        // 提示：collect(Collectors.groupingBy(..., Collectors.summingDouble(...)))
        return orders.stream().filter(order -> order.valid).collect(Collectors.groupingBy(Order::productType, Collectors.summingDouble(Order::amount)));
    }

    /** TODO 3: 找出销售额最高的商品类型（复用 TODO 2 的结果） */
    static String topProductType(List<Order> orders) {
        // 提示：salesByType(orders).entrySet().stream().max(...)
        return salesByType(orders).entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey();
    }

    /** TODO 4: 统计有效订单里有几种不同的商品类型 */
    static long distinctTypeCount(List<Order> orders) {
        // 提示：map(...).distinct().count()
        return orders.stream().filter(order -> order.valid).map(Order::productType).distinct().count();
    }

    /** TODO 5: 过滤出金额>50的有效订单，按金额降序排列 */
    static List<Order> bigOrdersDesc(List<Order> orders) {
        // 提示：filter(...).sorted(Comparator...)
        return orders.stream().filter(order -> order.valid && order.amount > 50).sorted(Comparator.comparingDouble(Order::amount).reversed()).toList();
    }
}
