package com.example.demo.controller;

import com.example.demo.dto.UserRequestDto;
import com.example.demo.dto.UserResponseDto;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new UserRequestDto());
        model.addAttribute("isEdit", false);
        return "form";
    }

    @PostMapping("/users")
    public String createUser(@Valid @ModelAttribute("user") UserRequestDto dto,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "form";
        }

        try {
            UserResponseDto created = userService.createUser(dto);
            redirectAttributes.addFlashAttribute("success",
                    "Пользователь \"" + created.getName() + "\" успешно создан!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/new";
        }

        return "redirect:/";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            UserResponseDto user = userService.getUserById(id);

            UserRequestDto dto = new UserRequestDto();
            dto.setName(user.getName());
            dto.setEmail(user.getEmail());
            dto.setAge(user.getAge());

            model.addAttribute("user", dto);
            model.addAttribute("userId", id);
            model.addAttribute("isEdit", true);
            return "form";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Пользователь не найден!");
            return "redirect:/";
        }
    }

    @PostMapping("/users/{id}")
    public String updateUser(@PathVariable Long id,
                             @Valid @ModelAttribute("user") UserRequestDto dto,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "form";
        }

        try {
            UserResponseDto updated = userService.updateUser(id, dto);
            redirectAttributes.addFlashAttribute("success",
                    "Пользователь \"" + updated.getName() + "\" успешно обновлён!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/" + id + "/edit";
        }

        return "redirect:/";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            UserResponseDto user = userService.getUserById(id);
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success",
                    "Пользователь \"" + user.getName() + "\" удалён!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Пользователь не найден!");
        }

        return "redirect:/";
    }
}