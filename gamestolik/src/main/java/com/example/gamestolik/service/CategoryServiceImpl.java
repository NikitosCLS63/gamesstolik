package com.example.gamestolik.service;
import com.example.gamestolik.model.CategoryModel;
import com.example.gamestolik.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public CategoryModel addCategory(CategoryModel category) {
        return categoryRepository.save(category);
    }

    @Override
    public CategoryModel updateCategory(CategoryModel category) {
        CategoryModel existing = categoryRepository.findById(category.getId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        existing.setName(category.getName());

        existing.setCreatedBy(category.getCreatedBy());
        existing.setModerated(category.isModerated());
        return categoryRepository.save(existing);
    }

    @Override
    public List<CategoryModel> findAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public Optional<CategoryModel> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    @Override
    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }

    @Override
    public CategoryModel findCategoryById(Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    @Override
    public List<CategoryModel> findCategoriesByCreatedBy(String username) {
        return categoryRepository.findAll().stream()
                .filter(c -> username.equals(c.getCreatedBy()))
                .toList();
    }

    @Override
    public List<CategoryModel> findCategoriesByModerated(boolean moderated) {
        return categoryRepository.findAll().stream()
                .filter(c -> c.isModerated() == moderated)
                .toList();
    }
}
