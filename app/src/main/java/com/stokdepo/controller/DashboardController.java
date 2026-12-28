package com.stokdepo.controller;

import com.stokdepo.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final StockRepository stockRepository;
    private final StockAlertRepository stockAlertRepository;
    private final StockMovementRepository stockMovementRepository;

    public DashboardController(ProductRepository productRepository,
                               WarehouseRepository warehouseRepository,
                               StockRepository stockRepository,
                               StockAlertRepository stockAlertRepository,
                               StockMovementRepository stockMovementRepository) {
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.stockRepository = stockRepository;
        this.stockAlertRepository = stockAlertRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("totalWarehouses", warehouseRepository.count());
        model.addAttribute("lowStockCount", stockRepository.findLowStockItems().size());
        model.addAttribute("openAlerts", stockAlertRepository.findByIsResolvedFalseOrderByCreatedAtDesc());
        model.addAttribute("recentMovements", stockMovementRepository.searchMovements(null, null, null, null, null)
                .stream().limit(8).toList());
        return "dashboard";
    }
}
