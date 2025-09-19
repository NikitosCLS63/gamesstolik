package com.example.gamestolik.controller;

import com.example.gamestolik.model.CategoryModel;
import com.example.gamestolik.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/seller/categories")
public class SellerCategoryController {

    private final CategoryService categoryService;

    @Autowired
    public SellerCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String getSellerCategories(Model model, Authentication authentication) {
        String username = authentication.getName();
        List<CategoryModel> categories = categoryService.findCategoriesByCreatedBy(username);
        model.addAttribute("categories", categories);
        return "seller-categories";
    }

    @GetMapping("/add")
    public String showAddCategoryForm(Model model) {
        model.addAttribute("category", new CategoryModel());
        return "seller-add-category";
    }

    @PostMapping("/add")
    public String addCategory(@ModelAttribute CategoryModel category, 
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            category.setCreatedBy(authentication.getName());
            category.setModerated(false); // Новые категории требуют модерации
            categoryService.addCategory(category);
            redirectAttributes.addFlashAttribute("success", "Категория добавлена и ожидает модерации");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при добавлении категории");
        }
        return "redirect:/seller/categories";
    }

    @GetMapping("/edit/{id}")
    public String showEditCategoryForm(@PathVariable Long id, Model model, Authentication authentication, RedirectAttributes redirectAttributes) {
        CategoryModel category = categoryService.findCategoryById(id);
        
        // Проверяем, что категория принадлежит текущему продавцу
        if (category == null || !category.getCreatedBy().equals(authentication.getName())) {
            redirectAttributes.addFlashAttribute("error", "Категория не найдена или у вас нет прав на её редактирование");
            return "redirect:/seller/categories";
        }
        
        model.addAttribute("category", category);
        return "seller-edit-category";
    }

    @PostMapping("/update/{id}")
    public String updateCategory(@PathVariable Long id, 
                               @ModelAttribute CategoryModel category,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            // Проверяем, что категория принадлежит текущему продавцу
            CategoryModel existingCategory = categoryService.findCategoryById(id);
            if (existingCategory == null || !existingCategory.getCreatedBy().equals(authentication.getName())) {
                redirectAttributes.addFlashAttribute("error", "У вас нет прав на редактирование этой категории");
                return "redirect:/seller/categories";
            }
            
            category.setId(id);
            category.setCreatedBy(authentication.getName());
            category.setModerated(false); // Обновлённые категории требуют повторной модерации
            categoryService.updateCategory(category);
            redirectAttributes.addFlashAttribute("success", "Категория обновлена и ожидает модерации");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении категории");
        }
        return "redirect:/seller/categories";
    }

    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            // Проверяем, что категория принадлежит текущему продавцу
            CategoryModel category = categoryService.findCategoryById(id);
            if (category == null || !category.getCreatedBy().equals(authentication.getName())) {
                redirectAttributes.addFlashAttribute("error", "У вас нет прав на удаление этой категории");
                return "redirect:/seller/categories";
            }
            
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("success", "Категория успешно удалена");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении категории");
        }
        return "redirect:/seller/categories";
    }
}