package com.stokdepo.controller;

import com.stokdepo.entity.Product;
import com.stokdepo.repository.CategoryRepository;
import com.stokdepo.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductController(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer categoryId,
                       Model model) {
        model.addAttribute("products", productRepository.searchProducts(keyword, categoryId));
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategoryId", categoryId);
        return "products/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryRepository.findAll());
        return "products/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return productRepository.findById(id).map(product -> {
            model.addAttribute("product", product);
            model.addAttribute("categories", categoryRepository.findAll());
            return "products/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Ürün bulunamadı.");
            return "redirect:/products";
        });
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Product product,
                       BindingResult result,
                       @RequestParam Integer categoryId,
                       Model model,
                       RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryRepository.findAll());
            return "products/form";
        }
        product.setCategory(categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Geçersiz kategori")));
        try {
            productRepository.save(product);
            ra.addFlashAttribute("success", "Ürün başarıyla kaydedildi.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Bu barkod başka bir üründe zaten kayıtlı.");
        }
        return "redirect:/products";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            productRepository.deleteById(id);
            ra.addFlashAttribute("success", "Ürün silindi.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Bu ürüne ait stok hareketi bulunduğu için silinemez.");
        }
        return "redirect:/products";
    }
}
