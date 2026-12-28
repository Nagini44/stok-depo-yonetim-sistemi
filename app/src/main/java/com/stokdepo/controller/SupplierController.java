package com.stokdepo.controller;

import com.stokdepo.entity.Supplier;
import com.stokdepo.repository.SupplierRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/suppliers")
public class SupplierController {

    private final SupplierRepository supplierRepository;

    public SupplierController(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        var list = (keyword != null && !keyword.isBlank())
                ? supplierRepository.findBySupplierNameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword, keyword)
                : supplierRepository.findAll();
        model.addAttribute("suppliers", list);
        model.addAttribute("keyword", keyword);
        return "suppliers/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("supplier", new Supplier());
        return "suppliers/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return supplierRepository.findById(id).map(s -> {
            model.addAttribute("supplier", s);
            return "suppliers/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Tedarikçi bulunamadı.");
            return "redirect:/suppliers";
        });
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Supplier supplier, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "suppliers/form";
        }
        try {
            supplierRepository.save(supplier);
            ra.addFlashAttribute("success", "Tedarikçi kaydedildi.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Bu tedarikçi adı zaten mevcut.");
        }
        return "redirect:/suppliers";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            supplierRepository.deleteById(id);
            ra.addFlashAttribute("success", "Tedarikçi silindi.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Bu tedarikçiye bağlı kayıtlar olduğu için silinemez.");
        }
        return "redirect:/suppliers";
    }
}
