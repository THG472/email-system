const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  publicPath: '/email-system/',
  devServer: {
    port: 8082,
    proxy: {
      '/email-system': {
        target: 'http://localhost:8081',
        changeOrigin: true
      }
    }
  }
})
