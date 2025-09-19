package com.example.gamestolik.service;
import com.example.gamestolik.model.CategoryModel;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    CategoryModel addCategory(CategoryModel category);
    CategoryModel updateCategory(CategoryModel category);
    List<CategoryModel> findAllCategories();
    Optional<CategoryModel> getCategoryById(Long id);
    void deleteCategory(Long id);
    

    CategoryModel findCategoryById(Long id);
    List<CategoryModel> findCategoriesByCreatedBy(String username);
    List<CategoryModel> findCategoriesByModerated(boolean moderated);
}
