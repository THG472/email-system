<template>
  <div>
    <div style="margin-bottom:15px;">
      <el-button icon="el-icon-refresh" @click="loadUsers">刷新</el-button>
    </div>

    <el-table :data="userList" style="width:100%" v-loading="loading">
      <el-table-column label="用户名" width="150">
        <template slot-scope="scope">{{ scope.row.username }}</template>
      </el-table-column>
      <el-table-column label="昵称" width="120">
        <template slot-scope="scope">{{ scope.row.nickname || '-' }}</template>
      </el-table-column>
      <el-table-column label="所属部门" width="200">
        <template slot-scope="scope">{{ scope.row.departmentName || '无部门' }}</template>
      </el-table-column>
      <el-table-column label="注册时间" width="180">
        <template slot-scope="scope">{{ scope.row.createTime }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template slot-scope="scope">
          <el-button size="mini" type="success" icon="el-icon-check"
                     @click="handleApprove(scope.row)">审批通过</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import { userApi } from '../api';

export default {
  name: 'ApproveUsers',
  data() {
    return {
      userList: [],
      loading: false
    };
  },
  created() { this.loadUsers(); },
  methods: {
    loadUsers() {
      this.loading = true;
      userApi.getUnapproved().then(res => {
        this.loading = false;
        this.userList = res.data || [];
      }).catch(() => { this.loading = false; });
    },
    handleApprove(row) {
      this.$confirm(`确定通过用户 "${row.username}" 的注册申请吗？`, '审批确认', {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(() => {
        userApi.approve(row.id).then(() => {
          this.$message.success('审批成功');
          this.loadUsers();
        });
      });
    }
  }
};
</script>
