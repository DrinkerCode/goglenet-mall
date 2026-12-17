package com.shop.mall.dto;

import lombok.Data;

import java.util.List;

@Data
public class SeoDTO {
    private String title;
    private String description;
    private String keywords;
    private String canonicalUrl;
    private String ogTitle;
    private String ogDescription;
    private String ogImage;
    private String ogType;
    private List<String> alternateUrls;
}


