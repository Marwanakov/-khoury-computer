package com.khourycomputer.web.controller;

import com.khourycomputer.application.dto.deal.ProductDealResponse;
import com.khourycomputer.application.service.ProductDealApplicationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.khourycomputer.application.dto.product.ProductResponse;
import com.khourycomputer.application.service.ProductApplicationService;

import java.util.Set;
import java.util.stream.Collectors;

import java.util.List;

@Controller
public class DealController {

        private final ProductDealApplicationService productDealApplicationService;
        private final ProductApplicationService productApplicationService;

        public DealController(
                        ProductDealApplicationService productDealApplicationService,
                        ProductApplicationService productApplicationService) {
                this.productDealApplicationService = productDealApplicationService;

                this.productApplicationService = productApplicationService;
        }

        @GetMapping("/deals")
        public String showDealsPage(Model model) {
                Set<Long> visibleProductIds = productApplicationService
                                .listVisibleProducts()
                                .stream()
                                .map(ProductResponse::id)
                                .collect(Collectors.toSet());

                List<ProductDealResponse> deals = productDealApplicationService
                                .listActiveDeals()
                                .stream()
                                .filter(deal -> visibleProductIds.contains(
                                                deal.productId()))
                                .toList();

                model.addAttribute(
                                "deals",
                                deals);

                return "public/deals";
        }
}