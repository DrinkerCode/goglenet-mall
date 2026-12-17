<template>
  <div class="article-detail-page">
    <article class="article-content" v-if="article">
      <h1>{{ article.title }}</h1>
      <div class="article-meta">
        <span v-if="article.author">By {{ article.author }}</span>
        <span>{{ formatDate(article.createTime) }}</span>
        <span>{{ article.viewCount }} views</span>
      </div>
      <img v-if="article.cover" :src="article.cover" :alt="article.title" class="cover-image" />
      <div class="content" v-html="article.content"></div>
    </article>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useHead } from '@vueuse/head'
import api from '@/utils/api'
import dayjs from 'dayjs'

const route = useRoute()
const article = ref(null)

watch(() => route.params.slug, fetchArticle, { immediate: true })

async function fetchArticle() {
  try {
    const res = await api.get(`/articles/slug/${route.params.slug}`)
    article.value = res.data
    useHead({ title: res.data?.seoTitle || res.data?.title, meta: [{ name: 'description', content: res.data?.seoDescription || res.data?.summary }] })
  } catch (e) {}
}

function formatDate(date) {
  return dayjs(date).format('YYYY-MM-DD')
}
</script>

<style lang="scss" scoped>
.article-detail-page {
  max-width: 800px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  
  .article-content {
    h1 { margin-bottom: 16px; }
    
    .article-meta {
      color: #999;
      font-size: 14px;
      margin-bottom: 24px;
      
      span { margin-right: 16px; }
    }
    
    .cover-image {
      width: 100%;
      max-height: 400px;
      object-fit: cover;
      border-radius: 8px;
      margin-bottom: 24px;
    }
    
    .content {
      line-height: 1.8;
      
      h1, h2, h3 { margin: 24px 0 12px; }
      p { margin: 12px 0; }
      img { max-width: 100%; }
    }
  }
}
</style>
