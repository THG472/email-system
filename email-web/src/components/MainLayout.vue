<template>
  <div class="main-layout">
    <el-container style="height:100%;">
      <!-- Sidebar -->
      <el-aside width="200px" style="background:#545c64;">
        <div class="sidebar-header">
          <i class="el-icon-message" style="font-size:20px;color:#fff;"></i>
          <span>邮件系统</span>
        </div>
        <el-menu :default-active="$route.path" router background-color="#545c64"
                 text-color="#bfcbd9" active-text-color="#409EFF" style="border-right:none;">
          <el-menu-item index="/main/outbox">
            <i class="el-icon-s-promotion"></i>
            <span slot="title">发件箱</span>
          </el-menu-item>
          <el-menu-item index="/main/inbox">
            <i class="el-icon-message-solid"></i>
            <span slot="title">收件箱</span>
          </el-menu-item>
          <el-menu-item index="/main/trash">
            <i class="el-icon-delete-solid"></i>
            <span slot="title">回收箱</span>
          </el-menu-item>
          <el-menu-item index="/main/groups">
            <i class="el-icon-user-solid"></i>
            <span slot="title">群组</span>
          </el-menu-item>
          <el-menu-item v-if="user.role === 1" index="/main/users">
            <i class="el-icon-s-custom"></i>
            <span slot="title">用户管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- Main -->
      <el-container>
        <el-header style="background:#fff;border-bottom:1px solid #e4e7ed;display:flex;align-items:center;justify-content:space-between;padding:0 20px;">
          <h3 style="margin:0;">{{ $route.name === 'Outbox' ? '发件箱' : $route.name === 'Inbox' ? '收件箱' : $route.name === 'Trash' ? '回收箱' : $route.name === 'Groups' ? '群组' : '用户管理' }}</h3>
          <div>
            <span style="margin-right:15px;color:#606266;"><i class="el-icon-user"></i> {{ user.nickname || user.username }}</span>
            <el-button size="small" @click="handleLogout">退出</el-button>
          </div>
        </el-header>
        <el-main style="background:#f5f7fa;">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'MainLayout',
  computed: {
    user() {
      return this.$store.getters.user || {};
    }
  },
  methods: {
    handleLogout() {
      this.$store.dispatch('logout');
      this.$router.push('/login');
    }
  }
};
</script>

<style scoped>
.main-layout {
  height: 100%;
}
.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
}
</style>
