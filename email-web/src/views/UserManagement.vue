<template>
  <div class="user-management">
    <!-- Tab 切换 -->
    <el-tabs v-model="activeTab" @tab-click="handleTabChange" style="margin-bottom:20px;">
      <el-tab-pane label="已审批用户" name="approved">
        <template slot="label">
          <i class="el-icon-key"></i> 已审批用户
        </template>
      </el-tab-pane>
      <el-tab-pane label="未审批用户" name="pending">
        <template slot="label">
          <i class="el-icon-s-custom"></i> 未审批用户
        </template>
      </el-tab-pane>
    </el-tabs>

    <div style="display:flex;gap:20px;height:calc(100vh - 200px);">
      <!-- 左侧机构树 -->
      <div class="org-tree-panel">
        <h3 style="margin:0 0 15px 0;font-size:16px;color:#303133;">组织机构</h3>
        <el-tree
          :data="orgTree"
          :props="{ label: 'name', children: 'children' }"
          node-key="id"
          highlight-current
          default-expand-all
          @node-click="handleOrgSelect"
          style="flex:1;overflow-y:auto;">
        </el-tree>
      </div>

      <!-- 右侧用户列表 -->
      <div class="user-list-panel" style="flex:1;">
        <div style="margin-bottom:15px;display:flex;justify-content:space-between;align-items:center;">
          <h3 style="margin:0;font-size:16px;color:#303133;">
            {{ selectedDeptName ? selectedDeptName + ' - ' + (activeTab === 'approved' ? '已审批用户' : '未审批用户') : (activeTab === 'approved' ? '全部已审批用户' : '全部未审批用户') }}
          </h3>
          <el-button icon="el-icon-refresh" @click="loadUsers">刷新</el-button>
        </div>

        <el-table :data="userList" style="width:100%" v-loading="loading" max-height="calc(100vh - 220px)">
          <el-table-column label="用户名" width="120">
            <template slot-scope="scope">{{ scope.row.username }}</template>
          </el-table-column>
          <el-table-column label="昵称" width="120">
            <template slot-scope="scope">{{ scope.row.nickname || '-' }}</template>
          </el-table-column>
          <el-table-column label="部门" width="200">
            <template slot-scope="scope">{{ scope.row.departmentName || '无部门' }}</template>
          </el-table-column>
          <el-table-column label="角色" width="100" align="center">
            <template slot-scope="scope">
              <el-tag :type="scope.row.role === 1 ? 'danger' : 'info'" size="mini">
                {{ scope.row.role === 1 ? '管理员' : '普通用户' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" align="center">
            <template slot-scope="scope">
              <!-- 未审批用户：显示审批和拒绝按钮 -->
              <template v-if="activeTab === 'pending'">
                <el-tooltip content="通过审批" placement="top">
                  <el-button size="mini" type="text" icon="el-icon-check" 
                             @click="handleApprove(scope.row)" style="color:#67C23A;"></el-button>
                </el-tooltip>
                <el-tooltip content="拒绝审批" placement="top">
                  <el-button size="mini" type="text" icon="el-icon-close" 
                             @click="handleReject(scope.row)" style="color:#F56C6C;"></el-button>
                </el-tooltip>
              </template>
              <!-- 已审批用户：显示管理按钮 -->
              <template v-else>
                <el-tooltip content="修改部门" placement="top">
                  <el-button size="mini" type="text" icon="el-icon-edit"
                             @click="openDeptDialog(scope.row)"></el-button>
                </el-tooltip>
                <el-tooltip content="重置密码" placement="top">
                  <el-button size="mini" type="text" icon="el-icon-key"
                             @click="openPwdDialog(scope.row)"></el-button>
                </el-tooltip>
                <el-tooltip :content="scope.row.role === 1 ? '取消管理员' : '设为管理员'" placement="top">
                  <el-button size="mini" type="text" :icon="scope.row.role === 1 ? 'el-icon-trophy' : 'el-icon-trophy'"
                             @click="toggleRole(scope.row)"
                             :style="scope.row.role === 1 ? 'color:#E6A23C;' : 'color:#909399;'"></el-button>
                </el-tooltip>
                <el-tooltip content="删除" placement="top">
                  <el-button size="mini" type="text" icon="el-icon-delete" style="color:#F56C6C;"
                             @click="handleDelete(scope.row)"></el-button>
                </el-tooltip>
              </template>
            </template>
          </el-table-column>
        </el-table>
      </div>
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

    <!-- Password Dialog -->
    <el-dialog title="重置密码" :visible.sync="showPwdDialog" width="400px">
      <el-input v-model="newPassword" placeholder="请输入新密码" />
      <span slot="footer">
        <el-button @click="showPwdDialog = false">取消</el-button>
        <el-button type="primary" @click="submitPwd">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { userApi } from '../api';

export default {
  name: 'UserManagement',
  data() {
    return {
      activeTab: 'approved',  // approved: 已审批, pending: 未审批
      userList: [],
      allUsers: [],
      loading: false,
      orgTree: [],
      selectedDeptId: null,
      selectedDeptName: '',
      showDeptDialog: false,
      showPwdDialog: false,
      deptForm: { userId: null, departmentId: null },
      newPassword: '',
      targetUser: null
    };
  },
  created() { this.loadUsers(); this.loadOrgTree(); },
  methods: {
    loadUsers() {
      this.loading = true;
      // 根据 Tab 加载不同的用户
      const apiCall = this.activeTab === 'approved' ? userApi.getApproved() : userApi.getPending();
      apiCall.then(res => {
        this.loading = false;
        this.allUsers = res.data || [];
        this.filterUsersByDept();
      }).catch(() => { this.loading = false; });
    },
    handleTabChange() {
      this.selectedDeptId = null;
      this.selectedDeptName = '';
      this.loadUsers();
    },
    handleApprove(row) {
      this.$confirm('确定通过该用户的审批吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userApi.approve(row.id).then(() => {
          this.$message.success('审批通过');
          this.loadUsers();
        });
      });
    },
    handleReject(row) {
      this.$confirm('确定拒绐该用户的审批吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userApi.deleteUser(row.id).then(() => {
          this.$message.success('已拒绝');
          this.loadUsers();
        });
      });
    },
    loadOrgTree() { userApi.getOrgTree().then(res => { this.orgTree = res.data || []; }); },
    handleOrgSelect(node) {
      this.selectedDeptId = node.id;
      this.selectedDeptName = node.name;
      this.filterUsersByDept();
    },
    filterUsersByDept() {
      if (!this.selectedDeptId) {
        // 显示所有用户
        this.userList = this.allUsers;
      } else {
        // 筛选指定部门及其子部门的用户
        const deptIds = this.getDeptIdsWithChildren(this.selectedDeptId);
        this.userList = this.allUsers.filter(u => u.departmentId && deptIds.includes(u.departmentId));
      }
    },
    getDeptIdsWithChildren(deptId) {
      const ids = [deptId];
      const traverse = (nodes) => {
        for (const node of nodes) {
          if (node.id === deptId && node.children) {
            const collectIds = (children) => {
              for (const child of children) {
                ids.push(child.id);
                if (child.children) collectIds(child.children);
              }
            };
            collectIds(node.children);
            break;
          }
          if (node.children) traverse(node.children);
        }
      };
      traverse(this.orgTree);
      return ids;
    },
    openDeptDialog(row) {
      this.targetUser = row;
      this.deptForm.departmentId = row.departmentId;
      this.showDeptDialog = true;
    },
    handleDeptSelect(node) {
      // 只能选择叶子节点（最末级部门）
      if (node.children && node.children.length > 0) {
        this.$message.warning('请选择最末级部门');
        return;
      }
      this.deptForm.departmentId = node.id;
      this.submitDept();
    },
    submitDept() {
      userApi.updateDepartment(this.targetUser.id, this.deptForm.departmentId).then(() => {
        this.$message.success('修改成功');
        this.showDeptDialog = false;
        this.loadUsers();
      });
    },
    openPwdDialog(row) {
      this.targetUser = row;
      this.newPassword = '';
      this.showPwdDialog = true;
    },
    submitPwd() {
      if (!this.newPassword) { this.$message.warning('请输入新密码'); return; }
      userApi.resetPassword(this.targetUser.id, this.newPassword).then(() => {
        this.$message.success('密码已重置');
        this.showPwdDialog = false;
      });
    },
    toggleRole(row) {
      const newRole = row.role === 1 ? 0 : 1;
      this.$confirm(`确定${newRole === 1 ? '设为' : '取消'}管理员吗？`, '提示', { confirmButtonText: '确定', cancelButtonText: '取消' })
        .then(() => {
          userApi.setRole(row.id, newRole).then(() => {
            this.$message.success('操作成功');
            this.loadUsers();
          });
        });
    },
    handleDelete(row) {
      this.$confirm('确定删除此用户吗？', '警告', { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' })
        .then(() => {
          userApi.deleteUser(row.id).then(() => {
            this.$message.success('已删除');
            this.loadUsers();
          });
        });
    }
  }
};
</script>

<style scoped>
.user-management {
  padding: 10px;
}
.org-tree-panel {
  width: 280px !important;
  min-width: 280px !important;
  background: #fff;
  border: 1px solid #EBEEF5;
  border-radius: 4px;
  padding: 15px;
  overflow-y: auto;
  flex-shrink: 0;
}
.user-list-panel {
  background: #fff;
  border: 1px solid #EBEEF5;
  border-radius: 4px;
  padding: 15px;
}
</style>
