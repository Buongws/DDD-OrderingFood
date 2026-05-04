package com.foodordering.ordering.application;

import com.foodordering.ordering.domain.Order;
import com.foodordering.ordering.domain.OrderStatus;
import com.foodordering.payment.domain.PaymentStatus;
import org.springframework.data.domain.Page;

public interface OrderService {

    Order createOrder(String email, Long addressId, String customerNote, String couponCode);

    Page<Order> listCustomerOrders(String email, int page, int size);

    Order getCustomerOrder(String email, Long orderId);

    Order cancelCustomerOrder(String email, Long orderId);

    Page<Order> listAdminOrders(int page, int size);

    Order getAdminOrder(Long orderId);

    Order updateAdminStatus(Long orderId, OrderStatus status);

    Order updateAdminPaymentStatus(Long orderId, PaymentStatus status);
}
