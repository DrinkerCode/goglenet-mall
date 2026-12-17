package com.shop.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("brand")
public class Brand implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String slug;
    private String logo;
    private String description;
    private Integer sort;
    private Integer status;
    private String seoTitle;
    private String seoKeywords;
    private String seoDescription;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
