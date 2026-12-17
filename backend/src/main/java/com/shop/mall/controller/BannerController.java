package com.shop.mall.controller;

import com.shop.mall.common.PageResult;
import com.shop.mall.common.Result;
import com.shop.mall.entity.Article;
import com.shop.mall.entity.ArticleCategory;
import com.shop.mall.entity.Banner;
import com.shop.mall.entity.FriendLink;
import com.shop.mall.service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Banner", description = "Banner APIs")
@RestController
@RequestMapping("/banners")
@RequiredArgsConstructor
public class BannerController {

    private final ContentService contentService;

    @Operation(summary = "Get active banners")
    @GetMapping
    public Result<List<Banner>> getActiveBanners(@RequestParam(required = false) String position) {
        return Result.success(contentService.getActiveBanners(position));
    }
}

@Tag(name = "Article", description = "Article APIs")
@RestController
@RequestMapping("/articles")
@RequiredArgsConstructor
class ArticleController {

    private final ContentService contentService;

    @Operation(summary = "Get article list")
    @GetMapping
    public Result<PageResult<Article>> getArticlePage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Article> articlePage = contentService.getArticlePage(page, size, categoryId, 1);
        PageResult<Article> result = PageResult.of(
            articlePage.getRecords(), articlePage.getTotal(), articlePage.getSize(), articlePage.getCurrent()
        );
        return Result.success(result);
    }

    @Operation(summary = "Get article by ID")
    @GetMapping("/{id}")
    public Result<Article> getArticleById(@PathVariable Long id) {
        contentService.incrementViewCount(id);
        return Result.success(contentService.getArticleById(id));
    }

    @Operation(summary = "Get article by slug")
    @GetMapping("/slug/{slug}")
    public Result<Article> getArticleBySlug(@PathVariable String slug) {
        Article article = contentService.getArticleBySlug(slug);
        contentService.incrementViewCount(article.getId());
        return Result.success(article);
    }

    @Operation(summary = "Get latest articles")
    @GetMapping("/latest")
    public Result<List<Article>> getLatestArticles(@RequestParam(defaultValue = "5") int limit) {
        return Result.success(contentService.getLatestArticles(limit));
    }
}

@Tag(name = "Article Category", description = "Article Category APIs")
@RestController
@RequestMapping("/article-categories")
@RequiredArgsConstructor
class ArticleCategoryController {

    private final ContentService contentService;

    @Operation(summary = "Get all article categories")
    @GetMapping
    public Result<List<ArticleCategory>> getAllArticleCategories() {
        return Result.success(contentService.getAllArticleCategories());
    }

    @Operation(summary = "Get article category by slug")
    @GetMapping("/slug/{slug}")
    public Result<ArticleCategory> getCategoryBySlug(@PathVariable String slug) {
        return Result.success(contentService.getArticleCategoryBySlug(slug));
    }
}

@Tag(name = "Page", description = "Page APIs")
@RestController
@RequestMapping("/pages")
@RequiredArgsConstructor
class PageController {

    private final ContentService contentService;

    @Operation(summary = "Get all pages")
    @GetMapping
    public Result<List<com.shop.mall.entity.Page>> getAllPages() {
        return Result.success(contentService.getAllPages());
    }

    @Operation(summary = "Get page by slug")
    @GetMapping("/{slug}")
    public Result<com.shop.mall.entity.Page> getPageBySlug(@PathVariable String slug) {
        return Result.success(contentService.getPageBySlug(slug));
    }
}

@Tag(name = "Friend Link", description = "Friend Link APIs")
@RestController
@RequestMapping("/friend-links")
@RequiredArgsConstructor
class FriendLinkController {

    private final ContentService contentService;

    @Operation(summary = "Get active friend links")
    @GetMapping
    public Result<List<FriendLink>> getActiveFriendLinks() {
        return Result.success(contentService.getActiveFriendLinks());
    }
}

@Tag(name = "Site Config", description = "Site Config APIs")
@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
class SiteConfigController {

    private final ContentService contentService;

    @Operation(summary = "Get all site configs")
    @GetMapping("/configs")
    public Result<Map<String, String>> getAllConfigs() {
        return Result.success(contentService.getAllConfigs());
    }

    @Operation(summary = "Get config by key")
    @GetMapping("/configs/{key}")
    public Result<String> getConfigValue(@PathVariable String key) {
        return Result.success(contentService.getConfigValue(key));
    }
}

@Tag(name = "Admin - Content", description = "Admin Content Management APIs")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
class AdminContentController {

    private final ContentService contentService;

    @Operation(summary = "Get banner list")
    @GetMapping("/banners")
    public Result<List<Banner>> getAllBanners() {
        return Result.success(contentService.getActiveBanners(null));
    }

    @Operation(summary = "Create banner")
    @PostMapping("/banners")
    public Result<Banner> createBanner(@RequestBody Banner banner) {
        return Result.success(contentService.createBanner(banner));
    }

    @Operation(summary = "Update banner")
    @PutMapping("/banners/{id}")
    public Result<Banner> updateBanner(@PathVariable Long id, @RequestBody Banner banner) {
        banner.setId(id);
        return Result.success(contentService.updateBanner(banner));
    }

    @Operation(summary = "Delete banner")
    @DeleteMapping("/banners/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        contentService.deleteBanner(id);
        return Result.success();
    }

    @Operation(summary = "Get article list (admin)")
    @GetMapping("/articles")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<Article>> getArticlePage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        return Result.success(contentService.getArticlePage(page, size, categoryId, status));
    }

    @Operation(summary = "Create article")
    @PostMapping("/articles")
    public Result<Article> createArticle(@RequestBody Article article) {
        return Result.success(contentService.createArticle(article));
    }

    @Operation(summary = "Update article")
    @PutMapping("/articles/{id}")
    public Result<Article> updateArticle(@PathVariable Long id, @RequestBody Article article) {
        article.setId(id);
        return Result.success(contentService.updateArticle(article));
    }

    @Operation(summary = "Delete article")
    @DeleteMapping("/articles/{id}")
    public Result<Void> deleteArticle(@PathVariable Long id) {
        contentService.deleteArticle(id);
        return Result.success();
    }

    @Operation(summary = "Create article category")
    @PostMapping("/article-categories")
    public Result<ArticleCategory> createArticleCategory(@RequestBody ArticleCategory category) {
        return Result.success(contentService.createArticleCategory(category));
    }

    @Operation(summary = "Update article category")
    @PutMapping("/article-categories/{id}")
    public Result<ArticleCategory> updateArticleCategory(@PathVariable Long id, @RequestBody ArticleCategory category) {
        category.setId(id);
        return Result.success(contentService.updateArticleCategory(category));
    }

    @Operation(summary = "Delete article category")
    @DeleteMapping("/article-categories/{id}")
    public Result<Void> deleteArticleCategory(@PathVariable Long id) {
        contentService.deleteArticleCategory(id);
        return Result.success();
    }

    @Operation(summary = "Create page")
    @PostMapping("/pages")
    public Result<com.shop.mall.entity.Page> createPage(@RequestBody com.shop.mall.entity.Page pageEntity) {
        return Result.success(contentService.createPage(pageEntity));
    }

    @Operation(summary = "Update page")
    @PutMapping("/pages/{id}")
    public Result<com.shop.mall.entity.Page> updatePage(@PathVariable Long id, @RequestBody com.shop.mall.entity.Page pageEntity) {
        pageEntity.setId(id);
        return Result.success(contentService.updatePage(pageEntity));
    }

    @Operation(summary = "Delete page")
    @DeleteMapping("/pages/{id}")
    public Result<Void> deletePage(@PathVariable Long id) {
        contentService.deletePage(id);
        return Result.success();
    }

    @Operation(summary = "Get friend link list")
    @GetMapping("/friend-links")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<FriendLink>> getFriendLinkPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(contentService.getFriendLinkPage(page, size));
    }

    @Operation(summary = "Create friend link")
    @PostMapping("/friend-links")
    public Result<FriendLink> createFriendLink(@RequestBody FriendLink link) {
        return Result.success(contentService.createFriendLink(link));
    }

    @Operation(summary = "Update friend link")
    @PutMapping("/friend-links/{id}")
    public Result<FriendLink> updateFriendLink(@PathVariable Long id, @RequestBody FriendLink link) {
        link.setId(id);
        return Result.success(contentService.updateFriendLink(link));
    }

    @Operation(summary = "Delete friend link")
    @DeleteMapping("/friend-links/{id}")
    public Result<Void> deleteFriendLink(@PathVariable Long id) {
        contentService.deleteFriendLink(id);
        return Result.success();
    }

    @Operation(summary = "Set config value")
    @PutMapping("/configs/{key}")
    public Result<Void> setConfigValue(@PathVariable String key, @RequestBody String value) {
        contentService.setConfigValue(key, value);
        return Result.success();
    }
}
