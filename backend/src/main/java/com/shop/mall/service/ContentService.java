package com.shop.mall.service;

import com.shop.mall.entity.Article;
import com.shop.mall.entity.ArticleCategory;
import com.shop.mall.entity.Banner;
import com.shop.mall.entity.FriendLink;
import com.shop.mall.entity.Page;

import java.util.List;
import java.util.Map;

public interface ContentService {
    Banner getBannerById(Long id);
    List<Banner> getActiveBanners(String position);
    Banner createBanner(Banner banner);
    Banner updateBanner(Banner banner);
    void deleteBanner(Long id);
    
    Article getArticleById(Long id);
    Article getArticleBySlug(String slug);
    com.baomidou.mybatisplus.extension.plugins.pagination.Page<Article> getArticlePage(int page, int size, Long categoryId, Integer status);
    List<Article> getLatestArticles(int limit);
    Article createArticle(Article article);
    Article updateArticle(Article article);
    void deleteArticle(Long id);
    void incrementViewCount(Long id);
    
    ArticleCategory getArticleCategoryById(Long id);
    ArticleCategory getArticleCategoryBySlug(String slug);
    List<ArticleCategory> getAllArticleCategories();
    ArticleCategory createArticleCategory(ArticleCategory category);
    ArticleCategory updateArticleCategory(ArticleCategory category);
    void deleteArticleCategory(Long id);
    
    Page getPageById(Long id);
    Page getPageBySlug(String slug);
    List<Page> getAllPages();
    Page createPage(Page pageEntity);
    Page updatePage(Page pageEntity);
    void deletePage(Long id);
    
    FriendLink getFriendLinkById(Long id);
    List<FriendLink> getActiveFriendLinks();
    com.baomidou.mybatisplus.extension.plugins.pagination.Page<FriendLink> getFriendLinkPage(int page, int size);
    FriendLink createFriendLink(FriendLink link);
    FriendLink updateFriendLink(FriendLink link);
    void deleteFriendLink(Long id);
    
    String getConfigValue(String key);
    void setConfigValue(String key, String value);
    Map<String, String> getAllConfigs();
}
