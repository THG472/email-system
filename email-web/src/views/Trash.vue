<template>
  <div>
    <div style="margin-bottom:15px;">
      <el-button icon="el-icon-refresh" @click="loadTrash">刷新</el-button>
    </div>

    <el-table :data="trashList" style="width:100%" v-loading="loading">
      <el-table-column label="类型" width="80" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.type === 'outbox' ? 'primary' : 'success'" size="mini">
            {{ scope.row.type === 'outbox' ? '发件箱' : '收件箱' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发件人" width="120">
        <template slot-scope="scope">{{ scope.row.senderName }}</template>
      </el-table-column>
      <el-table-column label="主题" min-width="250">
        <template slot-scope="scope">{{ scope.row.subject }}</template>
      </el-table-column>
      <el-table-column label="删除时间" width="180">
        <template slot-scope="scope">{{ scope.row.createTime }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="center">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-refresh-left"
                     @click="handleRestore(scope.row)">还原</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" style="color:#F56C6C;"
                     @click="handlePermanentDelete(scope.row)">彻底删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import { emailApi } from '../api';

export default {
  name: 'Trash',
  data() {
    return {
      trashList: [],
      loading: false
    };
  },
  computed: { user() { return this.$store.getters.user || {}; } },
  created() { this.loadTrash(); },
  methods: {
    loadTrash() {
      this.loading = true;
      // 加载发件箱和收件箱的回收箱邮件
      Promise.all([
        emailApi.getOutbox(this.user.id, 1),
        emailApi.getInbox(this.user.id, 1)
      ]).then(([outRes, inRes]) => {
        this.loading = false;
        const out = (outRes.data || []).map(e => ({ ...e, type: 'outbox' }));
        const inbox = (inRes.data || []).map(e => ({ ...e, type: 'inbox' }));
        this.trashList = [...out, ...inbox];
      }).catch(() => { this.loading = false; });
    },
    handleRestore(row) {
      const api = row.type === 'outbox' ? 'restoreFromSenderTrash' : 'restoreFromRecipientTrash';
      emailApi[api](row.id, this.user.id).then(() => {
        this.$message.success('已还原');
        this.loadTrash();
      });
    },
    handlePermanentDelete(row) {
      this.$confirm('确定彻底删除此邮件吗？此操作不可恢复！', '警告', { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' })
        .then(() => {
          const api = row.type === 'outbox' ? 'permanentlyDeleteSender' : 'permanentlyDeleteRecipient';
          emailApi[api](row.id, this.user.id).then(() => {
            this.$message.success('已彻底删除');
            this.loadTrash();
          }).catch(err => {
            this.$message.error('删除失败：' + (err.message || '未知错误'));
          });
        });
    }
  }
};
</script>
