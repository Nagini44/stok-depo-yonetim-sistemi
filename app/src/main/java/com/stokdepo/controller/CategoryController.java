package com.stokdepo.controller;

import com.stokdepo.entity.Category;
import com.stokdepo.repository.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        var list = (keyword != null && !keyword.isBlank())
                ? categoryRepository.findByCategoryNameContainingIgnoreCase(keyword)
                : categoryRepository.findAll();
        model.addAttribute("categories", list);
        model.addAttribute("keyword", keyword);
        return "categories/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return categoryRepository.findById(id).map(cat -> {
            model.addAttribute("category", cat);
            return "categories/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Kategori bulunamadı.");
            return "redirect:/categories";
        });
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Category category, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "categories/form";
        }
        try {
            categoryRepository.save(category);
            ra.addFlashAttribute("success", "Kategori kaydedildi.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Bu kategori adı zaten mevcut.");
        }
        return "redirect:/categories";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            categoryRepository.deleteById(id);
            ra.addFlashAttribute("success", "Kategori silindi.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Bu kategoriye bağlı ürünler olduğu için silinemez.");
        }
        return "redirect:/categories";
    }
}
