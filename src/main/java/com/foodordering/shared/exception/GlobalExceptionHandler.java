package com.foodordering.shared.exception;

import com.foodordering.cart.domain.CartItemNotFoundException;
import com.foodordering.cart.domain.InvalidCartOperationException;
import com.foodordering.catalog.domain.CategoryNotFoundException;
import com.foodordering.catalog.domain.InvalidCatalogOperationException;
import com.foodordering.catalog.domain.ProductNotFoundException;
import com.foodordering.catalog.domain.ProductToppingNotFoundException;
import com.foodordering.catalog.domain.ProductVariantNotFoundException;
import com.foodordering.customer.domain.CustomerAddressNotFoundException;
import com.foodordering.identity.domain.DuplicateEmailException;
import com.foodordering.identity.domain.InvalidCredentialsException;
import com.foodordering.identity.domain.InvalidTokenException;
import com.foodordering.identity.domain.UserNotFoundException;
import com.foodordering.notification.domain.InvalidNotificationOperationException;
import com.foodordering.notification.domain.NotificationNotFoundException;
import com.foodordering.ordering.domain.InvalidOrderOperationException;
import com.foodordering.ordering.domain.OrderNotFoundException;
import com.foodordering.payment.domain.InvalidPaymentOperationException;
import com.foodordering.payment.domain.PaymentNotFoundException;
import com.foodordering.promotion.domain.CouponNotFoundException;
import com.foodordering.promotion.domain.DuplicateCouponCodeException;
import com.foodordering.promotion.domain.InvalidCouponOperationException;
import com.foodordering.review.domain.DuplicateProductReviewException;
import com.foodordering.review.domain.InvalidReviewOperationException;
import com.foodordering.review.domain.ProductReviewNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return error(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler({DuplicateEmailException.class, DuplicateCouponCodeException.class, DuplicateProductReviewException.class})
    public ResponseEntity<ErrorResponse> handleConflict(RuntimeException exception, HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, exception.getMessage(), request);
    }

    @ExceptionHandler({InvalidCredentialsException.class, InvalidTokenException.class, AuthenticationException.class})
    public ResponseEntity<ErrorResponse> handleUnauthorized(RuntimeException exception, HttpServletRequest request) {
        return error(HttpStatus.UNAUTHORIZED, exception.getMessage(), request);
    }

    @ExceptionHandler({
            UserNotFoundException.class,
            CartItemNotFoundException.class,
            OrderNotFoundException.class,
            PaymentNotFoundException.class,
            CouponNotFoundException.class,
            CustomerAddressNotFoundException.class,
            CategoryNotFoundException.class,
            ProductNotFoundException.class,
            ProductVariantNotFoundException.class,
            ProductToppingNotFoundException.class,
            ProductReviewNotFoundException.class,
            NotificationNotFoundException.class
    })
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException exception, HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler({
            InvalidCatalogOperationException.class,
            InvalidCartOperationException.class,
            InvalidOrderOperationException.class,
            InvalidPaymentOperationException.class,
            InvalidCouponOperationException.class,
            InvalidReviewOperationException.class,
            InvalidNotificationOperationException.class
    })
    public ResponseEntity<ErrorResponse> handleInvalidOperation(
            RuntimeException exception,
            HttpServletRequest request
    ) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleForbidden(AccessDeniedException exception, HttpServletRequest request) {
        return error(HttpStatus.FORBIDDEN, "Access denied", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception exception, HttpServletRequest request) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error", request);
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, HttpServletRequest request) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(
                        Instant.now(),
                        status.value(),
                        status.getReasonPhrase(),
                        message,
                        request.getRequestURI()
                ));
    }
}
