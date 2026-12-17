package com.shop.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.mall.common.PageResult;
import com.shop.mall.common.Result;
import com.shop.mall.dto.ProductDTO;
import com.shop.mall.entity.Brand;
import com.shop.mall.entity.Category;
import com.shop.mall.entity.Product;
import com.shop.mall.entity.ProductSku;
import com.shop.mall.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Product", description = "Product APIs")
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "Get product list")
    @GetMapping
    public Result<PageResult<Product>> getProductPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortOrder) {
        Page<Product> productPage = productService.getProductPage(page, size, categoryId, brandId, keyword, sortField, sortOrder, 1);
        PageResult<Product> result = PageResult.of(
            productPage.getRecords(), productPage.getTotal(), productPage.getSize(), productPage.getCurrent()
        );
        return Result.success(result);
    }

    @Operation(summary = "Search products")
    @GetMapping("/search")
    public Result<PageResult<Product>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        Page<Product> productPage = productService.searchProducts(keyword, page, size);
        PageResult<Product> result = PageResult.of(
            productPage.getRecords(), productPage.getTotal(), productPage.getSize(), productPage.getCurrent()
        );
        return Result.success(result);
    }

    @Operation(summary = "Get product by ID")
    @GetMapping("/{id}")
    public Result<Product> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        product.setSkuList(productService.getProductSkus(id));
        return Result.success(product);
    }

    @Operation(summary = "Get product by slug")
    @GetMapping("/slug/{slug}")
    public Result<Product> getProductBySlug(@PathVariable String slug) {
        Product product = productService.getProductBySlug(slug);
        product.setSkuList(productService.getProductSkus(product.getId()));
        return Result.success(product);
    }

    @Operation(summary = "Get hot products")
    @GetMapping("/hot")
    public Result<List<Product>> getHotProducts(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(productService.getHotProducts(limit));
    }

    @Operation(summary = "Get new products")
    @GetMapping("/new")
    public Result<List<Product>> getNewProducts(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(productService.getNewProducts(limit));
    }

    @Operation(summary = "Get recommend products")
    @GetMapping("/recommend")
    public Result<List<Product>> getRecommendProducts(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(productService.getRecommendProducts(limit));
    }

    @Operation(summary = "Get product SKUs")
    @GetMapping("/{id}/skus")
    public Result<List<ProductSku>> getProductSkus(@PathVariable Long id) {
        return Result.success(productService.getProductSkus(id));
    }
}

@Tag(name = "Category", description = "Category APIs")
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
class CategoryController {

    private final ProductService productService;

    @Operation(summary = "Get category tree")
    @GetMapping
    public Result<List<Category>> getCategoryTree() {
        return Result.success(productService.getCategoryTree());
    }

    @Operation(summary = "Get root categories")
    @GetMapping("/roots")
    public Result<List<Category>> getRootCategories() {
        return Result.success(productService.getRootCategories());
    }

    @Operation(summary = "Get child categories")
    @GetMapping("/{parentId}/children")
    public Result<List<Category>> getChildCategories(@PathVariable Long parentId) {
        return Result.success(productService.getChildCategories(parentId));
    }

    @Operation(summary = "Get category by ID")
    @GetMapping("/{id}")
    public Result<Category> getCategoryById(@PathVariable Long id) {
        return Result.success(productService.getCategoryById(id));
    }

    @Operation(summary = "Get category by slug")
    @GetMapping("/slug/{slug}")
    public Result<Category> getCategoryBySlug(@PathVariable String slug) {
        return Result.success(productService.getCategoryBySlug(slug));
    }
}

@Tag(name = "Brand", description = "Brand APIs")
@RestController
@RequestMapping("/brands")
@RequiredArgsConstructor
class BrandController {

    private final ProductService productService;

    @Operation(summary = "Get all brands")
    @GetMapping
    public Result<List<Brand>> getAllBrands() {
        return Result.success(productService.getAllBrands());
    }

    @Operation(summary = "Get brand by ID")
    @GetMapping("/{id}")
    public Result<Brand> getBrandById(@PathVariable Long id) {
        return Result.success(productService.getBrandById(id));
    }

    @Operation(summary = "Get brand by slug")
    @GetMapping("/slug/{slug}")
    public Result<Brand> getBrandBySlug(@PathVariable String slug) {
        return Result.success(productService.getBrandBySlug(slug));
    }
}

@Tag(name = "Admin - Product", description = "Admin Product Management APIs")
@RestController
@RequestMapping("/admin/products")
@RequiredArgsConstructor
class AdminProductController {

    private final ProductService productService;

    @Operation(summary = "Get product list (admin)")
    @GetMapping
    public Result<Page<Product>> getProductPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(productService.getProductPage(page, size, categoryId, brandId, keyword, null, null, status));
    }

    @Operation(summary = "Create product")
    @PostMapping
    public Result<Product> createProduct(@RequestBody ProductDTO productDTO) {
        return Result.success(productService.createProduct(productDTO));
    }

    @Operation(summary = "Update product")
    @PutMapping("/{id}")
    public Result<Product> updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        return Result.success(productService.updateProduct(id, productDTO));
    }

    @Operation(summary = "Delete product")
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return Result.success();
    }

    @Operation(summary = "Update product status")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        productService.updateStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "Create SKU")
    @PostMapping("/{productId}/skus")
    public Result<ProductSku> createSku(@PathVariable Long productId, @RequestBody ProductSku sku) {
        sku.setProductId(productId);
        return Result.success(productService.createSku(sku));
    }

    @Operation(summary = "Update SKU")
    @PutMapping("/skus/{id}")
    public Result<ProductSku> updateSku(@PathVariable Long id, @RequestBody ProductSku sku) {
        sku.setId(id);
        return Result.success(productService.updateSku(sku));
    }

    @Operation(summary = "Delete SKU")
    @DeleteMapping("/skus/{id}")
    public Result<Void> deleteSku(@PathVariable Long id) {
        productService.deleteSku(id);
        return Result.success();
    }
}

@Tag(name = "Admin - Category", description = "Admin Category Management APIs")
@RestController
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
class AdminCategoryController {

    private final ProductService productService;

    @Operation(summary = "Create category")
    @PostMapping
    public Result<Category> createCategory(@RequestBody Category category) {
        return Result.success(productService.createCategory(category));
    }

    @Operation(summary = "Update category")
    @PutMapping("/{id}")
    public Result<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        return Result.success(productService.updateCategory(category));
    }

    @Operation(summary = "Delete category")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        productService.deleteCategory(id);
        return Result.success();
    }
}

@Tag(name = "Admin - Brand", description = "Admin Brand Management APIs")
@RestController
@RequestMapping("/admin/brands")
@RequiredArgsConstructor
class AdminBrandController {

    private final ProductService productService;

    @Operation(summary = "Get brand list (admin)")
    @GetMapping
    public Result<Page<Brand>> getBrandPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(productService.getBrandPage(page, size, keyword));
    }

    @Operation(summary = "Create brand")
    @PostMapping
    public Result<Brand> createBrand(@RequestBody Brand brand) {
        return Result.success(productService.createBrand(brand));
    }

    @Operation(summary = "Update brand")
    @PutMapping("/{id}")
    public Result<Brand> updateBrand(@PathVariable Long id, @RequestBody Brand brand) {
        brand.setId(id);
        return Result.success(productService.updateBrand(brand));
    }

    @Operation(summary = "Delete brand")
    @DeleteMapping("/{id}")
    public Result<Void> deleteBrand(@PathVariable Long id) {
        productService.deleteBrand(id);
        return Result.success();
    }
}
