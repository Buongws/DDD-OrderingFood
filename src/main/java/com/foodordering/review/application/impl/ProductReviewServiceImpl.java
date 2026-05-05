package com.foodordering.review.application.impl;

import com.foodordering.catalog.domain.Product;
import com.foodordering.catalog.domain.ProductNotFoundException;
import com.foodordering.catalog.domain.ProductRepository;
import com.foodordering.identity.domain.User;
import com.foodordering.identity.domain.UserNotFoundException;
import com.foodordering.identity.domain.UserRepository;
import com.foodordering.ordering.domain.OrderRepository;
import com.foodordering.review.application.ProductReviewService;
import com.foodordering.review.domain.DuplicateProductReviewException;
import com.foodordering.review.domain.InvalidReviewOperationException;
import com.foodordering.review.domain.ProductReview;
import com.foodordering.review.domain.ProductReviewRepository;
import com.foodordering.shared.util.EmailNormalizer;
import com.foodordering.shared.util.PageableFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductReviewServiceImpl implements ProductReviewService {

    private static final Sort REVIEW_SORT = Sort.by(
            Sort.Order.desc("createdAt"),
            Sort.Order.desc("id")
    );

    private final ProductReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public ProductReviewServiceImpl(
            ProductReviewRepository reviewRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            OrderRepository orderRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public ProductReview createReview(String email, Long productId, int rating, String comment) {
        User user = userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(() -> new UserNotFoundException(email));
        Product product = productRepository.findPublicById(productId)
                .orElseThrow(ProductNotFoundException::new);
        if (!orderRepository.existsCompletedOrderContainingProduct(user.id(), product.id())) {
            throw new InvalidReviewOperationException("Only completed purchases can be reviewed");
        }
        if (reviewRepository.existsByProductIdAndUserId(product.id(), user.id())) {
            throw new DuplicateProductReviewException();
        }

        ProductReview review = reviewRepository.save(ProductReview.create(
                product.id(),
                user.id(),
                user.fullName(),
                rating,
                comment
        ));
        productRepository.save(product.addRating(review.rating()));
        return review;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductReview> listProductReviews(Long productId, int page, int size) {
        productRepository.findPublicById(productId)
                .orElseThrow(ProductNotFoundException::new);
        return reviewRepository.findAllByProductId(productId, PageableFactory.create(page, size, REVIEW_SORT));
    }
}
