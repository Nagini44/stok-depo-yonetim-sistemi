package com.stokdepo.controller;

import com.stokdepo.entity.User;
import com.stokdepo.repository.RoleRepository;
import com.stokdepo.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        var list = (keyword != null && !keyword.isBlank())
                ? userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        keyword, keyword, keyword)
                : userRepository.findAll();
        model.addAttribute("users", list);
        model.addAttribute("keyword", keyword);
        return "users/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("roles", roleRepository.findAll());
        return "users/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        return userRepository.findById(id).map(u -> {
            model.addAttribute("user", u);
            model.addAttribute("roles", roleRepository.findAll());
            return "users/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Kullanıcı bulunamadı.");
            return "redirect:/users";
        });
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute User user,
                       BindingResult result,
                       @RequestParam Integer roleId,
                       @RequestParam(required = false) String rawPassword,
                       Model model,
                       RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("roles", roleRepository.findAll());
            return "users/form";
        }

        user.setRole(roleRepository.findById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Geçersiz rol")));

        if (user.getUserId() != null) {
            User existing = userRepository.findById(user.getUserId()).orElseThrow();
            if (rawPassword != null && !rawPassword.isBlank()) {
                user.setPassword(passwordEncoder.encode(rawPassword));
            } else {
                user.setPassword(existing.getPassword());
            }
            user.setCreatedAt(existing.getCreatedAt());
        } else {
            if (rawPassword == null || rawPassword.isBlank()) {
                model.addAttribute("roles", roleRepository.findAll());
                model.addAttribute("passwordError", "Yeni kullanıcı için parola zorunludur.");
                return "users/form";
            }
            user.setPassword(passwordEncoder.encode(rawPassword));
        }

        try {
            userRepository.save(user);
            ra.addFlashAttribute("success", "Kullanıcı kaydedildi.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Bu e-posta adresi zaten kayıtlı.");
        }
        return "redirect:/users";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            userRepository.deleteById(id);
            ra.addFlashAttribute("success", "Kullanıcı silindi.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Bu kullanıcıya ait stok hareketi bulunduğu için silinemez.");
        }
        return "redirect:/users";
    }
}
