<template>
  <div class="product-card" @click="goToProduct">
    <div class="product-image">
      <img :src="product.mainImage || '/images/placeholder.png'" :alt="product.name" />
      <div class="product-badges">
        <span v-if="product.isNew" class="badge new">New</span>
        <span v-if="product.isHot" class="badge hot">Hot</span>
      </div>
    </div>
    <div class="product-info">
      <h3 class="product-name">{{ product.name }}</h3>
      <div class="product-price">
        <span class="current-price">${{ product.price }}</span>
        <span v-if="product.originalPrice" class="original-price">
          ${{ product.originalPrice }}
        </span>
      </div>
      <div class="product-meta">
        <span class="sales">{{ product.sales }} sold</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const props = defineProps({
  product: {
    type: Object,
    required: true,
  },
})

const router = useRouter()

function goToProduct() {
  router.push(`/product/${props.product.slug}`)
}
</script>

<style lang="scss" scoped>
.product-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
}

.product-image {
  position: relative;
  padding-top: 100%;
  
  img {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  
  .product-badges {
    position: absolute;
    top: 8px;
    left: 8px;
    display: flex;
    flex-direction: column;
    gap: 4px;
    
    .badge {
      padding: 2px 8px;
      border-radius: 4px;
      font-size: 12px;
      color: #fff;
      
      &.new {
        background: #67c23a;
      }
      
      &.hot {
        background: #f56c6c;
      }
    }
  }
}

.product-info {
  padding: 12px;
}

.product-name {
  font-size: 14px;
  margin: 0 0 8px;
  line-height: 1.4;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-price {
  margin-bottom: 8px;
  
  .current-price {
    font-size: 18px;
    font-weight: bold;
    color: #f56c6c;
  }
  
  .original-price {
    font-size: 14px;
    color: #999;
    text-decoration: line-through;
    margin-left: 8px;
  }
}

.product-meta {
  font-size: 12px;
  color: #999;
}
</style>
