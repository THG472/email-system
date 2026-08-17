<template>
  <div>
    <div style="margin-bottom:15px;">
      <el-button type="primary" icon="el-icon-plus" @click="openCreateDialog">新建群组</el-button>
    </div>

    <el-table :data="groupList" style="width:100%" v-loading="loading">
      <el-table-column label="群组名称" min-width="180">
        <template slot-scope="scope">{{ scope.row.name }}</template>
      </el-table-column>
      <el-table-column label="描述" min-width="250">
        <template slot-scope="scope">{{ scope.row.description || '-' }}</template>
      </el-table-column>
      <el-table-column label="成员数" width="100" align="center">
        <template slot-scope="scope">{{ scope.row.memberCount || 0 }}</template>
      </el-table-column>
      <el-table-column label="创建时间" width="180">
        <template slot-scope="scope">{{ scope.row.createTime }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200" align="center">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-view"
                     @click="viewMembers(scope.row)">查看成员</el-button>
          <el-button size="mini" type="text" icon="el-icon-edit"
                     @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" style="color:#F56C6C;"
                     @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Create/Edit Dialog -->
    <el-dialog :title="isEdit ? '编辑群组' : '新建群组'" :visible.sync="showGroupDialog" width="600px">
      <el-form :model="groupForm" label-width="80px">
        <el-form-item label="群组名称">
          <el-input v-model="groupForm.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="groupForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="成员">
          <el-select v-model="groupForm.memberIds" multiple placeholder="选择成员"
                     style="width:100%;" filterable>
            <el-option v-for="u in allUsers" :key="u.id"
                       :label="`${u.nickname || u.username} (${u.departmentName || '无部门'})`"
                       :value="u.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="showGroupDialog = false">取消</el-button>
        <el-button type="primary" @click="submitGroup">{{ isEdit ? '保存' : '创建' }}</el-button>
      </span>
    </el-dialog>

    <!-- Members Dialog -->
    <el-dialog title="群组成员" :visible.sync="showMembersDialog" width="500px">
      <el-table :data="members" style="width:100%">
        <el-table-column label="姓名" prop="userName" />
        <el-table-column label="部门" prop="departmentName" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import { groupApi, userApi } from '../api';

export default {
  name: 'Groups',
  data() {
    return {
      groupList: [],
      loading: false,
      showGroupDialog: false,
      showMembersDialog: false,
      isEdit: false,
      groupForm: { id: null, name: '', description: '', memberIds: [] },
      allUsers: [],
      members: []
    };
  },
  computed: { user() { return this.$store.getters.user || {}; } },
  created() { this.loadGroups(); this.loadUsers(); },
  methods: {
    loadGroups() {
      this.loading = true;
      groupApi.getUserGroups(this.user.id).then(res => {
        this.loading = false;
        this.groupList = res.data;
      }).catch(() => { this.loading = false; });
    },
    loadUsers() { userApi.getAllUsers().then(res => { this.allUsers = res.data; }); },
    openCreateDialog() {
      this.isEdit = false;
      this.groupForm = { id: null, name: '', description: '', memberIds: [] };
      this.showGroupDialog = true;
    },
    openEditDialog(row) {
      this.isEdit = true;
      groupApi.getGroupMembers(row.id).then(res => {
        this.groupForm = {
          groupId: row.id,
          name: row.name,
          description: row.description || '',
          memberIds: res.data.map(m => m.userId)
        };
        this.showGroupDialog = true;
      });
    },
    submitGroup() {
      if (!this.groupForm.name) { this.$message.warning('请输入群组名称'); return; }
      const data = { ...this.groupForm, createUserId: this.user.id };
      const api = this.isEdit ? 'updateGroup' : 'createGroup';
      groupApi[api](data).then(() => {
        this.$message.success(this.isEdit ? '编辑成功' : '创建成功');
        this.showGroupDialog = false;
        this.loadGroups();
      });
    },
    handleDelete(row) {
      this.$confirm('确定删除此群组吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消' })
        .then(() => {
          groupApi.deleteGroup(row.id).then(() => {
            this.$message.success('已删除');
            this.loadGroups();
          });
        });
    },
    viewMembers(row) {
      groupApi.getGroupMembers(row.id).then(res => {
        this.members = res.data;
        this.showMembersDialog = true;
      });
    }
  }
};
</script>
