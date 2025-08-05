package com.edsom.vastralok.controller;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.AddPVariantDto;
import com.edsom.vastralok.dto.AddProductDto;
import com.edsom.vastralok.dto.BrandDTO;
import com.edsom.vastralok.enums.OrderStatus;
import com.edsom.vastralok.enums.ReturnStatus;
import com.edsom.vastralok.jwt.JwtUtils;
import com.edsom.vastralok.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/merchant")
public class MerchantCO {

    @Autowired
    ProductService productService;
    @Autowired
    BrandService brandService;
    @Autowired
    OrderService orderService;
    @Autowired
    ReturnService returnService;
    @Autowired
    AbstractOrderService abstractOrderService;
    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/product/add")
    public ApiResponse<?> addProduct(@RequestBody @Valid AddProductDto dto) {
        return productService.addProduct(dto);
    }

    @PostMapping("/product/addVariants")
    public ApiResponse<?> addProductVariants(@RequestBody @Valid AddPVariantDto dto) {
        return productService.addProductVariants(dto);
    }

    @PutMapping("/product/updateStock")
    public ApiResponse<?> updateStock(@RequestHeader("Authorization") String token, @RequestParam Long variantId, @RequestParam int stock) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return productService.updateStock(username, variantId, stock);
    }

    @PostMapping("/brand/create")
    ApiResponse<?> createBrand(@RequestHeader("Authorization") String token, @RequestBody @Valid BrandDTO dto) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return brandService.addBrand(username, dto);
    }

    @PostMapping("/{productId}/upload-images")
    public ApiResponse<?> uploadImages(@PathVariable Long productId, @RequestParam("images") List<MultipartFile> images) {
        return productService.saveImages(productId, images);
    }

    @GetMapping("/mybrands")
    public ApiResponse<?> getMyBrands(@RequestHeader("Authorization") String token) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return brandService.myBrands(username);
    }

    @GetMapping("/myOrders")
    ApiResponse<?> getMerchantOrders(@RequestHeader("Authorization") String token, @RequestParam(required = false) OrderStatus status, @RequestParam int page, @RequestParam int pageSize) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return orderService.merchantsOrders(username, page, pageSize, status);
    }

    //return reqs

    @GetMapping("/return/requests")
    public ApiResponse<?> returnListForMerchant(@RequestHeader("Authorization") String token,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int pageSize,
                                                @RequestParam(required = false) ReturnStatus status) {
        token = token.substring(7);
        String username = jwtUtils.extractUsername(token);
        return returnService.returnListForMerchant(username, page, pageSize, status);
    }

    @PutMapping("/returnStatus/update")
    public ApiResponse<?> updateReturnStatus(@RequestHeader("Authorization") String token,
                                             @RequestParam ReturnStatus status,
                                             @RequestParam Long id) {
        return returnService.updateReturnStatus(status, id);
    }

    @PutMapping("/orderStatus/update")
    public ApiResponse<?> updateOrderStatus(@RequestHeader("Authorization") String token,
                                            @RequestParam OrderStatus status,
                                            @RequestParam Long id) {
        return orderService.updateOrderStatus(status, id);
    }

    @GetMapping("/return/requests/id")
    public ApiResponse<?> getRequestById(@RequestHeader("Authorization") String token,
                                         @RequestParam Long id) {
        return returnService.getRequestById(id);
    }


}

