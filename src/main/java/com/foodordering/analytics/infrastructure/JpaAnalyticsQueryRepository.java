package com.foodordering.analytics.infrastructure;

import com.foodordering.analytics.application.AnalyticsQueryRepository;
import com.foodordering.analytics.application.dto.BestSellingProduct;
import com.foodordering.analytics.application.dto.CustomerStatistics;
import com.foodordering.analytics.application.dto.OrderStatusCount;
import com.foodordering.analytics.application.dto.OrderStatusReport;
import com.foodordering.analytics.application.dto.RevenueSummary;
import com.foodordering.identity.domain.Role;
import com.foodordering.ordering.domain.OrderStatus;
import com.foodordering.payment.domain.PaymentStatus;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class JpaAnalyticsQueryRepository implements AnalyticsQueryRepository {

    private final EntityManager entityManager;

    public JpaAnalyticsQueryRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public RevenueSummary revenueSummary() {
        BigDecimal paidRevenue = paymentAmountByStatus(PaymentStatus.PAID);
        long paidPaymentCount = paymentCountByStatus(PaymentStatus.PAID);
        long pendingPaymentCount = paymentCountByStatus(PaymentStatus.PENDING);
        BigDecimal refundedAmount = paymentAmountByStatus(PaymentStatus.REFUNDED);
        long refundedPaymentCount = paymentCountByStatus(PaymentStatus.REFUNDED);
        long orderCount = countOrders();
        BigDecimal discountTotal = orderDiscountTotal();

        return new RevenueSummary(
                paidRevenue,
                paidPaymentCount,
                pendingPaymentCount,
                refundedAmount,
                refundedPaymentCount,
                orderCount,
                discountTotal
        );
    }

    @Override
    public OrderStatusReport orderStatusReport() {
        Map<OrderStatus, Long> counts = new EnumMap<>(OrderStatus.class);
        Arrays.stream(OrderStatus.values()).forEach(status -> counts.put(status, 0L));

        List<OrderStatusCount> statusCounts = entityManager.createQuery("""
                        select new com.foodordering.analytics.application.dto.OrderStatusCount(orderEntity.status, count(orderEntity))
                        from OrderEntity orderEntity
                        group by orderEntity.status
                        order by orderEntity.status asc
                        """, OrderStatusCount.class)
                .getResultList();
        statusCounts.forEach(statusCount -> counts.put(statusCount.status(), statusCount.count()));

        return new OrderStatusReport(
                counts.values().stream().mapToLong(Long::longValue).sum(),
                counts.get(OrderStatus.PENDING),
                counts.get(OrderStatus.CONFIRMED),
                counts.get(OrderStatus.PREPARING),
                counts.get(OrderStatus.SHIPPING),
                counts.get(OrderStatus.COMPLETED),
                counts.get(OrderStatus.CANCELLED),
                Arrays.stream(OrderStatus.values())
                        .map(status -> new OrderStatusCount(status, counts.get(status)))
                        .toList()
        );
    }

    @Override
    public Page<BestSellingProduct> bestSellingProducts(Pageable pageable) {
        List<BestSellingProduct> rows = entityManager.createQuery("""
                        select new com.foodordering.analytics.application.dto.BestSellingProduct(
                            item.productId,
                            item.productName,
                            sum(item.quantity),
                            coalesce(sum(item.subtotal), 0)
                        )
                        from OrderItemEntity item
                        where item.order.status = com.foodordering.ordering.domain.OrderStatus.COMPLETED
                        group by item.productId, item.productName
                        order by sum(item.quantity) desc, sum(item.subtotal) desc, item.productId asc
                        """, BestSellingProduct.class)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        long total = ((Number) entityManager.createNativeQuery("""
                        select count(*)
                        from (
                            select item.product_id, item.product_name
                            from order_items item
                            join customer_orders customer_order on customer_order.id = item.order_id
                            where customer_order.status = 'COMPLETED'
                            group by item.product_id, item.product_name
                        ) best_selling_product_groups
                        """)
                .getSingleResult()).longValue();

        return new PageImpl<>(rows, pageable, total);
    }

    @Override
    public CustomerStatistics customerStatistics(int recentDays) {
        Instant recentSince = Instant.now().minus(recentDays, ChronoUnit.DAYS);
        long totalCustomers = entityManager.createQuery("""
                        select count(userEntity)
                        from UserEntity userEntity
                        where userEntity.role = :role
                        """, Long.class)
                .setParameter("role", Role.CUSTOMER)
                .getSingleResult();
        long recentCustomers = entityManager.createQuery("""
                        select count(userEntity)
                        from UserEntity userEntity
                        where userEntity.role = :role
                          and userEntity.createdAt >= :recentSince
                        """, Long.class)
                .setParameter("role", Role.CUSTOMER)
                .setParameter("recentSince", recentSince)
                .getSingleResult();

        return new CustomerStatistics(totalCustomers, recentCustomers, recentDays);
    }

    private BigDecimal paymentAmountByStatus(PaymentStatus status) {
        return entityManager.createQuery("""
                        select coalesce(sum(payment.amount), 0)
                        from PaymentEntity payment
                        where payment.status = :status
                        """, BigDecimal.class)
                .setParameter("status", status)
                .getSingleResult();
    }

    private long paymentCountByStatus(PaymentStatus status) {
        return entityManager.createQuery("""
                        select count(payment)
                        from PaymentEntity payment
                        where payment.status = :status
                        """, Long.class)
                .setParameter("status", status)
                .getSingleResult();
    }

    private long countOrders() {
        return entityManager.createQuery("""
                        select count(orderEntity)
                        from OrderEntity orderEntity
                        """, Long.class)
                .getSingleResult();
    }

    private BigDecimal orderDiscountTotal() {
        return entityManager.createQuery("""
                        select coalesce(sum(orderEntity.discountAmount), 0)
                        from OrderEntity orderEntity
                        """, BigDecimal.class)
                .getSingleResult();
    }
}
