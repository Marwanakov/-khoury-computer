package com.khourycomputer.web.controller;

import com.khourycomputer.application.dto.category.CategoryResponse;
import com.khourycomputer.application.dto.product.ProductResponse;
import com.khourycomputer.application.service.CategoryApplicationService;
import com.khourycomputer.application.service.ProductApplicationService;
import com.khourycomputer.domain.enums.ProductAvailabilityStatus;
import com.khourycomputer.application.dto.recommendation.ProductRecommendationResponse;
import com.khourycomputer.application.service.ProductRecommendationService;
import com.khourycomputer.web.viewmodel.product.ProductRecommendationSectionFactory;
import com.khourycomputer.application.service.ProductImageApplicationService;
import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

import com.khourycomputer.application.dto.deal.ProductDealResponse;
import com.khourycomputer.application.service.ProductDealApplicationService;
import com.khourycomputer.web.viewmodel.product.ProductCardViewModel;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
public class PublicProductController {

        private static final int PRODUCT_BATCH_SIZE = 30;

        private final ProductApplicationService productApplicationService;
        private final CategoryApplicationService categoryApplicationService;
        private final ProductDealApplicationService productDealApplicationService;
        private final ProductRecommendationService productRecommendationService;
        private final ProductRecommendationSectionFactory productRecommendationSectionFactory;
        private final ProductImageApplicationService productImageApplicationService;

        public PublicProductController(
                        ProductApplicationService productApplicationService,
                        CategoryApplicationService categoryApplicationService,
                        ProductDealApplicationService productDealApplicationService,
                        ProductRecommendationService productRecommendationService,
                        ProductRecommendationSectionFactory productRecommendationSectionFactory,
                        ProductImageApplicationService productImageApplicationService) {
                this.productApplicationService = productApplicationService;

                this.categoryApplicationService = categoryApplicationService;

                this.productDealApplicationService = productDealApplicationService;

                this.productRecommendationService = productRecommendationService;

                this.productRecommendationSectionFactory = productRecommendationSectionFactory;

                this.productImageApplicationService = productImageApplicationService;
        }

        @GetMapping("/products")
        public String showProductsPage(
                        @RequestParam(required = false) String keyword,

                        @RequestParam(required = false) Long categoryId,

                        @RequestParam(required = false) String brand,

                        @RequestParam(required = false) ProductAvailabilityStatus status,

                        @RequestParam(required = false) BigDecimal minPrice,

                        @RequestParam(required = false) BigDecimal maxPrice,

                        @RequestParam(defaultValue = "false") boolean dealsOnly,

                        @RequestParam(defaultValue = "false") boolean newArrivalsOnly,

                        @RequestParam(defaultValue = "false") boolean bestSellersOnly,

                        Model model) {

                ProductCardBatch productBatch = createProductCardBatch(
                                keyword,
                                categoryId,
                                brand,
                                status,
                                minPrice,
                                maxPrice,
                                dealsOnly,
                                newArrivalsOnly,
                                bestSellersOnly,
                                0);

                model.addAttribute(
                                "productCards",
                                productBatch.productCards());

                model.addAttribute(
                                "nextProductOffset",
                                productBatch.nextOffset());

                model.addAttribute(
                                "hasMoreProducts",
                                productBatch.hasMore());

                model.addAttribute(
                                "categories",
                                categoryApplicationService.listCategories());

                model.addAttribute(
                                "availabilityStatuses",
                                ProductAvailabilityStatus.values());

                model.addAttribute(
                                "keyword",
                                keyword);

                model.addAttribute(
                                "selectedCategoryId",
                                categoryId);

                model.addAttribute(
                                "brand",
                                brand);

                model.addAttribute(
                                "selectedStatus",
                                status);

                model.addAttribute(
                                "minPrice",
                                minPrice);

                model.addAttribute(
                                "maxPrice",
                                maxPrice);

                model.addAttribute(
                                "dealsOnly",
                                dealsOnly);

                model.addAttribute(
                                "newArrivalsOnly",
                                newArrivalsOnly);

                model.addAttribute(
                                "bestSellersOnly",
                                bestSellersOnly);

                return "public/products";
        }

        @GetMapping("/products/load-more")
        public String loadMoreProducts(
                        @RequestParam(required = false) String keyword,
                        @RequestParam(required = false) Long categoryId,
                        @RequestParam(required = false) String brand,
                        @RequestParam(required = false) ProductAvailabilityStatus status,
                        @RequestParam(required = false) BigDecimal minPrice,
                        @RequestParam(required = false) BigDecimal maxPrice,
                        @RequestParam(defaultValue = "false") boolean dealsOnly,
                        @RequestParam(defaultValue = "false") boolean newArrivalsOnly,
                        @RequestParam(defaultValue = "false") boolean bestSellersOnly,
                        @RequestParam(defaultValue = "30") int offset,
                        Model model) {

                ProductCardBatch productBatch = createProductCardBatch(
                                keyword,
                                categoryId,
                                brand,
                                status,
                                minPrice,
                                maxPrice,
                                dealsOnly,
                                newArrivalsOnly,
                                bestSellersOnly,
                                offset);

                model.addAttribute(
                                "productCards",
                                productBatch.productCards());

                model.addAttribute(
                                "nextProductOffset",
                                productBatch.nextOffset());

                model.addAttribute(
                                "hasMoreProducts",
                                productBatch.hasMore());

                model.addAttribute("keyword", keyword);
                model.addAttribute("selectedCategoryId", categoryId);
                model.addAttribute("brand", brand);
                model.addAttribute("selectedStatus", status);
                model.addAttribute("minPrice", minPrice);
                model.addAttribute("maxPrice", maxPrice);
                model.addAttribute("dealsOnly", dealsOnly);
                model.addAttribute("newArrivalsOnly", newArrivalsOnly);
                model.addAttribute("bestSellersOnly", bestSellersOnly);

                return "fragments/product-cards :: productBatch";
        }

        @GetMapping("/products/{productId}")
        public String showProductDetailsPage(
                        @PathVariable Long productId,
                        Authentication authentication,
                        Model model) {
                ProductResponse product = isAdmin(authentication)
                                ? productApplicationService.getProductById(
                                                productId)
                                : productApplicationService
                                                .getVisibleProductById(productId);

                CategoryResponse category = categoryApplicationService.getCategoryById(
                                product.categoryId());

                ProductDealResponse activeDeal = productDealApplicationService
                                .findActiveDealByProductId(
                                                productId);

                List<ProductRecommendationResponse> recommendations = productRecommendationService
                                .recommendAlternatives(productId);

                var productImages = productImageApplicationService.listProductImages(
                                productId);

                model.addAttribute(
                                "product",
                                product);

                model.addAttribute(
                                "category",
                                category);

                model.addAttribute(
                                "activeDeal",
                                activeDeal);

                model.addAttribute(
                                "recommendationSections",
                                productRecommendationSectionFactory
                                                .createSections(recommendations));

                model.addAttribute(
                                "productImages",
                                productImages);

                return "public/product-details";
        }

        private ProductCardBatch createProductCardBatch(
                        String keyword,
                        Long categoryId,
                        String brand,
                        ProductAvailabilityStatus status,
                        BigDecimal minPrice,
                        BigDecimal maxPrice,
                        boolean dealsOnly,
                        boolean newArrivalsOnly,
                        boolean bestSellersOnly,
                        int requestedOffset) {

                List<ProductResponse> filteredProducts = productApplicationService
                                .filterStorefrontProducts(
                                                keyword,
                                                categoryId,
                                                brand,
                                                status,
                                                minPrice,
                                                maxPrice,
                                                newArrivalsOnly,
                                                bestSellersOnly);

                Map<Long, ProductDealResponse> activeDealsByProductId = productDealApplicationService
                                .listActiveDeals()
                                .stream()
                                .collect(
                                                Collectors.toMap(
                                                                ProductDealResponse::productId,
                                                                Function.identity(),
                                                                (firstDeal, secondDeal) -> firstDeal));

                List<ProductResponse> eligibleProducts = filteredProducts.stream()
                                .filter(product -> !dealsOnly
                                                || activeDealsByProductId
                                                                .containsKey(
                                                                                product.id()))
                                .toList();

                int safeOffset = Math.max(0, requestedOffset);

                int fromIndex = Math.min(
                                safeOffset,
                                eligibleProducts.size());

                int toIndex = Math.min(
                                fromIndex + PRODUCT_BATCH_SIZE,
                                eligibleProducts.size());

                List<ProductCardViewModel> productCards = eligibleProducts
                                .subList(fromIndex, toIndex)
                                .stream()
                                .map(product -> new ProductCardViewModel(
                                                product,
                                                activeDealsByProductId.get(
                                                                product.id())))
                                .toList();

                return new ProductCardBatch(
                                productCards,
                                toIndex,
                                toIndex < eligibleProducts.size());
        }

        private record ProductCardBatch(
                        List<ProductCardViewModel> productCards,
                        int nextOffset,
                        boolean hasMore) {
        }

        private boolean isAdmin(
                        Authentication authentication) {
                if (authentication == null
                                || !authentication.isAuthenticated()) {
                        return false;
                }

                return authentication
                                .getAuthorities()
                                .stream()
                                .anyMatch(authority -> "ROLE_ADMIN".equals(
                                                authority.getAuthority()));
        }

}