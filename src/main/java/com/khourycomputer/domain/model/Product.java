package com.khourycomputer.domain.model;

import com.khourycomputer.domain.enums.ProductAvailabilityStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Product {

    private static final int LOW_STOCK_LIMIT = 3;

    private Long id;
    private String name;
    private String description;
    private String specifications;
    private BigDecimal price;
    private String brand;
    private int stockQuantity;
    private ProductAvailabilityStatus availabilityStatus;
    private String imageUrl;
    private Long categoryId;
    private Set<String> tags;
    private boolean newArrival;
    private LocalDateTime newArrivalMarkedAt;
    private boolean bestSeller;
    private LocalDateTime bestSellerMarkedAt;
    private boolean featured;
    private LocalDateTime featuredMarkedAt;
    private boolean active;

    public Product(
            Long id,
            String name,
            String description,
            String specifications,
            BigDecimal price,
            String brand,
            int stockQuantity,
            ProductAvailabilityStatus availabilityStatus,
            String imageUrl,
            Long categoryId,
            Set<String> tags,
            boolean newArrival,
            LocalDateTime newArrivalMarkedAt,
            boolean bestSeller,
            LocalDateTime bestSellerMarkedAt,
            boolean featured,
            LocalDateTime featuredMarkedAt,
            boolean active) {
        setId(id);
        setName(name);
        setDescription(description);
        setSpecifications(specifications);
        setPrice(price);
        setBrand(brand);
        setStockQuantity(stockQuantity);
        setAvailabilityStatus(availabilityStatus);
        setImageUrl(imageUrl);
        setCategoryId(categoryId);
        setTags(tags);
        setNewArrivalState(
                newArrival,
                newArrivalMarkedAt);
        setBestSellerState(
                bestSeller,
                bestSellerMarkedAt);
        setFeaturedState(
                featured,
                featuredMarkedAt);
        setActive(active);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getSpecifications() {
        return specifications;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getBrand() {
        return brand;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public ProductAvailabilityStatus getAvailabilityStatus() {
        return availabilityStatus;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public Set<String> getTags() {
        return Set.copyOf(tags);
    }

    public boolean isNewArrival() {
        return newArrival;
    }

    public LocalDateTime getNewArrivalMarkedAt() {
        return newArrivalMarkedAt;
    }

    public boolean isBestSeller() {
        return bestSeller;
    }

    public LocalDateTime getBestSellerMarkedAt() {
        return bestSellerMarkedAt;
    }

    public boolean isFeatured() {
        return featured;
    }

    public LocalDateTime getFeaturedMarkedAt() {
        return featuredMarkedAt;
    }

    public boolean isActive() {
        return active;
    }

    public void hideFromStore() {
        setActive(false);
    }

    public void showInStore() {
        setActive(true);
    }

    private void setActive(boolean active) {
        this.active = active;
    }

    public void changePrice(BigDecimal price) {
        setPrice(price);
    }

    public void changeImageUrl(String imageUrl) {
        setImageUrl(imageUrl);
    }

    public void changeStockQuantity(int stockQuantity) {
        setStockQuantity(stockQuantity);
        refreshAvailabilityStatus();
    }

    public void markAsNewArrival(LocalDateTime markedAt) {
        setNewArrivalState(true, markedAt);
    }

    public void removeNewArrivalStatus() {
        setNewArrivalState(false, null);
    }

    public void markAsBestSeller(LocalDateTime markedAt) {
        setBestSellerState(true, markedAt);
    }

    public void removeBestSellerStatus() {
        setBestSellerState(false, null);
    }

    public void markAsFeatured(LocalDateTime markedAt) {
        setFeaturedState(true, markedAt);
    }

    public void removeFeaturedStatus() {
        setFeaturedState(false, null);
    }

    public void reduceStock(int quantity) {
        validateStockAdjustmentQuantity(quantity);

        if (stockQuantity < quantity) {
            throw new IllegalStateException(
                    "Insufficient stock for product \""
                            + name
                            + "\". Requested: "
                            + quantity
                            + ", available: "
                            + stockQuantity
                            + ".");
        }

        stockQuantity -= quantity;
        refreshAvailabilityStatus();
    }

    public void restoreStock(int quantity) {
        validateStockAdjustmentQuantity(quantity);

        stockQuantity += quantity;
        refreshAvailabilityStatus();
    }

    public void markAsSoldOut() {
        this.availabilityStatus = ProductAvailabilityStatus.SOLD_OUT;
    }

    private void setId(Long id) {
        this.id = id;
    }

    private void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Product name cannot be empty.");
        }

        this.name = name.trim();
    }

    private void setDescription(String description) {
        this.description = Objects
                .requireNonNullElse(description, "")
                .trim();
    }

    private void setSpecifications(String specifications) {
        this.specifications = Objects
                .requireNonNullElse(specifications, "")
                .trim();
    }

    private void setPrice(BigDecimal price) {
        if (price == null
                || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Product price cannot be negative.");
        }

        this.price = price;
    }

    private void setBrand(String brand) {
        this.brand = Objects
                .requireNonNullElse(brand, "")
                .trim();
    }

    private void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative.");
        }

        this.stockQuantity = stockQuantity;
    }

    private void setAvailabilityStatus(
            ProductAvailabilityStatus availabilityStatus) {
        this.availabilityStatus = Objects.requireNonNullElse(
                availabilityStatus,
                ProductAvailabilityStatus.AVAILABLE);
    }

    private void setImageUrl(String imageUrl) {
        this.imageUrl = Objects
                .requireNonNullElse(imageUrl, "")
                .trim();
    }

    private void setCategoryId(Long categoryId) {
        if (categoryId == null) {
            throw new IllegalArgumentException(
                    "Product must belong to a category.");
        }

        this.categoryId = categoryId;
    }

    private void setTags(Set<String> tags) {
        this.tags = tags == null
                ? new HashSet<>()
                : new HashSet<>(tags);
    }

    private void setNewArrivalState(
            boolean newArrival,
            LocalDateTime newArrivalMarkedAt) {
        if (newArrival && newArrivalMarkedAt == null) {
            throw new IllegalArgumentException(
                    "A new arrival must have a marked time.");
        }

        if (!newArrival && newArrivalMarkedAt != null) {
            throw new IllegalArgumentException(
                    "A product that is not a new arrival "
                            + "cannot have a new-arrival marked time.");
        }

        this.newArrival = newArrival;
        this.newArrivalMarkedAt = newArrivalMarkedAt;
    }

    private void setBestSellerState(
            boolean bestSeller,
            LocalDateTime bestSellerMarkedAt) {
        if (bestSeller && bestSellerMarkedAt == null) {
            throw new IllegalArgumentException(
                    "A best seller must have a marked time.");
        }

        if (!bestSeller && bestSellerMarkedAt != null) {
            throw new IllegalArgumentException(
                    "A product that is not a best seller "
                            + "cannot have a best-seller marked time.");
        }

        this.bestSeller = bestSeller;
        this.bestSellerMarkedAt = bestSellerMarkedAt;
    }

    private void setFeaturedState(
            boolean featured,
            LocalDateTime featuredMarkedAt) {
        if (featured && featuredMarkedAt == null) {
            throw new IllegalArgumentException(
                    "A featured product must have a marked time.");
        }

        if (!featured && featuredMarkedAt != null) {
            throw new IllegalArgumentException(
                    "A product that is not featured "
                            + "cannot have a featured marked time.");
        }

        this.featured = featured;
        this.featuredMarkedAt = featuredMarkedAt;
    }

    private void validateStockAdjustmentQuantity(
            int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Stock adjustment quantity must be greater than zero.");
        }
    }

    private void refreshAvailabilityStatus() {
        if (stockQuantity == 0) {
            availabilityStatus = ProductAvailabilityStatus.SOLD_OUT;
            return;
        }

        if (stockQuantity <= LOW_STOCK_LIMIT) {
            availabilityStatus = ProductAvailabilityStatus.LOW_STOCK;
            return;
        }

        availabilityStatus = ProductAvailabilityStatus.AVAILABLE;
    }
}