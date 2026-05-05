package com.foodordering.ordering.application.impl;

import com.foodordering.cart.domain.Cart;
import com.foodordering.cart.domain.CartItem;
import com.foodordering.cart.domain.CartRepository;
import com.foodordering.catalog.domain.Product;
import com.foodordering.catalog.domain.ProductNotFoundException;
import com.foodordering.catalog.domain.ProductRepository;
import com.foodordering.catalog.domain.ProductTopping;
import com.foodordering.catalog.domain.ProductToppingRepository;
import com.foodordering.catalog.domain.ProductVariant;
import com.foodordering.catalog.domain.ProductVariantRepository;
import com.foodordering.customer.domain.CustomerAddress;
import com.foodordering.customer.domain.CustomerAddressNotFoundException;
import com.foodordering.customer.domain.CustomerAddressRepository;
import com.foodordering.identity.domain.User;
import com.foodordering.identity.domain.UserNotFoundException;
import com.foodordering.identity.domain.UserRepository;
import com.foodordering.notification.application.NotificationService;
import com.foodordering.ordering.application.OrderService;
import com.foodordering.ordering.domain.InvalidOrderOperationException;
import com.foodordering.ordering.domain.Order;
import com.foodordering.ordering.domain.OrderAddressSnapshot;
import com.foodordering.ordering.domain.OrderDiscountSnapshot;
import com.foodordering.ordering.domain.OrderItemSnapshot;
import com.foodordering.ordering.domain.OrderNotFoundException;
import com.foodordering.ordering.domain.OrderRepository;
import com.foodordering.ordering.domain.OrderStatus;
import com.foodordering.ordering.domain.OrderToppingSnapshot;
import com.foodordering.payment.application.PaymentService;
import com.foodordering.payment.domain.PaymentStatus;
import com.foodordering.promotion.application.PromotionService;
import com.foodordering.promotion.domain.CouponDiscount;
import com.foodordering.shared.util.EmailNormalizer;
import com.foodordering.shared.util.PageableFactory;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Sort ORDER_HISTORY_SORT = Sort.by(
            Sort.Order.desc("createdAt"),
            Sort.Order.desc("id")
    );

    private final UserRepository userRepository;
    private final CustomerAddressRepository addressRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductToppingRepository toppingRepository;
    private final OrderRepository orderRepository;
    private final PaymentService paymentService;
    private final PromotionService promotionService;
    private final NotificationService notificationService;

    public OrderServiceImpl(
            UserRepository userRepository,
            CustomerAddressRepository addressRepository,
            CartRepository cartRepository,
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            ProductToppingRepository toppingRepository,
            OrderRepository orderRepository,
            PaymentService paymentService,
            PromotionService promotionService,
            NotificationService notificationService
    ) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.toppingRepository = toppingRepository;
        this.orderRepository = orderRepository;
        this.paymentService = paymentService;
        this.promotionService = promotionService;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public Order createOrder(String email, Long addressId, String customerNote, String couponCode) {
        User user = currentUser(email);
        CustomerAddress address = addressRepository.findByIdAndUserId(addressId, user.id())
                .orElseThrow(CustomerAddressNotFoundException::new);
        Cart cart = cartRepository.findByUserId(user.id())
                .orElseThrow(() -> new InvalidOrderOperationException("Cart is empty"));
        if (cart.items().isEmpty()) {
            throw new InvalidOrderOperationException("Cart is empty");
        }

        List<OrderItemSnapshot> itemSnapshots = cart.items().stream().map(this::snapshotItem).toList();
        BigDecimal subtotal = itemSnapshots.stream()
                .map(OrderItemSnapshot::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        CouponDiscount couponDiscount = null;
        if (hasText(couponCode)) {
            couponDiscount = promotionService.validateForOrder(user.id(), couponCode, subtotal);
        }
        Order order = Order.create(
                user.id(),
                snapshotAddress(address),
                itemSnapshots,
                customerNote,
                toOrderDiscount(couponDiscount)
        );
        Order savedOrder = orderRepository.save(order);
        paymentService.createCodPayment(savedOrder.id(), savedOrder.userId(), savedOrder.total());
        if (couponDiscount != null) {
            promotionService.recordUsage(savedOrder.userId(), savedOrder.id(), couponDiscount);
        }
        cartRepository.save(cart.clearItems());
        return attachPayment(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Order> listCustomerOrders(String email, int page, int size) {
        User user = currentUser(email);
        return orderRepository.findAllByUserId(user.id(), PageableFactory.create(page, size, ORDER_HISTORY_SORT))
                .map(this::attachPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getCustomerOrder(String email, Long orderId) {
        User user = currentUser(email);
        return orderRepository.findByIdAndUserId(orderId, user.id())
                .map(this::attachPayment)
                .orElseThrow(OrderNotFoundException::new);
    }

    @Override
    @Transactional
    public Order cancelCustomerOrder(String email, Long orderId) {
        User user = currentUser(email);
        Order order = orderRepository.findByIdAndUserId(orderId, user.id())
                .orElseThrow(OrderNotFoundException::new);
        Order cancelledOrder = orderRepository.save(order.cancelByCustomer());
        paymentService.cancelPendingForOrder(cancelledOrder.id());
        notificationService.notifyOrderCancelled(cancelledOrder);
        return attachPayment(cancelledOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Order> listAdminOrders(int page, int size) {
        return orderRepository.findAll(PageableFactory.create(page, size, ORDER_HISTORY_SORT))
                .map(this::attachPayment);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getAdminOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .map(this::attachPayment)
                .orElseThrow(OrderNotFoundException::new);
    }

    @Override
    @Transactional
    public Order updateAdminStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(OrderNotFoundException::new);
        Order updatedOrder = orderRepository.save(order.updateStatus(status));
        if (status == OrderStatus.CANCELLED) {
            paymentService.cancelPendingForOrder(updatedOrder.id());
        }
        if (status == OrderStatus.COMPLETED) {
            paymentService.markPaidIfPending(updatedOrder.id());
        }
        if (status == OrderStatus.CANCELLED) {
            notificationService.notifyOrderCancelled(updatedOrder);
        } else {
            notificationService.notifyOrderStatusUpdated(updatedOrder);
        }
        return attachPayment(updatedOrder);
    }

    @Override
    @Transactional
    public Order updateAdminPaymentStatus(Long orderId, PaymentStatus status) {
        orderRepository.findById(orderId)
                .orElseThrow(OrderNotFoundException::new);
        paymentService.updateStatusForOrder(orderId, status);
        return getAdminOrder(orderId);
    }

    private OrderAddressSnapshot snapshotAddress(CustomerAddress address) {
        return new OrderAddressSnapshot(
                address.id(),
                address.recipientName(),
                address.phoneNumber(),
                address.streetAddress(),
                address.ward(),
                address.district(),
                address.city(),
                address.latitude(),
                address.longitude()
        );
    }

    private OrderItemSnapshot snapshotItem(CartItem item) {
        Product product = productRepository.findPublicById(item.productId())
                .orElseThrow(ProductNotFoundException::new);
        ProductVariant variant = null;
        if (item.variantId() != null) {
            variant = variantRepository.findByIdAndProductId(item.variantId(), product.id())
                    .filter(ProductVariant::available)
                    .orElseThrow(() -> new InvalidOrderOperationException("Product variant is not available"));
        }

        Map<Long, ProductTopping> availableToppings = toppingRepository.findAllAvailableByProductId(product.id())
                .stream()
                .collect(Collectors.toMap(ProductTopping::id, Function.identity()));
        List<ProductTopping> toppings = item.toppingIds()
                .stream()
                .map(availableToppings::get)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(ProductTopping::displayOrder).thenComparing(ProductTopping::id))
                .toList();
        if (toppings.size() != item.toppingIds().size()) {
            throw new InvalidOrderOperationException("Product topping is not available");
        }

        BigDecimal unitPrice = product.basePrice();
        BigDecimal variantAdditionalPrice = BigDecimal.ZERO;
        if (variant != null) {
            variantAdditionalPrice = variant.additionalPrice();
            unitPrice = unitPrice.add(variantAdditionalPrice);
        }
        List<OrderToppingSnapshot> toppingSnapshots = toppings.stream()
                .map(topping -> new OrderToppingSnapshot(topping.id(), topping.name(), topping.additionalPrice()))
                .toList();
        unitPrice = toppingSnapshots.stream()
                .map(OrderToppingSnapshot::additionalPrice)
                .reduce(unitPrice, BigDecimal::add);
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity()));
        return new OrderItemSnapshot(
                null,
                product.id(),
                product.name(),
                product.basePrice(),
                variant == null ? null : variant.id(),
                variant == null ? null : variant.name(),
                variantAdditionalPrice,
                toppingSnapshots,
                item.quantity(),
                unitPrice,
                subtotal
        );
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(() -> new UserNotFoundException(email));
    }

    private OrderDiscountSnapshot toOrderDiscount(CouponDiscount discount) {
        if (discount == null) {
            return null;
        }
        return new OrderDiscountSnapshot(
                discount.coupon().id(),
                discount.coupon().code(),
                discount.coupon().discountType().name(),
                discount.coupon().discountValue(),
                discount.subtotal(),
                discount.discountAmount(),
                discount.finalTotal()
        );
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private Order attachPayment(Order order) {
        return paymentService.findSummaryByOrderId(order.id())
                .map(order::withPayment)
                .orElse(order);
    }
}
