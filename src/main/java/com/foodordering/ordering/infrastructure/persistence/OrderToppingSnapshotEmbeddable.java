package com.foodordering.ordering.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public class OrderToppingSnapshotEmbeddable {

    @Column(name = "topping_id", nullable = false)
    private Long toppingId;

    @Column(name = "topping_name", nullable = false, length = 120)
    private String toppingName;

    @Column(name = "additional_price", nullable = false, precision = 14, scale = 2)
    private BigDecimal additionalPrice;

    protected OrderToppingSnapshotEmbeddable() {
    }

    public Long getToppingId() {
        return toppingId;
    }

    public void setToppingId(Long toppingId) {
        this.toppingId = toppingId;
    }

    public String getToppingName() {
        return toppingName;
    }

    public void setToppingName(String toppingName) {
        this.toppingName = toppingName;
    }

    public BigDecimal getAdditionalPrice() {
        return additionalPrice;
    }

    public void setAdditionalPrice(BigDecimal additionalPrice) {
        this.additionalPrice = additionalPrice;
    }
}
