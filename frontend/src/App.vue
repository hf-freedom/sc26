<template>
  <div id="app">
    <el-container style="height: 100vh">
      <el-header style="background: linear-gradient(90deg, #409EFF, #67C23A); color: #fff; padding: 0 20px; display: flex; align-items: center;">
        <div style="font-size: 20px; font-weight: bold; display: flex; align-items: center;">
          <i class="el-icon-service" style="margin-right: 10px; font-size: 24px;"></i>
          售后管理系统
        </div>
        <div style="margin-left: 30px;">
          <el-breadcrumb separator="/" style="color: rgba(255,255,255,0.8);">
            <el-breadcrumb-item :to="{ path: '/' }">
              <span style="color: #fff;">首页</span>
            </el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title">
              <span style="color: #fff;">{{ $route.meta.title }}</span>
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
      </el-header>
      <el-container>
        <el-aside width="200px" style="background: #304156;">
          <el-menu
            router
            :default-active="$route.path"
            background-color="#304156"
            text-color="#bfcbd9"
            active-text-color="#409EFF"
            style="border: none;">
            <el-menu-item index="/orders">
              <i class="el-icon-document"></i>
              <span slot="title">订单列表</span>
            </el-menu-item>
            <el-menu-item index="/aftersales">
              <i class="el-icon-s-opportunity"></i>
              <span slot="title">售后管理</span>
            </el-menu-item>
            <el-menu-item index="/refunds">
              <i class="el-icon-money"></i>
              <span slot="title">退款管理</span>
            </el-menu-item>
            <el-menu-item index="/tasks">
              <i class="el-icon-time"></i>
              <span slot="title">定时任务</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main style="background: #f4f4f5; padding: 20px;">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

#app {
  height: 100%;
}
</style>
