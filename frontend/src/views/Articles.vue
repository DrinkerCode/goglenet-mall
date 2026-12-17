<template>
  <div class="articles-page">
    <h1>Articles</h1>
    
    <div class="articles-list" v-loading="loading">
      <router-link v-for="article in articles" :key="article.id" :to="`/article/${article.slug}`" class="article-card">
        <img v-if="article.cover" :src="article.cover" :alt="article.title" />
        <div class="article-content">
          <h2>{{ article.title }}</h2>
          <p>{{ article.summary }}</p>
          <div class="article-meta">
            <span>{{ article.author }}</span>
            <span>{{ formatDate(article.createTime) }}</span>
            <span>{{ article.viewCount }} views</span>
          </div>
        </div>
      </router-link>
    </div>
    
    <el-empty v-if="!loading && articles.length === 0" description="No articles yet" />
    
    <el-pagination
      v-model:current-page="page"
      :total="total"
      layout="prev, pager, next"
      @current-change="fetchArticles"
      style="margin-top: 30px; justify-content: center"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useHead } from '@vueuse/head'
import api from '@/utils/api'
import dayjs from 'dayjs'

const articles = ref([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)

useHead({ title: 'Articles', meta: [{ name: 'description', content: 'Latest articles and news' }] })

onMounted(() => fetchArticles())

async function fetchArticles() {
  loading.value = true
  try {
    const res = await api.get('/articles', { params: { page: page.value, size: 10 } })
    articles.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function formatDate(date) {
  return dayjs(date).format('YYYY-MM-DD')
}
</script>

<style lang="scss" scoped>
.articles-page {
  max-width: 900px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  
  h1 { margin-bottom: 24px; }
}

.article-card {
  display: flex;
  gap: 20px;
  padding: 20px 0;
  border-bottom: 1px solid #eee;
  text-decoration: none;
  color: inherit;
  
  &:hover h2 { color: #409eff; }
  
  img { width: 200px; height: 120px; object-fit: cover; border-radius: 8px; }
  
  .article-content {
    flex: 1;
    
    h2 { margin: 0 0 8px; font-size: 18px; }
    p { color: #666; margin: 0 0 12px; line-height: 1.6; }
    
    .article-meta {
      font-size: 12px;
      color: #999;
      
      span { margin-right: 16px; }
    }
  }
}
</style>
