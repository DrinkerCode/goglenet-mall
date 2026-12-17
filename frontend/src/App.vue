<template>
  <router-view />
</template>

<script setup>
import { useHead } from '@vueuse/head'

useHead({
  title: 'GogleNet Mall',
  meta: [
    { name: 'description', content: 'Your trusted online shopping destination' },
    { name: 'keywords', content: 'online shopping, ecommerce, buy online' },
    { property: 'og:type', content: 'website' },
    { property: 'og:site_name', content: 'GogleNet Mall' },
  ],
  htmlAttrs: {
    lang: 'en',
  },
})
</script>
