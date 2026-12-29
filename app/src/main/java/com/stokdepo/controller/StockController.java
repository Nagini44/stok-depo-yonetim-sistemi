package com.stokdepo.controller;

import com.stokdepo.entity.User;
import com.stokdepo.repository.*;
import com.stokdepo.service.StockMovementService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Controller
public class StockController {

    private final StockRepository stockRepository;
    private final StockMovementRepository movementRepository;
    private final StockAlertRepository alertRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final SupplierRepository supplierRepository;
    private final UserRepository userRepository;
    private final StockMovementService movementService;

    public StockController(StockRepository stockRepository,
                           StockMovementRepository movementRepository,
                           StockAlertRepository alertRepository,
                           ProductRepository productRepository,
                           WarehouseRepository warehouseRepository,
                           SupplierRepository supplierRepository,
                           UserRepository userRepository,
                           StockMovementService movementService) {
        this.stockRepository = stockRepository;
        this.movementRepository = movementRepository;
        this.alertRepository = alertRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.supplierRepository = supplierRepository;
        this.userRepository = userRepository;
        this.movementService = movementService;
    }

    @GetMapping("/stocks")
    public String listStocks(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Integer warehouseId,
                             Model model) {
        model.addAttribute("stocks", stockRepository.searchStocks(keyword, warehouseId));
        model.addAttribute("warehouses", warehouseRepository.findAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedWarehouseId", warehouseId);
        return "stocks/list";
    }

    @PostMapping("/stocks/{id}/min-stock")
    public String updateMinStock(@PathVariable Integer id,
                                 @RequestParam Integer minimumStock,
                                 RedirectAttributes ra) {
        if (minimumStock == null || minimumStock < 0) {
            ra.addFlashAttribute("error", "Minimum stok 0'dan küçük olamaz.");
            return "redirect:/stocks";
        }
        try {
            var dbLogs = movementService.updateMinimumStock(id, minimumStock);
            ra.addFlashAttribute("success", "Minimum stok seviyesi güncellendi.");
            if (!dbLogs.isEmpty()) {
                ra.addFlashAttribute("dbLogs", dbLogs);
            }
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/stocks";
    }

    @GetMapping("/movements")
    public String listMovements(@RequestParam(required = false) String keyword,
                                @RequestParam(required = false) Integer warehouseId,
                                @RequestParam(required = false) String movementType,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                Model model) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : null;

        model.addAttribute("movements", movementRepository.searchMovements(keyword, warehouseId, movementType, start, end));
        model.addAttribute("warehouses", warehouseRepository.findAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedWarehouseId", warehouseId);
        model.addAttribute("selectedMovementType", movementType);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        return "movements/list";
    }

    @GetMapping("/movements/operation")
    public String operationForm(Model model) {
        model.addAttribute("products", productRepository.findAll());
        model.addAttribute("warehouses", warehouseRepository.findAll());
        model.addAttribute("suppliers", supplierRepository.findAll());
        return "movements/operation";
    }

    @PostMapping("/movements/entry")
    public String stockEntry(@RequestParam Integer productId,
                             @RequestParam Integer warehouseId,
                             @RequestParam(required = false) Integer supplierId,
                             @RequestParam Integer quantity,
                             @RequestParam(required = false) String note,
                             Authentication authentication,
                             RedirectAttributes ra) {
        try {
            User currentUser = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new IllegalStateException("Oturum kullanıcısı bulunamadı."));
            var dbLogs = movementService.recordStockEntry(productId, warehouseId, currentUser.getUserId(), supplierId, quantity, note);
            ra.addFlashAttribute("success", "Stok girişi başarıyla kaydedildi.");
            if (!dbLogs.isEmpty()) {
                ra.addFlashAttribute("dbLogs", dbLogs);
            }
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("dbLogs", java.util.List.of("[PROCEDURE] sp_stock_entry çalıştı -> İŞLEM ENGELLENDİ: " + ex.getMessage()));
        }
        return "redirect:/movements";
    }

    @PostMapping("/movements/exit")
    public String stockExit(@RequestParam Integer productId,
                            @RequestParam Integer warehouseId,
                            @RequestParam Integer quantity,
                            @RequestParam(required = false) String note,
                            Authentication authentication,
                            RedirectAttributes ra) {
        try {
            User currentUser = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new IllegalStateException("Oturum kullanıcısı bulunamadı."));
            var dbLogs = movementService.recordStockExit(productId, warehouseId, currentUser.getUserId(), quantity, note);
            ra.addFlashAttribute("success", "Stok çıkışı başarıyla kaydedildi.");
            if (!dbLogs.isEmpty()) {
                ra.addFlashAttribute("dbLogs", dbLogs);
            }
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("dbLogs", java.util.List.of("[PROCEDURE] sp_stock_exit çalıştı -> İŞLEM ENGELLENDİ: " + ex.getMessage()));
        }
        return "redirect:/movements";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("lowStocks", stockRepository.findLowStockItems());
        model.addAttribute("alerts", alertRepository.findAllByOrderByCreatedAtDesc());
        model.addAttribute("allStocks", stockRepository.searchStocks(null, null));
        return "reports/index";
    }
}
