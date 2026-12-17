package com.khourycomputer.web.viewmodel.admin;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AdminProductDealForm {

    /*
     * False means one product.
     * True means every active product in a category.
     */
    private boolean categoryDeal;

    private Long productId;

    private Long categoryId;

    /*
     * False means an exact deal price.
     * True means a percentage discount.
     */
    private boolean percentageDiscount;

    @DecimalMin(
            value = "0.01",
            message = "Deal price must be greater than zero."
    )
    @Digits(
            integer = 8,
            fraction = 2,
            message = "Deal price must contain at most 8 whole digits and 2 decimal places."
    )
    private BigDecimal dealPrice;

    @DecimalMin(
            value = "0.01",
            message = "Discount percentage must be greater than zero."
    )
    @DecimalMax(
            value = "99.99",
            message = "Discount percentage must be lower than 100."
    )
    @Digits(
            integer = 2,
            fraction = 2,
            message = "Discount percentage must contain at most 2 decimal places."
    )
    private BigDecimal discountPercentage;

    @NotNull(message = "Start date and time are required.")
    @DateTimeFormat(
            pattern = "yyyy-MM-dd'T'HH:mm"
    )
    private LocalDateTime startsAt;

    @NotNull(message = "End date and time are required.")
    @DateTimeFormat(
            pattern = "yyyy-MM-dd'T'HH:mm"
    )
    private LocalDateTime endsAt;

    private boolean featured;

    public boolean isCategoryDeal() {
        return categoryDeal;
    }

    public void setCategoryDeal(boolean categoryDeal) {
        this.categoryDeal = categoryDeal;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public boolean isPercentageDiscount() {
        return percentageDiscount;
    }

    public void setPercentageDiscount(
            boolean percentageDiscount
    ) {
        this.percentageDiscount = percentageDiscount;
    }

    public BigDecimal getDealPrice() {
        return dealPrice;
    }

    public void setDealPrice(BigDecimal dealPrice) {
        this.dealPrice = dealPrice;
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(
            BigDecimal discountPercentage
    ) {
        this.discountPercentage = discountPercentage;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(LocalDateTime startsAt) {
        this.startsAt = startsAt;
    }

    public LocalDateTime getEndsAt() {
        return endsAt;
    }

    public void setEndsAt(LocalDateTime endsAt) {
        this.endsAt = endsAt;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }
}