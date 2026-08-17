<template>
  <div class="register-container">
    <div class="register-card">
      <h2 class="register-title">用户注册</h2>
      <el-form :model="form" label-width="80px" @submit.native.prevent="handleRegister">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" placeholder="请输入密码" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="form.confirmPassword" placeholder="请再次输入密码" type="password" show-password />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="所属部门">
          <el-input v-model="departmentName" placeholder="请选择部门" readonly @click.native="showDeptDialog = true" style="cursor:pointer;">
            <i slot="suffix" class="el-icon-arrow-down" style="cursor:pointer;line-height:40px;"></i>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width:100%;" @click="handleRegister">注册</el-button>
        </el-form-item>
      </el-form>
      <p class="register-hint">注册后需管理员审批通过方可登录</p>
      <p class="register-link">
        已有账号？<a href="#/login">去登录</a>
      </p>
    </div>

    <!-- Department Select Dialog -->
    <el-dialog title="选择部门" :visible.sync="showDeptDialog" width="500px">
      <el-tree
        :data="orgTree"
        :props="{ label: 'name', children: 'children' }"
        node-key="id"
        highlight-current
        @node-click="handleDeptSelect"
        style="max-height:400px;overflow-y:auto;">
      </el-tree>
      <div slot="footer" class="dialog-footer">
        <el-button @click="showDeptDialog = false">取消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '../api';
import { userApi } from '../api';

export default {
  name: 'Register',
  data() {
    return {
      form: {
        username: '',
        password: '',
        confirmPassword: '',
        nickname: '',
        departmentId: null
      },
      loading: false,
      orgTree: [],
      departmentName: '',
      showDeptDialog: false
    };
  },
  created() {
    this.loadOrgTree();
  },
  methods: {
    loadOrgTree() {
      userApi.getOrgTree().then(res => {
        this.orgTree = res.data || [];
      });
    },
    handleDeptSelect(node) {
      // 只能选择叶子节点（最末级部门）
      if (node.children && node.children.length > 0) {
        this.$message.warning('请选择最末级部门');
        return;
      }
      this.form.departmentId = node.id;
      this.departmentName = node.name;
      this.showDeptDialog = false;
    },
    handleRegister() {
      if (!this.form.username || !this.form.password) {
        this.$message.warning('请输入用户名和密码');
        return;
      }
      if (this.form.password !== this.form.confirmPassword) {
        this.$message.warning('两次密码输入不一致');
        return;
      }
      if (!this.form.nickname) {
        this.$message.warning('请输入昵称');
        return;
      }
      if (!this.form.departmentId) {
        this.$message.warning('请选择所属部门');
        return;
      }
      this.loading = true;
      // 确保 departmentId 转为字符串
      const registerData = {
        ...this.form,
        departmentId: this.form.departmentId ? String(this.form.departmentId) : null
      };
      request.post('/register', registerData).then(res => {
        this.loading = false;
        this.$message.success('注册成功，请等待管理员审批');
        this.$router.push('/login');
      }).catch(() => {
        this.loading = false;
      });
    }
  }
};
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.register-card {
  background: #fff;
  border-radius: 12px;
  padding: 40px;
  width: 450px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
}
.register-title {
  text-align: center;
  font-size: 24px;
  color: #303133;
  margin-bottom: 30px;
}
.register-hint {
  text-align: center;
  color: #E6A23C;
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
