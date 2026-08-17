<template>
  <div>
    <div style="margin-bottom:15px;">
      <el-button icon="el-icon-refresh" @click="loadInbox">刷新</el-button>
    </div>

    <el-table :data="inboxList" style="width:100%" v-loading="loading" @row-dblclick="viewMail">
      <el-table-column label="状态" width="60" align="center">
        <template slot-scope="scope">
          <el-tag v-if="!scope.row.isRead" size="mini" type="warning">未读</el-tag>
          <el-tag v-else size="mini" type="info">已读</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发件人" width="120">
        <template slot-scope="scope">{{ scope.row.senderName }}</template>
      </el-table-column>
      <el-table-column label="主题" min-width="280">
        <template slot-scope="scope">
          <span class="mail-subject" @click="viewMail(scope.row)">{{ scope.row.subject }}</span>
        </template>
      </el-table-column>
      <el-table-column label="发送时间" width="180">
        <template slot-scope="scope">{{ scope.row.createTime }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="center">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-share"
                     @click="forwardMail(scope.row)">转发</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete"
                     @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Mail Detail -->
    <el-dialog :title="detailMail ? detailMail.subject : ''" :visible.sync="showDetailDialog" width="900px">
      <div v-if="detailMail" class="mail-detail">
        <!-- Mail Header Info -->
        <div class="mail-header">
          <div class="mail-info-row">
            <span class="mail-info-label">发件人：</span>
            <span class="mail-info-value">{{ detailMail.senderName }}</span>
          </div>
          <div class="mail-info-row">
            <span class="mail-info-label">时  间：</span>
            <span class="mail-info-value">{{ detailMail.createTime }}</span>
          </div>
          <div class="mail-info-row">
            <span class="mail-info-label">主  题：</span>
            <span class="mail-info-value">{{ detailMail.subject }}</span>
          </div>
        </div>
        
        <!-- Mail Content -->
        <div class="mail-content">
          <div v-html="detailMail.content" class="ql-editor"></div>
        </div>
        
        <!-- Attachments -->
        <div v-if="detailMail.attachmentList && detailMail.attachmentList.length > 0" class="mail-attachments">
          <h4 class="attachments-title">附件 ({{ detailMail.attachmentList.length }})</h4>
          <div v-for="(file, index) in detailMail.attachmentList" :key="index"
               class="attachment-item">
            <i class="el-icon-document attachment-icon"></i>
            <span class="attachment-name">{{ file.name }}</span>
            <el-button size="mini" type="primary" icon="el-icon-download"
                       @click="downloadAttachment(file.path)">下载</el-button>
          </div>
        </div>
        
        <!-- Actions -->
        <div style="margin-top:20px;text-align:right;">
          <el-button size="small" icon="el-icon-share" @click="openForwardDialog">转发</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- Forward Dialog -->
    <el-dialog title="转发邮件" :visible.sync="showForwardDialog" width="900px">
      <el-form :model="forwardForm" label-width="80px">
        <el-form-item label="收件人">
          <div style="display:flex;gap:10px;align-items:center;">
            <el-input v-model="forwardRecipientText" readonly placeholder="请选择收件人" 
                      style="flex:1;" @click.native="openForwardRecipientDialog">
              <i slot="suffix" class="el-icon-arrow-down" style="cursor:pointer;line-height:40px;"></i>
            </el-input>
            <el-button type="text" @click="openForwardRecipientDialog">选择</el-button>
          </div>
          <div v-if="forwardForm.recipientIds.length > 0" style="margin-top:8px;">
            <el-tag v-for="uid in forwardForm.recipientIds" :key="uid" size="small" closable
                    @close="removeForwardRecipient(uid)" style="margin-right:5px;margin-bottom:5px;">
              {{ getForwardUserName(uid) }}
            </el-tag>
          </div>
        </el-form-item>
        <el-form-item label="主题">
          <el-input v-model="forwardForm.subject" />
        </el-form-item>
        <el-form-item label="内容">
          <div style="border:1px solid #dcdfe6;border-radius:4px;">
            <Toolbar
              style="border-bottom:1px solid #dcdfe6;"
              :editor="forwardEditor"
              :defaultConfig="forwardToolbarConfig"
              mode="default" />
            <Editor
              style="height:300px;overflow-y:hidden;"
              v-model="forwardForm.content"
              :defaultConfig="forwardEditorConfig"
              mode="default"
              @onCreated="onForwardEditorCreated" />
          </div>
        </el-form-item>
        <el-form-item label="附件">
          <div>
            <!-- 上传按钮 -->
            <el-upload
              :action="''"
              :http-request="handleForwardUpload"
              :show-file-list="false"
              multiple>
              <el-button size="small" type="primary" icon="el-icon-upload">上传附件</el-button>
            </el-upload>
            
            <!-- 附件列表 -->
            <div style="margin-top:10px;">
              <div v-if="forwardAttachments.length > 0">
                <div v-for="(file, index) in forwardAttachments" :key="index" 
                     style="display:flex;align-items:center;margin-bottom:5px;">
                  <i class="el-icon-document" style="margin-right:5px;color:#409EFF;"></i>
                  <span style="flex:1;">{{ file.name }}</span>
                  <el-button size="mini" type="text" icon="el-icon-delete" style="color:#F56C6C;"
                             @click="removeForwardAttachment(index)"></el-button>
                </div>
              </div>
              <el-tag v-else type="info" size="small">无附件</el-tag>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="showForwardDialog = false">取消</el-button>
        <el-button type="primary" @click="submitForward">发送</el-button>
      </span>
    </el-dialog>

    <!-- Forward Recipient Select Dialog -->
    <el-dialog title="选择收件人" :visible.sync="showForwardRecipientDialog" width="700px">
      <el-input v-model="forwardRecipientSearch" placeholder="搜索用户" prefix-icon="el-icon-search" 
                style="margin-bottom:15px;" clearable />
      <div style="max-height:400px;overflow-y:auto;">
        <el-checkbox-group v-model="tempForwardRecipients">
          <el-checkbox v-for="u in filteredForwardUsers" :key="u.id" :label="u.id" 
                       style="display:block;margin:10px 0;">
            {{ u.nickname || u.username }} ({{ u.departmentName || '无部门' }})
          </el-checkbox>
        </el-checkbox-group>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="showForwardRecipientDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmForwardRecipient">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { emailApi, userApi, fileApi } from '../api';
import { Editor, Toolbar } from '@wangeditor/editor-for-vue';
import '@wangeditor/editor/dist/css/style.css';

export default {
  name: 'Inbox',
  components: { Editor, Toolbar },
  data() {
    return {
      inboxList: [],
      loading: false,
      showDetailDialog: false,
      showForwardDialog: false,
      detailMail: null,
      allUsers: [],
      forwardForm: { recipientIds: [], subject: '', content: '', attachments: '' },
      forwardEditor: null,
      forwardToolbarConfig: {
        toolbarKeys: [
          'bold', 'italic', 'underline', 'through', '|',
          'fontFamily', 'fontSize', '|',
          'color', 'bgColor', '|',
          'headerSelect', '|',
          'bulletedList', 'numberedList', 'todo', '|',
          'justifyLeft', 'justifyCenter', 'justifyRight', 'justifyJustify', '|',
          'indent', 'delIndent', '|',
          'blockquote', 'code', '|',
          'insertLink', 'insertImage', 'insertVideo', '|',
          'insertTable', '|',
          'undo', 'redo', '|',
          'fullScreen'
        ]
      },
      forwardEditorConfig: {
        placeholder: '请输入转发内容...',
        MENU_CONF: {}
      },
      forwardAttachments: [],
      showForwardRecipientDialog: false,
      forwardRecipientSearch: '',
      tempForwardRecipients: [],
      forwardRecipientText: ''
    };
  },
  computed: {
    user() { return this.$store.getters.user || {}; },
    filteredForwardUsers() {
      if (!this.forwardRecipientSearch) {
        return this.allUsers;
      }
      const text = this.forwardRecipientSearch.toLowerCase();
      return this.allUsers.filter(u => 
        (u.nickname && u.nickname.toLowerCase().includes(text)) ||
        u.username.toLowerCase().includes(text) ||
        (u.departmentName && u.departmentName.toLowerCase().includes(text))
      );
    }
  },
  beforeDestroy() {
    const editor = this.forwardEditor;
    if (editor == null) return;
    editor.destroy();
  },
  created() {
    this.loadInbox();
    this.loadUsers();
  },
  methods: {
    loadInbox() {
      this.loading = true;
      emailApi.getInbox(this.user.id, 0).then(res => {
        this.loading = false;
        this.inboxList = res.data;
      }).catch(() => { this.loading = false; });
    },
    loadUsers() { userApi.getAllUsers().then(res => { this.allUsers = res.data; }); },
    viewMail(row) {
      // 解析附件
      if (row.attachments) {
        try {
          row.attachmentList = JSON.parse(row.attachments);
        } catch (e) {
          row.attachmentList = [];
        }
      } else {
        row.attachmentList = [];
      }
      this.detailMail = row;
      this.showDetailDialog = true;
      // 标记已读
      if (!row.isRead) {
        emailApi.markAsRead(row.id, this.user.id);
        row.isRead = 1;
      }
    },
    openForwardDialog() {
      // 复制原邮件的附件
      if (this.detailMail.attachmentList && this.detailMail.attachmentList.length > 0) {
        this.forwardAttachments = [...this.detailMail.attachmentList];
        this.forwardForm.attachments = JSON.stringify(this.forwardAttachments);
      } else {
        this.forwardAttachments = [];
        this.forwardForm.attachments = '';
      }
      
      // 设置转发内容和主题
      this.forwardForm = {
        recipientIds: [],
        subject: '转发：' + this.detailMail.subject,
        content: '<br><br>---------- 原始邮件 ----------<br>' + (this.detailMail.content || ''),
        attachments: this.forwardForm.attachments
      };
      
      this.forwardRecipientText = '';
      this.tempForwardRecipients = [];
      this.showForwardDialog = true;
    },
    onForwardEditorCreated(editor) {
      this.forwardEditor = Object.seal(editor);
    },
    openForwardRecipientDialog() {
      this.tempForwardRecipients = [...this.forwardForm.recipientIds];
      this.forwardRecipientSearch = '';
      this.showForwardRecipientDialog = true;
    },
    confirmForwardRecipient() {
      if (this.tempForwardRecipients.length === 0) {
        this.$message.warning('请选择至少一个收件人');
        return;
      }
      this.forwardForm.recipientIds = [...this.tempForwardRecipients];
      this.forwardRecipientText = `已选择 ${this.forwardForm.recipientIds.length} 个收件人`;
      this.showForwardRecipientDialog = false;
    },
    removeForwardRecipient(userId) {
      const index = this.forwardForm.recipientIds.indexOf(userId);
      if (index > -1) {
        this.forwardForm.recipientIds.splice(index, 1);
        if (this.forwardForm.recipientIds.length === 0) {
          this.forwardRecipientText = '';
        } else {
          this.forwardRecipientText = `已选择 ${this.forwardForm.recipientIds.length} 个收件人`;
        }
      }
    },
    getForwardUserName(userId) {
      const user = this.allUsers.find(u => u.id === userId);
      return user ? (user.nickname || user.username) : '未知用户';
    },
    handleForwardUpload(file) {
      // 上传转发邮件的附件
      fileApi.upload(file.file).then(res => {
        this.forwardAttachments.push({
          name: file.file.name,
          path: res.data,
          size: file.file.size
        });
        this.$message.success('附件上传成功');
      }).catch(() => {
        this.$message.error('附件上传失败');
      });
    },
    removeForwardAttachment(index) {
      this.$confirm('确定删除此附件吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.forwardAttachments.splice(index, 1);
        this.$message.success('已删除');
      });
    },
    forwardMail(row) {
      // 先解析附件
      if (row.attachments) {
        try {
          row.attachmentList = JSON.parse(row.attachments);
        } catch (e) {
          row.attachmentList = [];
        }
      } else {
        row.attachmentList = [];
      }
      this.detailMail = row;
      this.openForwardDialog();
    },
    submitForward() {
      if (this.forwardForm.recipientIds.length === 0) {
        this.$message.warning('请选择收件人');
        return;
      }
      const data = {
        originalEmailId: this.detailMail.id,
        senderId: this.user.id,
        subject: this.forwardForm.subject,
        content: this.forwardForm.content,
        attachments: this.forwardForm.attachments,
        recipientIds: this.forwardForm.recipientIds
      };
      emailApi.forwardEmail(data).then(() => {
        this.$message.success('转发成功');
        this.showForwardDialog = false;
        this.showDetailDialog = false;
        this.loadInbox();
      });
    },
    handleDelete(row) {
      this.$confirm('确定删除此邮件吗？删除后将移入回收箱。', '提示', { confirmButtonText: '确定', cancelButtonText: '取消' })
        .then(() => {
          emailApi.moveToRecipientTrash(row.id, this.user.id).then(() => {
            this.$message.success('已移入回收箱');
            this.loadInbox();
          });
        });
    },
    downloadAttachment(path) {
      window.open(`/email-system/api/file/download?path=${encodeURIComponent(path)}`, '_blank');
    }
  }
};
</script>

<style scoped>
.mail-subject { color: #409EFF; cursor: pointer; }
.mail-subject:hover { text-decoration: underline; }

/* 邮件详情样式 */
.mail-detail {
  padding: 0;
}

.mail-header {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 20px;
}

.mail-info-row {
  margin-bottom: 12px;
  line-height: 1.8;
}

.mail-info-row:last-child {
  margin-bottom: 0;
}

.mail-info-label {
  color: #909399;
  font-weight: 500;
  display: inline-block;
  width: 80px;
}

.mail-info-value {
  color: #303133;
}

.mail-content {
  min-height: 200px;
  padding: 20px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 20px;
}

.mail-content ::v-deep .ql-editor {
  padding: 0;
  font-size: 14px;
  line-height: 1.8;
}

.mail-attachments {
  background: #f5f7fa;
  padding: 15px 20px;
  border-radius: 4px;
}

.attachments-title {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.attachment-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  margin-bottom: 8px;
  background: #fff;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
}

.attachment-item:last-child {
  margin-bottom: 0;
}

.attachment-icon {
  margin-right: 10px;
  font-size: 18px;
  color: #409EFF;
}

.attachment-name {
  flex: 1;
  color: #606266;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
