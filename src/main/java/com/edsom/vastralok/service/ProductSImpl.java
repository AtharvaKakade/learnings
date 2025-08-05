package com.edsom.vastralok.service;

import com.edsom.vastralok.GlobalResponse.ApiResponse;
import com.edsom.vastralok.dto.AddPVariantDto;
import com.edsom.vastralok.dto.AddProductDto;
import com.edsom.vastralok.dto.ProductFilterRequest;
import com.edsom.vastralok.entity.*;
import com.edsom.vastralok.enums.Section;
import com.edsom.vastralok.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

@Service
public class ProductSImpl implements ProductService {

    private final Path rootLocation = Paths.get("uploads/products/images");
    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    SubCatRepo subCatRepo;
    @Autowired
    BrandRepository brandRepository;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    ProductVariantRepository variantRepository;

    @Override
    public ApiResponse<?> addProduct(AddProductDto dto) {
        Optional<Category> findCategory = categoryRepository.findById(dto.getCategoryId());
        if (findCategory.isEmpty()) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("error", "Category not found");
            return new ApiResponse<>(false, "Product Registration Failed..", resp);
        }
        Category category = findCategory.get();

        Optional<SubCategory> findSubCategory = subCatRepo.findById(dto.getSubCategoryId());
        if (findSubCategory.isEmpty()) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("error", "Category not found");
            return new ApiResponse<>(false, "Product Registration Failed..", resp);
        }
        SubCategory subCategory = findSubCategory.get();

        Optional<Brand> findbrand = brandRepository.findById(dto.getBrandId());
        if (findbrand.isEmpty()) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("error", "Category not found");
            return new ApiResponse<>(false, "Product Registration Failed..", resp);
        }
        Brand brand = findbrand.get();

        Product newProduct = new Product();
        newProduct.setProductName(dto.getProductName());
        newProduct.setProductDescription(dto.getProductDescription());
        newProduct.setProductPrice(dto.getProductPrice());
        newProduct.setActive(true);
        newProduct.setCategory(category);
        newProduct.setSubCategoryd(subCategory);
        newProduct.setBrand(brand);
        try {
            productRepository.save(newProduct);
            return new ApiResponse<>(true, "Product added..", Map.of("product", newProduct));
        } catch (Exception e) {
            return new ApiResponse<>(false, "Request failed", Map.of("error", e.getLocalizedMessage()));
        }
    }

    @Override
    public ApiResponse<?> addProductVariants(AddPVariantDto dto) {
        Optional<Product> findProduct = productRepository.findById(dto.getProductId());
        if (findProduct.isEmpty()) {
            return new ApiResponse<>(false, "Request failed..", Map.of("error", "Product is not Registered yet.."));
        }
        Product product = findProduct.get();
        ProductVariant productVariant = new ProductVariant();
        productVariant.setSize(dto.getSize());
        productVariant.setSection(dto.getSection());
        productVariant.setStock(dto.getStock());
        productVariant.setProduct(product);
        variantRepository.save(productVariant);
        return new ApiResponse<>(true, "Stock added for " + product.getProductName(), null);
    }

    @Override
    public ApiResponse<?> getSections() {
        List<Section> list = Arrays.asList(Section.values());
        return new ApiResponse<>(true, "Sections", Map.of("sections", list));
    }


    @Override
    public ApiResponse<?> getCategories(Section section) {
        List<Category> list = categoryRepository.findBySection(section);
        return new ApiResponse<>(true, "Categories", Map.of("Categories", list));
    }

    @Override
    public ApiResponse<?> getProducts(ProductFilterRequest productFilterRequest, int page, int pageSize) {
        System.out.println(productFilterRequest);
        Specification<Product> allProducts = ProductSpecification.getProducts(productFilterRequest);
        PageRequest pageRequest = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Product> productsList = productRepository.findAll(allProducts, pageRequest);
        Map<String, Object> resp = new HashMap<>();
        resp.put("list", productsList.getContent());
        resp.put("totalElements", productsList.getTotalElements());
        resp.put("hasNext", productsList.hasNext());
        return new ApiResponse<>(true, "Data Fetched", resp);
    }

    @Override
    public ApiResponse<?> saveImages(Long productId, List<MultipartFile> images) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) {
            return new ApiResponse<>(false, "Something went wrong", Map.of("error", "product not available"));
        }
        try {
            List<String> imagePaths = new ArrayList<>();
            Path productFolder = rootLocation.resolve(productId.toString());
            Files.createDirectories(productFolder);
            for (MultipartFile file : images) {
                String filename = "image" + "_" + file.getOriginalFilename();
                Path destinationFile = productFolder.resolve(filename);

                Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
                String dbPath = "/uploads/products/images/" + productId + "/" + filename;
                imagePaths.add(dbPath);
            }
            product.getImageUrl().addAll(imagePaths);
            productRepository.save(product);
            return new ApiResponse<>(true, "Images uploaded successfully", null);

        } catch (Exception e) {
            return new ApiResponse<>(false, "Images uploaded failed", Map.of("error", e.getLocalizedMessage()));
        }
    }

    @Override
    public ApiResponse<?> getProductById(Long productId) {
        Product product =  productRepository.findById(productId)
                .orElse(null);

        if(product == null){
            return new ApiResponse<>(false, "No product found by this Id", null);
        }

        return new ApiResponse<>(true, "Product:", product);
    }

    @Override
    public ApiResponse<?> updateStock(String email, Long variant, int stock) {
        ProductVariant findVariant = variantRepository.findByVariantIdAndProduct_Brand_User_Email(variant,email);
        if (findVariant==null){
            return new ApiResponse<>(false,"Variants for this product is not availble for update",null);
        }
        findVariant.setStock(stock);
        variantRepository.save(findVariant);
        return new ApiResponse<>(true,"Success", findVariant);
    }
}
