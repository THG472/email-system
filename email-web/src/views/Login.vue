<template>
  <div class="login-container">
    <div class="login-card">
      <h2 class="login-title">邮件系统登录</h2>
      <el-form :model="form" @submit.native.prevent="handleLogin">
        <el-form-item>
          <el-input v-model="form.username" placeholder="请输入用户名" prefix-icon="el-icon-user" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" placeholder="请输入密码" prefix-icon="el-icon-lock" size="large"
                    type="password" show-password @keyup.enter.native="handleLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading"
                     style="width:100%;" @click="handleLogin">登录</el-button>
        </el-form-item>
      </el-form>
      <p class="login-hint">管理员账号：admin / 123456</p>
      <p class="register-link">
        还没有账号？<a href="#/register">立即注册</a>
      </p>
    </div>
  </div>
</template>

<script>
import { userApi } from '../api';

export default {
  name: 'Login',
  data() {
    return {
      form: { username: '', password: '' },
      loading: false
    };
  },
  methods: {
    handleLogin() {
      if (!this.form.username || !this.form.password) {
        this.$message.warning('请输入用户名和密码');
        return;
      }
      this.loading = true;
      userApi.login(this.form).then(res => {
        this.loading = false;
        this.$store.dispatch('login', res.data);
        this.$router.push('/main/outbox');
      }).catch(() => {
        this.loading = false;
      });
    }
  }
};
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-card {
  background: #fff;
  border-radius: 12px;
  padding: 40px;
  width: 400px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
}
.login-title {
  text-align: center;
  font-size: 24px;
  color: #303133;
  margin-bottom: 30px;
}
.login-hint {
  text-align: center;
  color: #909399;
  font-size: 12px;
  margin-top: 10px;
}
.register-link {
  text-align: center;
  color: #909399;
  font-size: 13px;
  margin-top: 10px;
}
.register-link a {
  color: #409EFF;
  text-decoration: none;
}
.register-link a:hover {
  text-decoration: underline;
}
</style>
