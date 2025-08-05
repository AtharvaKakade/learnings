package com.edsom.vastralok.controller;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.AddProductDto;
import com.edsom.vastralok.dto.ProductFilterRequest;
import com.edsom.vastralok.enums.Section;
import com.edsom.vastralok.jwt.JwtUtils;
import com.edsom.vastralok.service.BrandService;
import com.edsom.vastralok.service.ProductService;
import com.edsom.vastralok.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductCO {

    @Autowired
    ProductService productService;

    @Autowired
    BrandService brandService;

    @Autowired
    ReviewService reviewService;

    @Autowired
    JwtUtils jwtUtils;

//    @PostMapping("/add")
//    public ApiResponse<?> addProduct(@RequestBody AddProductDto dto) {
//        return productService.addProduct(dto);
//    }

    @GetMapping("/sections")
    public ApiResponse<?> getSections() {
        return productService.getSections();
    }

    @GetMapping("/categoriesBySections")
    public ApiResponse<?> getCategoriesBySections(@RequestParam Section section) {
        return productService.getCategories(section);
    }

    @PostMapping("/getAllProducts")
    public ApiResponse<?> getAllProducts(@Valid @RequestBody ProductFilterRequest filterRequest, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int pageSize) {
        return productService.getProducts(filterRequest, page, pageSize);
    }

    @GetMapping("/brands/allbrand")
    ApiResponse<?> getAllBrands() {
        return brandService.brandList();
    }

    //    Review

    @GetMapping("/review/get")
    public ApiResponse<?> getReviewsByProduct(@RequestParam(defaultValue = "0") Integer pageno,
                                              @RequestParam(defaultValue = "10") Integer pagesize,
                                              @RequestParam Long productId) {
        return reviewService.getReviewsByProduct(pagesize, pageno, productId);
    }

    @GetMapping("/byId")
    public ApiResponse<?> getProductByID(@RequestParam Long productID){
        return productService.getProductById(productID);
    }

}
