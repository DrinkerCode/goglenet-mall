<template>
  <div class="not-found">
    <h1>404</h1>
    <p>Page Not Found</p>
    <router-link to="/">
      <el-button type="primary">Go Home</el-button>
    </router-link>
  </div>
</template>

<style lang="scss" scoped>
.not-found {
  text-align: center;
  padding: 100px 20px;
  
  h1 {
    font-size: 120px;
    color: #409eff;
    margin: 0;
  }
  
  p {
    font-size: 24px;
    color: #666;
    margin: 20px 0 40px;
  }
}
</style>
