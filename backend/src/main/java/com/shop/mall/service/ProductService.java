package com.shop.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.mall.dto.ProductDTO;
import com.shop.mall.entity.Brand;
import com.shop.mall.entity.Category;
import com.shop.mall.entity.Product;
import com.shop.mall.entity.ProductSku;

import java.util.List;

public interface ProductService {
    Product getProductById(Long id);
    Product getProductBySlug(String slug);
    Page<Product> getProductPage(int page, int size, Long categoryId, Long brandId, String keyword, 
                                  String sortField, String sortOrder, Integer status);
    Page<Product> searchProducts(String keyword, int page, int size);
    Product createProduct(ProductDTO productDTO);
    Product updateProduct(Long id, ProductDTO productDTO);
    void deleteProduct(Long id);
    void updateStatus(Long id, Integer status);
    void updateStock(Long id, Integer stock);
    List<Product> getHotProducts(int limit);
    List<Product> getNewProducts(int limit);
    List<Product> getRecommendProducts(int limit);
    
    List<ProductSku> getProductSkus(Long productId);
    ProductSku getSkuById(Long id);
    ProductSku createSku(ProductSku sku);
    ProductSku updateSku(ProductSku sku);
    void deleteSku(Long id);
    
    Category getCategoryById(Long id);
    Category getCategoryBySlug(String slug);
    List<Category> getCategoryTree();
    List<Category> getRootCategories();
    List<Category> getChildCategories(Long parentId);
    Category createCategory(Category category);
    Category updateCategory(Category category);
    void deleteCategory(Long id);
    
    Brand getBrandById(Long id);
    Brand getBrandBySlug(String slug);
    List<Brand> getAllBrands();
    Page<Brand> getBrandPage(int page, int size, String keyword);
    Brand createBrand(Brand brand);
    Brand updateBrand(Brand brand);
    void deleteBrand(Long id);
}
