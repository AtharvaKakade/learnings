package com.edsom.vastralok.service;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.BrandDTO;
import com.edsom.vastralok.entity.Brand;
import com.edsom.vastralok.entity.User;
import com.edsom.vastralok.exception.ResourceNotFoundException;
import com.edsom.vastralok.repository.BrandIdNameProjection;
import com.edsom.vastralok.repository.BrandRepository;
import com.edsom.vastralok.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BrandService {

    @Autowired
    public BrandRepository brandRepository;

    @Autowired
    public UserRepository userRepository;

    public ApiResponse<?> addBrand(String email, BrandDTO brand) {

        User user = userRepository.findByEmail(email).orElseThrow(null);
        if (user == null) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("error", "User not found");
            return new ApiResponse<>(false, "Brand registration failed!", resp);
        }
        Brand brand1 = new Brand();
        brand1.setBrandName(brand.getBrandName());
        brand1.setDescription(brand.getDescription());
        brand1.setUser(user);
        brandRepository.save(brand1);

        return new ApiResponse<>(true, "Brand added successfully", brand1);
    }


    public ApiResponse<?> getBrands(Integer pageSize, Integer pageNumber) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<Brand> brandsPage = brandRepository.findAll(pageable);
        Map<String, Object> response = new HashMap<>();
        response.put("data", brandsPage.getContent());
        response.put("totalElements", brandsPage.getTotalElements());
        response.put("hasNext", brandsPage.hasNext());
        return new ApiResponse<>(true, "Brands:", response);
    }

    public ApiResponse<Brand> updateBrand(Long id, BrandDTO brand) {
        if (!brandRepository.existsById(id)) return new ApiResponse<>(false, "No brand found with this id", null);
        Brand brand1 = brandRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No resource exists with id " + id));

        brand1.setBrandName(brand.getBrandName());
        brand1.setDescription(brand.getDescription());
        Brand brand2 = brandRepository.save(brand1);
        return new ApiResponse<>(true, "Brand updated successfully", brand2);
    }

    public ApiResponse<?> deleteBrand(Long id) {

        if (!brandRepository.existsById(id)) return new ApiResponse<>(false, "No brand exists with this Id", null);
        Brand brand1 = brandRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No resource exists with id " + id));
        brandRepository.deleteById(id);
        return new ApiResponse<>(true, "Brand Deleted successfully", null);
    }

    public ApiResponse<?> brandList() {
        List<BrandIdNameProjection> barndList = brandRepository.findAllByIsActiveTrue();
        return new ApiResponse<>(true, "Data Fetched", Map.of("list", barndList));
    }

    public ApiResponse<?> myBrands(String email) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            List<Brand> list = brandRepository.findByUser(user);
            return new ApiResponse<>(true, "Data fetched", list);
        }
        return new ApiResponse<>(false, "User not found", null);
    }


}
