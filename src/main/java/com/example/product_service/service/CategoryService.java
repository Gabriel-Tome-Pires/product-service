package com.example.product_service.service;

import com.example.product_service.exception.ObjectCannotBeDeleted;
import com.example.product_service.exception.ObjectNotFoundException;
import com.example.product_service.model.Category;
import com.example.product_service.repository.CategoryRepository;
import com.example.product_service.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.apache.kafka.common.errors.DuplicateResourceException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Category createCategory(Category category){
        String validatedCategory=normalizeCategoryName(category.getName());
        validateCategory(validatedCategory);
        category.setName(validatedCategory);

        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(Long id){
        Category category=getCategoryById(id);
        if(productRepository.existsByCategory(category)){
            throw new ObjectCannotBeDeleted
                    ("Product category with id %s and name %s is in use by at least one product and cannot be deleted".format(id.toString(),category.getName()));
        }

        categoryRepository.deleteById(id);
    }

    @Transactional
    public Category updateCategory(Category category, Long id){
        String validatedCategory=normalizeCategoryName(category.getName());
        validateCategory(validatedCategory);
        Category existingCategory = getCategoryById(id);

        existingCategory.setName(validatedCategory);

        return categoryRepository.save(existingCategory);
    }

    public List<Category> getAllCategories(){
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id){
        return categoryRepository.findById(id).orElseThrow(
                ()-> new ObjectNotFoundException("A category with this id was not found"));
    }

    private String normalizeCategoryName(String categoryName){
        if(categoryName==null || categoryName.isEmpty()){
            throw new IllegalArgumentException("Category name cannot be null or empty");
        }
        return categoryName.toLowerCase().trim();
    }
    private void validateCategory(String categoryName){
        List<Category> categories=getAllCategories();
        for(Category category:categories){
            if(category.getName().equals(categoryName)){
                throw new DuplicateResourceException("A category with the name %s already exists".format(categoryName));
            }
        }
    }
}
