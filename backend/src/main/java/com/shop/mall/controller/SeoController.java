package com.shop.mall.controller;

import com.shop.mall.common.Result;
import com.shop.mall.dto.SeoDTO;
import com.shop.mall.dto.SitemapDTO;
import com.shop.mall.service.ProductService;
import com.shop.mall.service.ContentService;
import com.shop.mall.entity.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Tag(name = "SEO", description = "SEO APIs")
@RestController
@RequestMapping("/seo")
@RequiredArgsConstructor
public class SeoController {

    private final ProductService productService;
    private final ContentService contentService;

    @Value("${shop.seo.site-url:https://www.goglenet.com}")
    private String siteUrl;

    @Value("${shop.seo.site-name:GogleNet Mall}")
    private String siteName;

    @Operation(summary = "Get robots.txt content")
    @GetMapping("/robots.txt")
    public String getRobotsTxt() {
        StringBuilder sb = new StringBuilder();
        sb.append("User-agent: *\n");
        sb.append("Allow: /\n");
        sb.append("Disallow: /api/\n");
        sb.append("Disallow: /admin/\n");
        sb.append("Disallow: /cart\n");
        sb.append("Disallow: /checkout\n");
        sb.append("Disallow: /user/\n");
        sb.append("\n");
        sb.append("Sitemap: ").append(siteUrl).append("/sitemap.xml\n");
        return sb.toString();
    }

    @Operation(summary = "Get sitemap.xml")
    @GetMapping("/sitemap.xml")
    public String getSitemapXml() {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        sb.append(buildUrlElement("", now, "1.0", "daily"));
        
        List<Category> categories = productService.getCategoryTree();
        for (Category category : categories) {
            sb.append(buildUrlElement("/category/" + category.getSlug(), now, "0.8", "weekly"));
            addCategoryUrls(sb, category, now);
        }
        
        List<Brand> brands = productService.getAllBrands();
        for (Brand brand : brands) {
            sb.append(buildUrlElement("/brand/" + brand.getSlug(), now, "0.7", "weekly"));
        }
        
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Product> productPage = 
            productService.getProductPage(1, 10000, null, null, null, null, null, 1);
        for (Product product : productPage.getRecords()) {
            sb.append(buildUrlElement("/product/" + product.getSlug(), now, "0.9", "daily"));
        }
        
        List<Page> pages = contentService.getAllPages();
        for (Page page : pages) {
            sb.append(buildUrlElement("/page/" + page.getSlug(), now, "0.6", "monthly"));
        }
        
        List<Article> articles = contentService.getLatestArticles(1000);
        for (Article article : articles) {
            sb.append(buildUrlElement("/article/" + article.getSlug(), now, "0.6", "monthly"));
        }
        
        sb.append("</urlset>");
        return sb.toString();
    }

    private void addCategoryUrls(StringBuilder sb, Category category, String now) {
        if (category.getChildren() != null) {
            for (Category child : category.getChildren()) {
                sb.append(buildUrlElement("/category/" + child.getSlug(), now, "0.8", "weekly"));
                addCategoryUrls(sb, child, now);
            }
        }
    }

    private String buildUrlElement(String path, String lastmod, String priority, String changefreq) {
        StringBuilder sb = new StringBuilder();
        sb.append("  <url>\n");
        sb.append("    <loc>").append(siteUrl).append(path).append("</loc>\n");
        sb.append("    <lastmod>").append(lastmod).append("</lastmod>\n");
        sb.append("    <changefreq>").append(changefreq).append("</changefreq>\n");
        sb.append("    <priority>").append(priority).append("</priority>\n");
        sb.append("  </url>\n");
        return sb.toString();
    }

    @Operation(summary = "Get structured data for product")
    @GetMapping("/structured-data/product/{id}")
    public Result<Map<String, Object>> getProductStructuredData(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        Map<String, Object> data = new LinkedHashMap<>();
        
        data.put("@context", "https://schema.org/");
        data.put("@type", "Product");
        data.put("name", product.getName());
        data.put("description", product.getDescription());
        data.put("image", product.getMainImage() != null ? 
            Collections.singletonList(siteUrl + product.getMainImage()) : Collections.emptyList());
        data.put("url", siteUrl + "/product/" + product.getSlug());
        
        Map<String, Object> offers = new LinkedHashMap<>();
        offers.put("@type", "Offer");
        offers.put("price", product.getPrice());
        offers.put("priceCurrency", "USD");
        offers.put("availability", product.getStock() > 0 ? 
            "https://schema.org/InStock" : "https://schema.org/OutOfStock");
        offers.put("url", siteUrl + "/product/" + product.getSlug());
        data.put("offers", offers);
        
        if (product.getBrandId() != null) {
            Brand brand = productService.getBrandById(product.getBrandId());
            Map<String, Object> brandData = new LinkedHashMap<>();
            brandData.put("@type", "Brand");
            brandData.put("name", brand.getName());
            data.put("brand", brandData);
        }
        
        return Result.success(data);
    }

    @Operation(summary = "Get structured data for organization")
    @GetMapping("/structured-data/organization")
    public Result<Map<String, Object>> getOrganizationStructuredData() {
        Map<String, String> configs = contentService.getAllConfigs();
        Map<String, Object> data = new LinkedHashMap<>();
        
        data.put("@context", "https://schema.org/");
        data.put("@type", "Organization");
        data.put("name", configs.getOrDefault("site_name", siteName));
        data.put("url", configs.getOrDefault("site_url", siteUrl));
        data.put("logo", siteUrl + configs.getOrDefault("site_logo", "/images/logo.png"));
        
        Map<String, Object> contactPoint = new LinkedHashMap<>();
        contactPoint.put("@type", "ContactPoint");
        contactPoint.put("telephone", configs.getOrDefault("contact_phone", ""));
        contactPoint.put("contactType", "customer service");
        data.put("contactPoint", Collections.singletonList(contactPoint));
        
        List<Map<String, String>> sameAs = new ArrayList<>();
        String facebook = configs.get("social_facebook");
        String twitter = configs.get("social_twitter");
        String instagram = configs.get("social_instagram");
        
        if (facebook != null && !facebook.isEmpty()) {
            sameAs.add(Map.of("@type", "WebSite", "url", facebook));
        }
        if (twitter != null && !twitter.isEmpty()) {
            sameAs.add(Map.of("@type", "WebSite", "url", twitter));
        }
        if (instagram != null && !instagram.isEmpty()) {
            sameAs.add(Map.of("@type", "WebSite", "url", instagram));
        }
        
        if (!sameAs.isEmpty()) {
            data.put("sameAs", sameAs);
        }
        
        return Result.success(data);
    }

    @Operation(summary = "Get structured data for website")
    @GetMapping("/structured-data/website")
    public Result<Map<String, Object>> getWebsiteStructuredData() {
        Map<String, String> configs = contentService.getAllConfigs();
        Map<String, Object> data = new LinkedHashMap<>();
        
        data.put("@context", "https://schema.org/");
        data.put("@type", "WebSite");
        data.put("name", configs.getOrDefault("site_name", siteName));
        data.put("url", configs.getOrDefault("site_url", siteUrl));
        data.put("description", configs.getOrDefault("site_description", ""));
        
        Map<String, Object> potentialAction = new LinkedHashMap<>();
        potentialAction.put("@type", "SearchAction");
        potentialAction.put("target", siteUrl + "/search?q={search_term_string}");
        potentialAction.put("query-input", "required name=search_term_string");
        data.put("potentialAction", potentialAction);
        
        return Result.success(data);
    }

    @Operation(summary = "Get structured data for breadcrumb")
    @GetMapping("/structured-data/breadcrumb")
    public Result<Map<String, Object>> getBreadcrumbStructuredData(@RequestParam List<String> items) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("@context", "https://schema.org/");
        data.put("@type", "BreadcrumbList");
        
        List<Map<String, Object>> itemListElement = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            String[] parts = items.get(i).split("\\|");
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("@type", "ListItem");
            item.put("position", i + 1);
            item.put("name", parts[0]);
            if (parts.length > 1) {
                item.put("item", siteUrl + parts[1]);
            }
            itemListElement.add(item);
        }
        data.put("itemListElement", itemListElement);
        
        return Result.success(data);
    }
}
