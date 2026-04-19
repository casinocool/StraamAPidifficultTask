package org.example;

import java.lang.invoke.StringConcatFactory;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

class TestDataGenerator {

    public static List<Order> generateOrders() {
        List<Order> orders = new ArrayList<>();

        // Города
        String[] cities = {"Москва", "Санкт-Петербург", "Казань", "Екатеринбург", "Новосибирск"};

        // Категории товаров
        String[] categories = {"Electronics", "Clothing", "Books", "Home", "Sports"};

        // Товары с ценами
        Map<String, ProductInfo> products = Map.ofEntries(
                Map.entry("P001", new ProductInfo("Electronics", new BigDecimal("899.99"), new BigDecimal("50.00"))),
                Map.entry("P002", new ProductInfo("Electronics", new BigDecimal("1299.99"), new BigDecimal("100.00"))),
                Map.entry("P003", new ProductInfo("Electronics", new BigDecimal("199.99"), new BigDecimal("0.00"))),
                Map.entry("P004", new ProductInfo("Clothing", new BigDecimal("49.99"), new BigDecimal("10.00"))),
                Map.entry("P005", new ProductInfo("Clothing", new BigDecimal("89.99"), new BigDecimal("15.00"))),
                Map.entry("P006", new ProductInfo("Clothing", new BigDecimal("29.99"), new BigDecimal("0.00"))),
                Map.entry("P007", new ProductInfo("Books", new BigDecimal("15.99"), new BigDecimal("2.00"))),
                Map.entry("P008", new ProductInfo("Books", new BigDecimal("24.99"), new BigDecimal("5.00"))),
                Map.entry("P009", new ProductInfo("Books", new BigDecimal("9.99"), new BigDecimal("0.00"))),
                Map.entry("P010", new ProductInfo("Home", new BigDecimal("199.99"), new BigDecimal("20.00"))),
                Map.entry("P011", new ProductInfo("Home", new BigDecimal("79.99"), new BigDecimal("10.00"))),
                Map.entry("P012", new ProductInfo("Home", new BigDecimal("349.99"), new BigDecimal("50.00"))),
                Map.entry("P013", new ProductInfo("Sports", new BigDecimal("129.99"), new BigDecimal("20.00"))),
                Map.entry("P014", new ProductInfo("Sports", new BigDecimal("59.99"), new BigDecimal("5.00"))),
                Map.entry("P015", new ProductInfo("Sports", new BigDecimal("899.99"), new BigDecimal("100.00")))
        );

        // Покупатели
        String[] customers = {"C001", "C002", "C003", "C004", "C005", "C006", "C007", "C008", "C009", "C010"};

        // Способы оплаты
        PaymentMethod[] payments = PaymentMethod.values();

        // Статусы заказов с весами (DELIVERED чаще всего)
        OrderStatus[] statuses = {
                OrderStatus.DELIVERED, OrderStatus.DELIVERED, OrderStatus.DELIVERED,
                OrderStatus.DELIVERED, OrderStatus.DELIVERED, OrderStatus.DELIVERED,
                OrderStatus.CANCELED, OrderStatus.CANCELED,
                OrderStatus.RETURNED,
                OrderStatus.IN_TRANSIT, OrderStatus.IN_TRANSIT
        };

        Random random = new Random(42); // Фиксированный seed для воспроизводимости

        LocalDateTime startDate = LocalDateTime.of(2024, 1, 1, 0, 0);

        // Генерируем 200 заказов
        for (int i = 0; i < 200; i++) {
            String orderId = "ORD" + String.format("%04d", i);
            String customerId = customers[random.nextInt(customers.length)];

            // Случайная дата в пределах 3 месяцев
            LocalDateTime timestamp = startDate.plusDays(random.nextInt(90))
                    .plusHours(random.nextInt(24))
                    .plusMinutes(random.nextInt(60));

            // Случайный город
            String city = cities[random.nextInt(cities.length)];

            // Случайный способ оплаты
            PaymentMethod payment = payments[random.nextInt(payments.length)];

            // Случайный статус
            OrderStatus status = statuses[random.nextInt(statuses.length)];

            // Генерируем 1-5 товаров в заказе
            int itemCount = random.nextInt(5) + 1;
            List<OrderItem> items = new ArrayList<>();

            // Выбираем случайные товары без повторов в одном заказе
            List<String> productIds = new ArrayList<>(products.keySet());
            Collections.shuffle(productIds, random);

            for (int j = 0; j < itemCount && j < productIds.size(); j++) {
                String productId = productIds.get(j);
                ProductInfo info = products.get(productId);

                int quantity = random.nextInt(5) + 1;

                items.add(new OrderItem(
                        productId,
                        info.category,
                        quantity,
                        info.price,
                        info.discount
                ));
            }

            orders.add(new Order(
                    orderId,
                    customerId,
                    timestamp,
                    items,
                    payment,
                    city,
                    status
            ));
        }

        // Добавим несколько специальных заказов для проверки граничных случаев

        // 1. Город только с одним заказом
        orders.add(new Order(
                "ORD9991", "C999", LocalDateTime.now(),
                List.of(new OrderItem("P007", "Books", 1, new BigDecimal("15.99"), BigDecimal.ZERO)),
                PaymentMethod.CARD, "Владивосток", OrderStatus.DELIVERED
        ));

        // 2. Заказ только с RETURNED статусом (для проверки returnRate = 100%)
        orders.add(new Order(
                "ORD9992", "C998", LocalDateTime.now(),
                List.of(new OrderItem("P001", "Electronics", 1, new BigDecimal("899.99"), new BigDecimal("50.00"))),
                PaymentMethod.DIGITAL_WALLET, "Сочи", OrderStatus.RETURNED
        ));
        orders.add(new Order(
                "ORD9993", "C998", LocalDateTime.now(),
                List.of(new OrderItem("P002", "Electronics", 2, new BigDecimal("1299.99"), new BigDecimal("100.00"))),
                PaymentMethod.DIGITAL_WALLET, "Сочи", OrderStatus.RETURNED
        ));

        // 3. Крупный заказ для проверки выручки
        List<OrderItem> bigItems = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            bigItems.add(new OrderItem(
                    "P003", "Electronics", 5,
                    new BigDecimal("199.99"), BigDecimal.ZERO
            ));
        }
        orders.add(new Order(
                "ORD9994", "C997", LocalDateTime.now(),
                bigItems, PaymentMethod.BONUS_POINTS, "Москва", OrderStatus.DELIVERED
        ));

        return orders;
    }


    // Вспомогательный класс
    private record ProductInfo(String category, BigDecimal price, BigDecimal discount) {
    }
}
record Order(
        String orderId,
        String customerId,
        LocalDateTime timestamp,
        List<OrderItem> items,
        PaymentMethod paymentMethod,
        String deliverCity,
        OrderStatus status

){}
record OrderItem(
        String productId,
        String category,
        int quantity,
        BigDecimal price,
        BigDecimal discount

){}
enum PaymentMethod{
    CARD,
    CASH_ON_DELIVERY,
    DIGITAL_WALLET,
    BONUS_POINTS
}
enum OrderStatus{
    DELIVERED,
    CANCELED,
    RETURNED,
    IN_TRANSIT
}
record CityStats(
        long totalOrders,
        BigDecimal totalRevenue,
        BigDecimal avgOrderValue,
        String topCategory,
        PaymentMethod mostUsedPayment,
        double returnRate
){}
class CityStatsCollect{
    public static Map<String,CityStats> func(List<Order> orders){
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::deliverCity,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                cityOrders->{
                                    long totalOrders=cityOrders.size();

                                    BigDecimal totalRevenue= cityOrders.stream()
                                            .flatMap(o->o.items().stream()
                                                    .map(item->item.price().subtract(item.discount()).multiply(BigDecimal.valueOf(item.quantity())))).reduce(BigDecimal.ZERO,BigDecimal::add);

                                    BigDecimal avgOrderValue = totalRevenue.divide(
                                            BigDecimal.valueOf(totalOrders),
                                            RoundingMode.HALF_UP
                                    );

                                    String topCategory=cityOrders.stream().flatMap(o->o.items().stream()).collect(Collectors.groupingBy(OrderItem::category,Collectors.reducing(BigDecimal.ZERO,(OrderItem oderItem)->oderItem.price().subtract(oderItem.discount()).multiply(BigDecimal.valueOf(oderItem.quantity())),BigDecimal::add))).entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("NONE");

                                    PaymentMethod mostUsedPayment = cityOrders.stream().collect(Collectors.groupingBy(Order::paymentMethod,Collectors.counting())).entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(PaymentMethod.CARD);

                                    double returnRate = cityOrders.stream().collect(Collectors.filtering(item->item.status()==OrderStatus.RETURNED,Collectors.counting()))/(totalOrders*1.0)*100;

                                    return new CityStats(totalOrders,totalRevenue,avgOrderValue,topCategory,mostUsedPayment,returnRate);
                                }
                )
                )
                );
    }
}
public class Main {
    public static void main(String[] args) {
        // Генерируем тестовые данные
        List<Order> orders = TestDataGenerator.generateOrders();

        System.out.println("=== СТАТИСТИКА ПО ГОРОДАМ ===");
        System.out.println("Всего заказов: " + orders.size());
        System.out.println("Уникальных городов: " +
                orders.stream().map(Order::deliverCity).distinct().count());
        System.out.println();

        // Запускаем наш коллектор
        Map<String, CityStats> stats = CityStatsCollect.func(orders);

        // Выводим результаты
        stats.forEach((city, stat) -> {
            System.out.println("=== " + city + " ===");
            System.out.printf("  Заказов: %d%n", stat.totalOrders());
            System.out.printf("  Выручка: $%.2f%n", stat.totalRevenue());
            System.out.printf("  Средний чек: $%.2f%n", stat.avgOrderValue());
            System.out.printf("  Топ категория: %s%n", stat.topCategory());
            System.out.printf("  Популярная оплата: %s%n", stat.mostUsedPayment());
            System.out.printf("  Возвраты: %.1f%%%n", stat.returnRate());
            System.out.println();
        });

        // Проверка граничных случаев
        System.out.println("=== ПРОВЕРКА ГРАНИЧНЫХ СЛУЧАЕВ ===");

        CityStats vladivostok = stats.get("Владивосток");
        if (vladivostok != null) {
            System.out.println("Владивосток (1 заказ):");
            System.out.printf("  Средний чек = выручка? %s%n",
                    vladivostok.avgOrderValue().compareTo(vladivostok.totalRevenue()) == 0
                            ? "✅ Да" : "❌ Нет");
        }

        CityStats sochi = stats.get("Сочи");
        if (sochi != null) {
            System.out.println("Сочи (только возвраты):");
            System.out.printf("  returnRate = %.1f%% (ожидается 100%%)%n", sochi.returnRate());
        }
    }
}