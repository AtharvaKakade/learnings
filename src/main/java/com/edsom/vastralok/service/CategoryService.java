package com.edsom.vastralok.service;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.AddCategoryDTO;
import com.edsom.vastralok.dto.SubCategoryDTO;
import com.edsom.vastralok.entity.Category;
import com.edsom.vastralok.entity.SubCategory;
import com.edsom.vastralok.repository.CategoryRepository;
import com.edsom.vastralok.repository.SubCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SubCategoryRepository subCategoryRepository;

    public ApiResponse<?> addCategory(AddCategoryDTO category) {
        Category category1 = new Category();
        category1.setCategoryName(category.getCategoryName());
        category1.setCategoryDescription(category.getCategoryDescription());
        category1.setSection(category.getSection());
        categoryRepository.save(category1);
        return new ApiResponse<>(true, "Category Added successfully", category1);
    }

    public ApiResponse<?> addSubCategory(SubCategoryDTO subCategory) {
//
        Category category = categoryRepository.findById(subCategory.getCategoryId()).orElseThrow(null);

        if (category == null) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("error", "Category not found");
            return new ApiResponse<>(false, "Sub category registration failed!", resp);
        }

        SubCategory subCategory1 = new SubCategory();
        subCategory1.setSubCategoryName(subCategory.getSubCategoryName());
        subCategory1.setCategory(category);
        subCategoryRepository.save(subCategory1);
        return new ApiResponse<>(true, "Category Added successfully", subCategory);
    }

    public ApiResponse<?> getCategories(Integer pageSize, Integer pageNumber){
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<Category> categoryPage = categoryRepository.findAll(pageable);
        Map<String, Object>  response = new HashMap<>();
        response.put("data",categoryPage.getContent());
        response.put("totalElements", categoryPage.getTotalElements());
        response.put("hasNext", categoryPage.hasNext());
        return new ApiResponse<>(true, "Categories:", response);
    }

    public ApiResponse<?> updateCategory(Long id, Category category){
        if(!categoryRepository.existsById(id)) return new ApiResponse<>(false,"No category found:",null);
        Category category1 = categoryRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("No category found:"));
        category1.setCategoryName(category.getCategoryName());
        category1.setCategoryDescription(category.getCategoryDescription());
        category1.setSection(category.getSection());
        categoryRepository.save(category1);
        return new ApiResponse<>(true, "Category updated Successfully", category1);
    }

    public ApiResponse<?> deleteCategory(Long id){
        if(!categoryRepository.existsById(id)) return new ApiResponse<>(false,"No category found:",null);
        categoryRepository.deleteById(id);
        return new ApiResponse<>(true, "Category deleted successfully!", null);
    }
}
