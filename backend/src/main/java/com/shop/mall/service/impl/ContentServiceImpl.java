package com.shop.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.mall.common.ResultCode;
import com.shop.mall.entity.*;
import com.shop.mall.exception.BusinessException;
import com.shop.mall.mapper.*;
import com.shop.mall.service.ContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ContentServiceImpl implements ContentService {

    private final BannerMapper bannerMapper;
    private final ArticleMapper articleMapper;
    private final ArticleCategoryMapper articleCategoryMapper;
    private final PageMapper pageMapper;
    private final FriendLinkMapper friendLinkMapper;
    private final SiteConfigMapper siteConfigMapper;

    @Override
    public Banner getBannerById(Long id) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return banner;
    }

    @Override
    public List<Banner> getActiveBanners(String position) {
        LocalDateTime now = LocalDateTime.now();
        return bannerMapper.selectList(
            new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1)
                .eq(position != null, Banner::getPosition, position)
                .and(w -> w.isNull(Banner::getStartTime)
                    .or().le(Banner::getStartTime, now))
                .and(w -> w.isNull(Banner::getEndTime)
                    .or().ge(Banner::getEndTime, now))
                .orderByAsc(Banner::getSort)
        );
    }

    @Override
    public Banner createBanner(Banner banner) {
        banner.setStatus(1);
        bannerMapper.insert(banner);
        return banner;
    }

    @Override
    public Banner updateBanner(Banner banner) {
        bannerMapper.updateById(banner);
        return banner;
    }

    @Override
    public void deleteBanner(Long id) {
        bannerMapper.deleteById(id);
    }

    @Override
    public Article getArticleById(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return article;
    }

    @Override
    public Article getArticleBySlug(String slug) {
        Article article = articleMapper.selectOne(
            new LambdaQueryWrapper<Article>().eq(Article::getSlug, slug)
        );
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return article;
    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<Article> getArticlePage(int page, int size, Long categoryId, Integer status) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Article> pageParam = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(categoryId != null, Article::getCategoryId, categoryId)
               .eq(status != null, Article::getStatus, status)
               .orderByDesc(Article::getCreateTime);
        
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Article> articlePage = articleMapper.selectPage(pageParam, wrapper);
        articlePage.getRecords().forEach(article -> {
            if (article.getCategoryId() != null) {
                article.setCategory(articleCategoryMapper.selectById(article.getCategoryId()));
            }
        });
        
        return articlePage;
    }

    @Override
    public List<Article> getLatestArticles(int limit) {
        return articleMapper.selectList(
            new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, 1)
                .orderByDesc(Article::getCreateTime)
                .last("LIMIT " + limit)
        );
    }

    @Override
    public Article createArticle(Article article) {
        article.setViewCount(0);
        article.setStatus(article.getStatus() != null ? article.getStatus() : 1);
        articleMapper.insert(article);
        return article;
    }

    @Override
    public Article updateArticle(Article article) {
        articleMapper.updateById(article);
        return article;
    }

    @Override
    public void deleteArticle(Long id) {
        articleMapper.deleteById(id);
    }

    @Override
    public void incrementViewCount(Long id) {
        Article article = articleMapper.selectById(id);
        if (article != null) {
            article.setViewCount(article.getViewCount() + 1);
            articleMapper.updateById(article);
        }
    }

    @Override
    public ArticleCategory getArticleCategoryById(Long id) {
        ArticleCategory category = articleCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return category;
    }

    @Override
    public ArticleCategory getArticleCategoryBySlug(String slug) {
        return articleCategoryMapper.selectOne(
            new LambdaQueryWrapper<ArticleCategory>().eq(ArticleCategory::getSlug, slug)
        );
    }

    @Override
    public List<ArticleCategory> getAllArticleCategories() {
        return articleCategoryMapper.selectList(
            new LambdaQueryWrapper<ArticleCategory>()
                .eq(ArticleCategory::getStatus, 1)
                .orderByAsc(ArticleCategory::getSort)
        );
    }

    @Override
    public ArticleCategory createArticleCategory(ArticleCategory category) {
        category.setStatus(1);
        articleCategoryMapper.insert(category);
        return category;
    }

    @Override
    public ArticleCategory updateArticleCategory(ArticleCategory category) {
        articleCategoryMapper.updateById(category);
        return category;
    }

    @Override
    public void deleteArticleCategory(Long id) {
        articleCategoryMapper.deleteById(id);
    }

    @Override
    public Page getPageById(Long id) {
        Page pageEntity = pageMapper.selectById(id);
        if (pageEntity == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return pageEntity;
    }

    @Override
    public Page getPageBySlug(String slug) {
        Page pageEntity = pageMapper.selectOne(
            new LambdaQueryWrapper<Page>().eq(Page::getSlug, slug)
        );
        if (pageEntity == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return pageEntity;
    }

    @Override
    public List<Page> getAllPages() {
        return pageMapper.selectList(
            new LambdaQueryWrapper<Page>()
                .eq(Page::getStatus, 1)
                .orderByAsc(Page::getId)
        );
    }

    @Override
    public Page createPage(Page pageEntity) {
        pageEntity.setStatus(1);
        pageMapper.insert(pageEntity);
        return pageEntity;
    }

    @Override
    public Page updatePage(Page pageEntity) {
        pageMapper.updateById(pageEntity);
        return pageEntity;
    }

    @Override
    public void deletePage(Long id) {
        pageMapper.deleteById(id);
    }

    @Override
    public FriendLink getFriendLinkById(Long id) {
        FriendLink link = friendLinkMapper.selectById(id);
        if (link == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return link;
    }

    @Override
    public List<FriendLink> getActiveFriendLinks() {
        return friendLinkMapper.selectList(
            new LambdaQueryWrapper<FriendLink>()
                .eq(FriendLink::getStatus, 1)
                .orderByAsc(FriendLink::getSort)
        );
    }

    @Override
    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<FriendLink> getFriendLinkPage(int page, int size) {
        return friendLinkMapper.selectPage(
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size),
            new LambdaQueryWrapper<FriendLink>().orderByAsc(FriendLink::getSort)
        );
    }

    @Override
    public FriendLink createFriendLink(FriendLink link) {
        link.setStatus(1);
        friendLinkMapper.insert(link);
        return link;
    }

    @Override
    public FriendLink updateFriendLink(FriendLink link) {
        friendLinkMapper.updateById(link);
        return link;
    }

    @Override
    public void deleteFriendLink(Long id) {
        friendLinkMapper.deleteById(id);
    }

    @Override
    public String getConfigValue(String key) {
        SiteConfig config = siteConfigMapper.selectOne(
            new LambdaQueryWrapper<SiteConfig>().eq(SiteConfig::getConfigKey, key)
        );
        return config != null ? config.getConfigValue() : null;
    }

    @Override
    public void setConfigValue(String key, String value) {
        SiteConfig config = siteConfigMapper.selectOne(
            new LambdaQueryWrapper<SiteConfig>().eq(SiteConfig::getConfigKey, key)
        );
        
        if (config != null) {
            config.setConfigValue(value);
            siteConfigMapper.updateById(config);
        } else {
            config = new SiteConfig();
            config.setConfigKey(key);
            config.setConfigValue(value);
            siteConfigMapper.insert(config);
        }
    }

    @Override
    public Map<String, String> getAllConfigs() {
        List<SiteConfig> configs = siteConfigMapper.selectList(null);
        Map<String, String> result = new HashMap<>();
        configs.forEach(c -> result.put(c.getConfigKey(), c.getConfigValue()));
        return result;
    }
}
