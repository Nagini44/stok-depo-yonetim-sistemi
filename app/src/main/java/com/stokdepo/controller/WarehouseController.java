package com.stokdepo.controller;

import com.stokdepo.entity.Warehouse;
import com.stokdepo.repository.WarehouseRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/warehouses")
public class WarehouseController {

    private final WarehouseRepository warehouseRepository;

    public WarehouseController(WarehouseRepository warehouseRepository) {
        this.warehouseRepository = warehouseRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        var list = (keyword != null && !keyword.isBlank())
                ? warehouseRepository.findByWarehouseNameContainingIgnoreCaseOrAddressContainingIgnoreCase(keyword, keyword)
                : warehouseRepository.findAll();
        model.addAttribute("warehouses", list);
        model.addAttribute("keyword", keyword);
        return "warehouses/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("warehouse", new Warehouse());
        return "warehouses/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return warehouseRepository.findById(id).map(w -> {
            model.addAttribute("warehouse", w);
            return "warehouses/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Depo bulunamadı.");
            return "redirect:/warehouses";
        });
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Warehouse warehouse, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "warehouses/form";
        }
        try {
            warehouseRepository.save(warehouse);
            ra.addFlashAttribute("success", "Depo kaydedildi.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Bu depo adı zaten mevcut.");
        }
        return "redirect:/warehouses";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            warehouseRepository.deleteById(id);
            ra.addFlashAttribute("success", "Depo silindi.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Bu depoda kayıtlı stok hareketleri olduğu için silinemez.");
        }
        return "redirect:/warehouses";
    }
}
