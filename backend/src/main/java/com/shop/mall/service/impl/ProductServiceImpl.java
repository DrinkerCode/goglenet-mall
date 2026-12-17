package com.shop.mall.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.mall.common.ResultCode;
import com.shop.mall.dto.ProductDTO;
import com.shop.mall.entity.Brand;
import com.shop.mall.entity.Category;
import com.shop.mall.entity.Product;
import com.shop.mall.entity.ProductSku;
import com.shop.mall.exception.BusinessException;
import com.shop.mall.mapper.BrandMapper;
import com.shop.mall.mapper.CategoryMapper;
import com.shop.mall.mapper.ProductMapper;
import com.shop.mall.mapper.ProductSkuMapper;
import com.shop.mall.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;

    @Override
    public Product getProductById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        return product;
    }

    @Override
    public Product getProductBySlug(String slug) {
        Product product = productMapper.selectOne(
            new LambdaQueryWrapper<Product>().eq(Product::getSlug, slug)
        );
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        return product;
    }

    @Override
    public Page<Product> getProductPage(int page, int size, Long categoryId, Long brandId, String keyword,
                                        String sortField, String sortOrder, Integer status) {
        Page<Product> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(categoryId != null, Product::getCategoryId, categoryId)
               .eq(brandId != null, Product::getBrandId, brandId)
               .eq(status != null, Product::getStatus, status);
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Product::getName, keyword)
                .or().like(Product::getDescription, keyword));
        }
        
        if (StringUtils.hasText(sortField)) {
            boolean isAsc = "asc".equalsIgnoreCase(sortOrder);
            switch (sortField) {
                case "price":
                    wrapper.orderBy(true, isAsc, Product::getPrice);
                    break;
                case "sales":
                    wrapper.orderBy(true, isAsc, Product::getSales);
                    break;
                case "createTime":
                    wrapper.orderBy(true, isAsc, Product::getCreateTime);
                    break;
                default:
                    wrapper.orderByDesc(Product::getSort, Product::getCreateTime);
            }
        } else {
            wrapper.orderByDesc(Product::getSort, Product::getCreateTime);
        }
        
        return productMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public Page<Product> searchProducts(String keyword, int page, int size) {
        Page<Product> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Product::getName, keyword)
                .or().like(Product::getDescription, keyword)
                .or().like(Product::getSeoKeywords, keyword);
        }
        
        wrapper.eq(Product::getStatus, 1).orderByDesc(Product::getSales, Product::getCreateTime);
        return productMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Transactional
    public Product createProduct(ProductDTO productDTO) {
        Product product = new Product();
        copyDtoToEntity(productDTO, product);
        
        if (productDTO.getImages() != null) {
            product.setImages(JSON.toJSONString(productDTO.getImages()));
        }
        
        product.setSales(0);
        productMapper.insert(product);
        
        if (productDTO.getSkuList() != null && !productDTO.getSkuList().isEmpty()) {
            for (var skuDTO : productDTO.getSkuList()) {
                ProductSku sku = new ProductSku();
                sku.setProductId(product.getId());
                sku.setSkuCode(skuDTO.getSkuCode());
                sku.setName(skuDTO.getName());
                sku.setSpecs(skuDTO.getSpecs());
                sku.setPrice(skuDTO.getPrice());
                sku.setOriginalPrice(skuDTO.getOriginalPrice());
                sku.setStock(skuDTO.getStock());
                sku.setImage(skuDTO.getImage());
                sku.setWeight(skuDTO.getWeight());
                sku.setStatus(1);
                productSkuMapper.insert(sku);
            }
        }
        
        return product;
    }

    @Override
    @Transactional
    public Product updateProduct(Long id, ProductDTO productDTO) {
        Product product = getProductById(id);
        copyDtoToEntity(productDTO, product);
        
        if (productDTO.getImages() != null) {
            product.setImages(JSON.toJSONString(productDTO.getImages()));
        }
        
        productMapper.updateById(product);
        return product;
    }

    @Override
    public void deleteProduct(Long id) {
        productMapper.deleteById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Product product = getProductById(id);
        product.setStatus(status);
        productMapper.updateById(product);
    }

    @Override
    public void updateStock(Long id, Integer stock) {
        Product product = getProductById(id);
        product.setStock(stock);
        productMapper.updateById(product);
    }

    @Override
    public List<Product> getHotProducts(int limit) {
        return productMapper.selectList(
            new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .eq(Product::getIsHot, 1)
                .orderByDesc(Product::getSales)
                .last("LIMIT " + limit)
        );
    }

    @Override
    public List<Product> getNewProducts(int limit) {
        return productMapper.selectList(
            new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .eq(Product::getIsNew, 1)
                .orderByDesc(Product::getCreateTime)
                .last("LIMIT " + limit)
        );
    }

    @Override
    public List<Product> getRecommendProducts(int limit) {
        return productMapper.selectList(
            new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .eq(Product::getIsRecommend, 1)
                .orderByDesc(Product::getSales)
                .last("LIMIT " + limit)
        );
    }

    @Override
    public List<ProductSku> getProductSkus(Long productId) {
        return productSkuMapper.selectList(
            new LambdaQueryWrapper<ProductSku>()
                .eq(ProductSku::getProductId, productId)
                .eq(ProductSku::getStatus, 1)
        );
    }

    @Override
    public ProductSku getSkuById(Long id) {
        ProductSku sku = productSkuMapper.selectById(id);
        if (sku == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return sku;
    }

    @Override
    public ProductSku createSku(ProductSku sku) {
        sku.setStatus(1);
        productSkuMapper.insert(sku);
        return sku;
    }

    @Override
    public ProductSku updateSku(ProductSku sku) {
        productSkuMapper.updateById(sku);
        return sku;
    }

    @Override
    public void deleteSku(Long id) {
        productSkuMapper.deleteById(id);
    }

    @Override
    public Category getCategoryById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return category;
    }

    @Override
    public Category getCategoryBySlug(String slug) {
        return categoryMapper.selectOne(
            new LambdaQueryWrapper<Category>().eq(Category::getSlug, slug)
        );
    }

    @Override
    public List<Category> getCategoryTree() {
        List<Category> allCategories = categoryMapper.selectList(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort)
        );
        
        return buildCategoryTree(allCategories, 0L);
    }

    private List<Category> buildCategoryTree(List<Category> categories, Long parentId) {
        return categories.stream()
            .filter(c -> parentId.equals(c.getParentId()))
            .peek(c -> c.setChildren(buildCategoryTree(categories, c.getId())))
            .collect(Collectors.toList());
    }

    @Override
    public List<Category> getRootCategories() {
        return categoryMapper.selectList(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, 0)
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort)
        );
    }

    @Override
    public List<Category> getChildCategories(Long parentId) {
        return categoryMapper.selectList(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, parentId)
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort)
        );
    }

    @Override
    public Category createCategory(Category category) {
        category.setStatus(1);
        categoryMapper.insert(category);
        return category;
    }

    @Override
    public Category updateCategory(Category category) {
        categoryMapper.updateById(category);
        return category;
    }

    @Override
    public void deleteCategory(Long id) {
        categoryMapper.deleteById(id);
    }

    @Override
    public Brand getBrandById(Long id) {
        Brand brand = brandMapper.selectById(id);
        if (brand == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return brand;
    }

    @Override
    public Brand getBrandBySlug(String slug) {
        return brandMapper.selectOne(
            new LambdaQueryWrapper<Brand>().eq(Brand::getSlug, slug)
        );
    }

    @Override
    public List<Brand> getAllBrands() {
        return brandMapper.selectList(
            new LambdaQueryWrapper<Brand>()
                .eq(Brand::getStatus, 1)
                .orderByAsc(Brand::getSort)
        );
    }

    @Override
    public Page<Brand> getBrandPage(int page, int size, String keyword) {
        Page<Brand> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Brand> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Brand::getName, keyword);
        }
        
        wrapper.orderByAsc(Brand::getSort);
        return brandMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public Brand createBrand(Brand brand) {
        brand.setStatus(1);
        brandMapper.insert(brand);
        return brand;
    }

    @Override
    public Brand updateBrand(Brand brand) {
        brandMapper.updateById(brand);
        return brand;
    }

    @Override
    public void deleteBrand(Long id) {
        brandMapper.deleteById(id);
    }

    private void copyDtoToEntity(ProductDTO dto, Product entity) {
        entity.setCategoryId(dto.getCategoryId());
        entity.setBrandId(dto.getBrandId());
        entity.setName(dto.getName());
        entity.setSlug(dto.getSlug());
        entity.setSku(dto.getSku());
        entity.setMainImage(dto.getMainImage());
        entity.setDescription(dto.getDescription());
        entity.setDetail(dto.getDetail());
        entity.setPrice(dto.getPrice());
        entity.setOriginalPrice(dto.getOriginalPrice());
        entity.setCostPrice(dto.getCostPrice());
        entity.setStock(dto.getStock());
        entity.setUnit(dto.getUnit());
        entity.setWeight(dto.getWeight());
        entity.setSort(dto.getSort());
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        entity.setIsNew(dto.getIsNew() != null ? dto.getIsNew() : 0);
        entity.setIsHot(dto.getIsHot() != null ? dto.getIsHot() : 0);
        entity.setIsRecommend(dto.getIsRecommend() != null ? dto.getIsRecommend() : 0);
        entity.setSeoTitle(dto.getSeoTitle());
        entity.setSeoKeywords(dto.getSeoKeywords());
        entity.setSeoDescription(dto.getSeoDescription());
    }
}
