package com.edsom.vastralok.controller;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.AddCategoryDTO;
import com.edsom.vastralok.dto.SubCategoryDTO;
import com.edsom.vastralok.entity.Category;
import com.edsom.vastralok.entity.SubCategory;
import com.edsom.vastralok.service.CategoryService;
import com.edsom.vastralok.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminCO {

    @Autowired
    CategoryService categoryService;

    @Autowired
    UserService userService;

    @PostMapping("/addCategory")
    public ApiResponse<?> addCategory(@RequestBody AddCategoryDTO category) {
        System.out.println(category);
        return categoryService.addCategory(category);
    }

    @PostMapping("/addSubCategory")
    public ApiResponse<?> addSubCategory(@RequestBody SubCategoryDTO category) {
        System.out.println(category);
        return categoryService.addSubCategory(category);
    }

    @GetMapping("/waitingMerchants")
    public ApiResponse<?> getUnVerifiedMerchants(@RequestParam(value = "page") int page, @RequestParam(value = "pageSize") int pageSize) {
        return userService.getNotValidatedMerchants(page, pageSize);
    }

    @PutMapping("/changeMerchantStatus")
    public ApiResponse<?> changeStatus(@RequestParam Long id) {
        return userService.changeMerchantStatus(id);
    }
}
