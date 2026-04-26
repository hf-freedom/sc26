const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    port: 3004,
    open: false,
    proxy: {
      '/api': {
        target: 'http://localhost:8004',
        changeOrigin: true
      }
    }
  }
})
