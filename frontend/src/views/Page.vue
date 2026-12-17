<template>
  <div class="page-view">
    <div class="page-content" v-if="page">
      <h1>{{ page.title }}</h1>
      <div class="content" v-html="page.content"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useHead } from '@vueuse/head'
import api from '@/utils/api'

const route = useRoute()
const page = ref(null)

watch(() => route.params.slug, fetchPage, { immediate: true })

async function fetchPage() {
  try {
    const res = await api.get(`/pages/${route.params.slug}`)
    page.value = res.data
    
    useHead({
      title: res.data?.seoTitle || res.data?.title,
      meta: [
        { name: 'description', content: res.data?.seoDescription },
        { name: 'keywords', content: res.data?.seoKeywords },
      ],
    })
  } catch (e) {
    console.error('Page not found:', e)
  }
}
</script>

<style lang="scss" scoped>
.page-view {
  max-width: 900px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  
  h1 {
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #eee;
  }
  
  .content {
    line-height: 1.8;
    
    h1, h2, h3 { margin: 24px 0 12px; }
    p { margin: 12px 0; }
    ul, ol { margin: 12px 0; padding-left: 24px; }
    img { max-width: 100%; }
  }
}
</style>
