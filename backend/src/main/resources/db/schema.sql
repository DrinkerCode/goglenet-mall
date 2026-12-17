-- GogleNet Mall Database Schema
-- 创建数据库
CREATE DATABASE IF NOT EXISTS goglenet_mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE goglenet_mall;

-- 用户表
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `avatar` VARCHAR(255) COMMENT '头像',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0未知 1男 2女',
    `birthday` DATE COMMENT '生日',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
    `role` VARCHAR(20) DEFAULT 'USER' COMMENT '角色：USER用户 ADMIN管理员',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_email` (`email`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 用户地址表
CREATE TABLE `user_address` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '地址ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
    `province` VARCHAR(50) NOT NULL COMMENT '省',
    `city` VARCHAR(50) NOT NULL COMMENT '市',
    `district` VARCHAR(50) NOT NULL COMMENT '区',
    `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
    `postal_code` VARCHAR(20) COMMENT '邮政编码',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认：0否 1是',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户地址表';

-- 商品分类表
CREATE TABLE `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `slug` VARCHAR(100) NOT NULL COMMENT 'URL别名',
    `icon` VARCHAR(255) COMMENT '分类图标',
    `image` VARCHAR(255) COMMENT '分类图片',
    `description` VARCHAR(500) COMMENT '分类描述',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
    `seo_title` VARCHAR(100) COMMENT 'SEO标题',
    `seo_keywords` VARCHAR(200) COMMENT 'SEO关键词',
    `seo_description` VARCHAR(300) COMMENT 'SEO描述',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

-- 品牌表
CREATE TABLE `brand` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '品牌ID',
    `name` VARCHAR(50) NOT NULL COMMENT '品牌名称',
    `slug` VARCHAR(100) NOT NULL COMMENT 'URL别名',
    `logo` VARCHAR(255) COMMENT '品牌Logo',
    `description` TEXT COMMENT '品牌描述',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
    `seo_title` VARCHAR(100) COMMENT 'SEO标题',
    `seo_keywords` VARCHAR(200) COMMENT 'SEO关键词',
    `seo_description` VARCHAR(300) COMMENT 'SEO描述',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='品牌表';

-- 商品表
CREATE TABLE `product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `brand_id` BIGINT COMMENT '品牌ID',
    `name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `slug` VARCHAR(200) NOT NULL COMMENT 'URL别名',
    `sku` VARCHAR(100) COMMENT '商品SKU',
    `main_image` VARCHAR(255) COMMENT '主图',
    `images` TEXT COMMENT '商品图片JSON数组',
    `description` TEXT COMMENT '商品描述',
    `detail` LONGTEXT COMMENT '商品详情HTML',
    `price` DECIMAL(10,2) NOT NULL COMMENT '销售价',
    `original_price` DECIMAL(10,2) COMMENT '原价',
    `cost_price` DECIMAL(10,2) COMMENT '成本价',
    `stock` INT DEFAULT 0 COMMENT '库存',
    `sales` INT DEFAULT 0 COMMENT '销量',
    `unit` VARCHAR(20) COMMENT '单位',
    `weight` DECIMAL(10,3) COMMENT '重量(kg)',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0下架 1上架 2预售',
    `is_new` TINYINT DEFAULT 0 COMMENT '是否新品：0否 1是',
    `is_hot` TINYINT DEFAULT 0 COMMENT '是否热销：0否 1是',
    `is_recommend` TINYINT DEFAULT 0 COMMENT '是否推荐：0否 1是',
    `seo_title` VARCHAR(100) COMMENT 'SEO标题',
    `seo_keywords` VARCHAR(200) COMMENT 'SEO关键词',
    `seo_description` VARCHAR(300) COMMENT 'SEO描述',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_brand_id` (`brand_id`),
    KEY `idx_slug` (`slug`),
    KEY `idx_status` (`status`),
    KEY `idx_price` (`price`),
    KEY `idx_sales` (`sales`),
    FULLTEXT KEY `ft_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- 商品SKU表（规格）
CREATE TABLE `product_sku` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'SKU ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_code` VARCHAR(100) NOT NULL COMMENT 'SKU编码',
    `name` VARCHAR(200) COMMENT 'SKU名称',
    `specs` JSON COMMENT '规格属性JSON',
    `price` DECIMAL(10,2) NOT NULL COMMENT '销售价',
    `original_price` DECIMAL(10,2) COMMENT '原价',
    `stock` INT DEFAULT 0 COMMENT '库存',
    `image` VARCHAR(255) COMMENT 'SKU图片',
    `weight` DECIMAL(10,3) COMMENT '重量(kg)',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    UNIQUE KEY `uk_sku_code` (`sku_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品SKU表';

-- 商品属性表
CREATE TABLE `product_attribute` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '属性ID',
    `category_id` BIGINT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '属性名称',
    `type` TINYINT DEFAULT 1 COMMENT '类型：1规格属性 2参数属性',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品属性表';

-- 商品属性值表
CREATE TABLE `product_attribute_value` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '属性值ID',
    `attribute_id` BIGINT NOT NULL COMMENT '属性ID',
    `value` VARCHAR(100) NOT NULL COMMENT '属性值',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_attribute_id` (`attribute_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品属性值表';

-- 购物车表
CREATE TABLE `cart` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT COMMENT 'SKU ID',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
    `selected` TINYINT DEFAULT 1 COMMENT '是否选中：0否 1是',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    UNIQUE KEY `uk_user_product_sku` (`user_id`, `product_id`, `sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- 订单表
CREATE TABLE `orders` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单编号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    `freight_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '运费',
    `discount_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
    `coupon_id` BIGINT COMMENT '优惠券ID',
    `status` TINYINT DEFAULT 0 COMMENT '订单状态：0待付款 1待发货 2待收货 3已完成 4已取消 5已退款',
    `payment_type` TINYINT COMMENT '支付方式：1支付宝 2微信 3银行卡',
    `payment_time` DATETIME COMMENT '支付时间',
    `payment_no` VARCHAR(100) COMMENT '支付流水号',
    `delivery_company` VARCHAR(50) COMMENT '快递公司',
    `delivery_no` VARCHAR(100) COMMENT '快递单号',
    `delivery_time` DATETIME COMMENT '发货时间',
    `receive_time` DATETIME COMMENT '收货时间',
    `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人',
    `receiver_phone` VARCHAR(20) NOT NULL COMMENT '收货电话',
    `receiver_province` VARCHAR(50) COMMENT '省',
    `receiver_city` VARCHAR(50) COMMENT '市',
    `receiver_district` VARCHAR(50) COMMENT '区',
    `receiver_address` VARCHAR(255) COMMENT '详细地址',
    `user_note` VARCHAR(500) COMMENT '用户备注',
    `admin_note` VARCHAR(500) COMMENT '管理员备注',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 订单商品表
CREATE TABLE `order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单商品ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_id` BIGINT COMMENT 'SKU ID',
    `product_name` VARCHAR(200) NOT NULL COMMENT '商品名称',
    `sku_name` VARCHAR(200) COMMENT 'SKU名称',
    `product_image` VARCHAR(255) COMMENT '商品图片',
    `price` DECIMAL(10,2) NOT NULL COMMENT '商品单价',
    `quantity` INT NOT NULL COMMENT '数量',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '小计金额',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单商品表';

-- 优惠券表
CREATE TABLE `coupon` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
    `name` VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    `code` VARCHAR(50) COMMENT '优惠券码',
    `type` TINYINT DEFAULT 1 COMMENT '类型：1满减券 2折扣券 3无门槛券',
    `value` DECIMAL(10,2) COMMENT '优惠值（金额或折扣）',
    `min_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '最低消费金额',
    `max_discount` DECIMAL(10,2) COMMENT '最大优惠金额',
    `total` INT DEFAULT 0 COMMENT '发行总量',
    `used` INT DEFAULT 0 COMMENT '已使用数量',
    `per_limit` INT DEFAULT 1 COMMENT '每人限领数量',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_code` (`code`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券表';

-- 用户优惠券表
CREATE TABLE `user_coupon` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0未使用 1已使用 2已过期',
    `use_time` DATETIME COMMENT '使用时间',
    `order_id` BIGINT COMMENT '订单ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_coupon_id` (`coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

-- 轮播图表
CREATE TABLE `banner` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `title` VARCHAR(100) NOT NULL COMMENT '标题',
    `image` VARCHAR(255) NOT NULL COMMENT '图片',
    `link` VARCHAR(255) COMMENT '链接',
    `position` VARCHAR(50) DEFAULT 'home' COMMENT '位置：home首页 category分类页',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_position` (`position`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='轮播图表';

-- 文章表
CREATE TABLE `article` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '文章ID',
    `category_id` BIGINT COMMENT '分类ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `slug` VARCHAR(200) NOT NULL COMMENT 'URL别名',
    `cover` VARCHAR(255) COMMENT '封面图',
    `summary` VARCHAR(500) COMMENT '摘要',
    `content` LONGTEXT COMMENT '内容',
    `author` VARCHAR(50) COMMENT '作者',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0草稿 1发布',
    `seo_title` VARCHAR(100) COMMENT 'SEO标题',
    `seo_keywords` VARCHAR(200) COMMENT 'SEO关键词',
    `seo_description` VARCHAR(300) COMMENT 'SEO描述',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章表';

-- 文章分类表
CREATE TABLE `article_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `slug` VARCHAR(100) NOT NULL COMMENT 'URL别名',
    `description` VARCHAR(500) COMMENT '分类描述',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章分类表';

-- 单页表（关于我们、联系我们等）
CREATE TABLE `page` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '页面ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `slug` VARCHAR(100) NOT NULL COMMENT 'URL别名',
    `content` LONGTEXT COMMENT '内容',
    `seo_title` VARCHAR(100) COMMENT 'SEO标题',
    `seo_keywords` VARCHAR(200) COMMENT 'SEO关键词',
    `seo_description` VARCHAR(300) COMMENT 'SEO描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='单页表';

-- 商品评论表
CREATE TABLE `product_review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `order_id` BIGINT COMMENT '订单ID',
    `rating` TINYINT NOT NULL COMMENT '评分：1-5',
    `content` TEXT COMMENT '评论内容',
    `images` TEXT COMMENT '评论图片JSON数组',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0隐藏 1显示',
    `admin_reply` TEXT COMMENT '管理员回复',
    `admin_reply_time` DATETIME COMMENT '回复时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_product_id` (`product_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品评论表';

-- 商品收藏表
CREATE TABLE `product_favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品收藏表';

-- 站点配置表
CREATE TABLE `site_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
    `config_value` TEXT COMMENT '配置值',
    `description` VARCHAR(255) COMMENT '描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='站点配置表';

-- 友情链接表
CREATE TABLE `friend_link` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `name` VARCHAR(100) NOT NULL COMMENT '网站名称',
    `url` VARCHAR(255) NOT NULL COMMENT '网站地址',
    `logo` VARCHAR(255) COMMENT '网站Logo',
    `description` VARCHAR(255) COMMENT '网站描述',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='友情链接表';

-- 搜索关键词表
CREATE TABLE `search_keyword` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `keyword` VARCHAR(100) NOT NULL COMMENT '关键词',
    `search_count` INT DEFAULT 1 COMMENT '搜索次数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_keyword` (`keyword`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='搜索关键词表';

-- 插入默认管理员
INSERT INTO `user` (`username`, `password`, `email`, `nickname`, `role`, `status`) 
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin@goglenet.com', '管理员', 'ADMIN', 1);

-- 插入默认站点配置
INSERT INTO `site_config` (`config_key`, `config_value`, `description`) VALUES
('site_name', 'GogleNet Mall', '网站名称'),
('site_url', 'https://www.goglenet.com', '网站地址'),
('site_logo', '/images/logo.png', '网站Logo'),
('site_favicon', '/favicon.ico', '网站图标'),
('site_keywords', 'online shopping, ecommerce, buy online', '网站关键词'),
('site_description', 'Your trusted online shopping destination', '网站描述'),
('site_icp', '', 'ICP备案号'),
('site_copyright', '© 2024 GogleNet. All rights reserved.', '版权信息'),
('contact_email', 'support@goglenet.com', '联系邮箱'),
('contact_phone', '+1-800-123-4567', '联系电话'),
('contact_address', '123 Main Street, City, Country', '联系地址'),
('social_facebook', 'https://facebook.com/goglenet', 'Facebook链接'),
('social_twitter', 'https://twitter.com/goglenet', 'Twitter链接'),
('social_instagram', 'https://instagram.com/goglenet', 'Instagram链接'),
('free_shipping_amount', '99', '免运费金额'),
('default_freight', '10', '默认运费');

-- 插入默认单页
INSERT INTO `page` (`title`, `slug`, `content`, `seo_title`, `seo_keywords`, `seo_description`) VALUES
('About Us', 'about-us', '<h1>About Us</h1><p>Welcome to GogleNet Mall...</p>', 'About Us - GogleNet Mall', 'about us, company', 'Learn more about GogleNet Mall'),
('Contact Us', 'contact-us', '<h1>Contact Us</h1><p>Get in touch with us...</p>', 'Contact Us - GogleNet Mall', 'contact, support', 'Contact GogleNet Mall customer service'),
('Privacy Policy', 'privacy-policy', '<h1>Privacy Policy</h1><p>Your privacy is important to us...</p>', 'Privacy Policy - GogleNet Mall', 'privacy policy', 'GogleNet Mall privacy policy'),
('Terms of Service', 'terms-of-service', '<h1>Terms of Service</h1><p>By using our service...</p>', 'Terms of Service - GogleNet Mall', 'terms, conditions', 'GogleNet Mall terms of service'),
('Shipping Policy', 'shipping-policy', '<h1>Shipping Policy</h1><p>We offer worldwide shipping...</p>', 'Shipping Policy - GogleNet Mall', 'shipping, delivery', 'GogleNet Mall shipping policy'),
('Return Policy', 'return-policy', '<h1>Return Policy</h1><p>We accept returns within 30 days...</p>', 'Return Policy - GogleNet Mall', 'return, refund', 'GogleNet Mall return and refund policy');

-- 插入示例分类
INSERT INTO `category` (`id`, `parent_id`, `name`, `slug`, `description`, `sort`, `seo_title`, `seo_keywords`, `seo_description`) VALUES
(1, 0, 'Electronics', 'electronics', 'Electronic products', 1, 'Electronics - GogleNet Mall', 'electronics, gadgets', 'Shop electronics at GogleNet Mall'),
(2, 0, 'Clothing', 'clothing', 'Fashion clothing', 2, 'Clothing - GogleNet Mall', 'clothing, fashion', 'Shop clothing at GogleNet Mall'),
(3, 0, 'Home & Garden', 'home-garden', 'Home and garden products', 3, 'Home & Garden - GogleNet Mall', 'home, garden', 'Shop home & garden at GogleNet Mall'),
(4, 1, 'Smartphones', 'smartphones', 'Smartphones and mobile phones', 1, 'Smartphones - GogleNet Mall', 'smartphones, mobile', 'Shop smartphones at GogleNet Mall'),
(5, 1, 'Laptops', 'laptops', 'Laptops and computers', 2, 'Laptops - GogleNet Mall', 'laptops, computers', 'Shop laptops at GogleNet Mall'),
(6, 2, 'Men Clothing', 'men-clothing', 'Men fashion', 1, 'Men Clothing - GogleNet Mall', 'men clothing, fashion', 'Shop men clothing at GogleNet Mall'),
(7, 2, 'Women Clothing', 'women-clothing', 'Women fashion', 2, 'Women Clothing - GogleNet Mall', 'women clothing, fashion', 'Shop women clothing at GogleNet Mall');

-- 插入示例品牌
INSERT INTO `brand` (`name`, `slug`, `description`, `sort`, `seo_title`, `seo_keywords`, `seo_description`) VALUES
('Apple', 'apple', 'Apple Inc.', 1, 'Apple Products - GogleNet Mall', 'apple, iphone, macbook', 'Shop Apple products at GogleNet Mall'),
('Samsung', 'samsung', 'Samsung Electronics', 2, 'Samsung Products - GogleNet Mall', 'samsung, galaxy', 'Shop Samsung products at GogleNet Mall'),
('Nike', 'nike', 'Nike Inc.', 3, 'Nike Products - GogleNet Mall', 'nike, shoes, sportswear', 'Shop Nike products at GogleNet Mall'),
('Adidas', 'adidas', 'Adidas AG', 4, 'Adidas Products - GogleNet Mall', 'adidas, shoes, sportswear', 'Shop Adidas products at GogleNet Mall');
