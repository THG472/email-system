<template>
  <div>
    <!-- Toolbar -->
    <div style="margin-bottom:15px;">
      <el-button type="primary" icon="el-icon-edit" @click="showComposeDialog = true">写邮件</el-button>
      <el-button icon="el-icon-refresh" @click="loadOutbox">刷新</el-button>
    </div>

    <!-- Outbox Table -->
    <el-table :data="outboxList" style="width:100%" v-loading="loading">
      <el-table-column label="主题" min-width="250">
        <template slot-scope="scope">
          <span class="mail-subject" @click="viewMail(scope.row)">
            <i v-if="scope.row.attachments" class="el-icon-paperclip" style="margin-right:5px;color:#409EFF;"></i>
            {{ scope.row.subject }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="收件人" width="200">
        <template slot-scope="scope">{{ scope.row.recipientNames }}</template>
      </el-table-column>
      <el-table-column label="发送时间" width="180">
        <template slot-scope="scope">{{ scope.row.createTime }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-delete"
                     @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- Compose Dialog with Org Tree -->
    <el-dialog title="写邮件" :visible.sync="showComposeDialog" width="900px" top="5vh">
      <el-form :model="composeForm" label-width="80px">
        <el-form-item label="收件人">
          <div style="display:flex;gap:10px;align-items:center;">
            <el-input v-model="recipientDisplayText" readonly placeholder="请选择收件人" 
                      style="flex:1;" @click.native="openRecipientDialog">
              <i slot="suffix" class="el-icon-arrow-down" style="cursor:pointer;line-height:40px;"></i>
            </el-input>
            <el-button type="text" @click="openRecipientDialog">选择</el-button>
          </div>
          <div v-if="composeForm.selectedUsers.length > 0" style="margin-top:8px;">
            <el-tag v-for="uid in composeForm.selectedUsers" :key="uid" size="small" closable
                    @close="removeRecipient(uid)" style="margin-right:5px;margin-bottom:5px;">
              {{ getUserName(uid) }}
            </el-tag>
          </div>
          <div v-else-if="composeForm.selectedGroup" style="margin-top:8px;">
            <el-tag type="success" size="small">
              群组：{{ getGroupName(composeForm.selectedGroup) }}
            </el-tag>
          </div>
        </el-form-item>
        <el-form-item label="主题">
          <el-input v-model="composeForm.subject" />
        </el-form-item>
        <el-form-item label="内容">
          <div style="border:1px solid #dcdfe6;border-radius:4px;">
            <Toolbar
              style="border-bottom:1px solid #dcdfe6;"
              :editor="editor"
              :defaultConfig="toolbarConfig"
              mode="default" />
            <Editor
              style="height:400px;overflow-y:hidden;"
              v-model="composeForm.content"
              :defaultConfig="editorConfig"
              mode="default"
              @onCreated="onEditorCreated" />
          </div>
        </el-form-item>
        <el-form-item label="附件">
          <div>
            <el-upload
              :action="''"
              :http-request="handleUpload"
              :show-file-list="false"
              multiple>
              <el-button size="small" type="primary" icon="el-icon-upload">上传附件</el-button>
            </el-upload>
            <div style="margin-top:10px;">
              <div v-for="(file, index) in composeForm.attachments" :key="index" 
                   style="display:flex;align-items:center;margin-bottom:5px;">
                <el-tag size="small" style="flex:1;">{{ file.name }}</el-tag>
                <el-button size="mini" type="text" icon="el-icon-delete" style="color:#F56C6C;"
                           @click="removeAttachment(index)"></el-button>
              </div>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="showComposeDialog = false">取消</el-button>
        <el-button type="primary" @click="sendMail(0)">发送</el-button>
      </span>
    </el-dialog>

    <!-- Recipient Select Dialog -->
    <el-dialog title="选择收件人" :visible.sync="showRecipientDialog" width="700px">
      <el-tabs v-model="recipientTab">
        <el-tab-pane label="按用户选择" name="user">
          <el-input v-model="userSearchText" placeholder="搜索用户" prefix-icon="el-icon-search" 
                    style="margin-bottom:15px;" clearable />
          <div style="max-height:400px;overflow-y:auto;">
            <el-checkbox-group v-model="tempSelectedUsers">
              <el-checkbox v-for="u in filteredUsers" :key="u.id" :label="u.id" 
                           style="display:block;margin:10px 0;">
                {{ u.nickname || u.username }} ({{ u.departmentName || '无部门' }})
              </el-checkbox>
            </el-checkbox-group>
          </div>
        </el-tab-pane>
        <el-tab-pane label="按群组选择" name="group">
          <el-radio-group v-model="tempSelectedGroup" style="width:100%;">
            <el-radio v-for="g in myGroups" :key="g.id" :label="g.id" 
                      style="display:block;margin:10px 0;">
              {{ g.name }}
            </el-radio>
          </el-radio-group>
        </el-tab-pane>
      </el-tabs>
      <div slot="footer" class="dialog-footer">
        <el-button @click="showRecipientDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmRecipient">确定</el-button>
      </div>
    </el-dialog>

    <!-- Mail Detail Dialog -->
    <el-dialog :title="detailMail ? detailMail.subject : ''" :visible.sync="showDetailDialog" width="900px">
      <div v-if="detailMail" class="mail-detail">
        <!-- Mail Header Info -->
        <div class="mail-header">
          <div class="mail-info-row">
            <span class="mail-info-label">发件人：</span>
            <span class="mail-info-value">{{ detailMail.senderName || detailMail.senderNickname || '未知' }}</span>
          </div>
          <div class="mail-info-row">
            <span class="mail-info-label">收件人：</span>
            <span class="mail-info-value">{{ detailMail.recipientNames }}</span>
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
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { emailApi, groupApi, userApi, fileApi } from '../api';
import { Editor, Toolbar } from '@wangeditor/editor-for-vue';
import '@wangeditor/editor/dist/css/style.css';

export default {
  name: 'Outbox',
  components: { Editor, Toolbar },
  data() {
    return {
      outboxList: [],
      loading: false,
      showComposeDialog: false,
      showDetailDialog: false,
      showRecipientDialog: false,
      recipientTab: 'user',
      userSearchText: '',
      tempSelectedUsers: [],
      tempSelectedGroup: null,
      detailMail: null,
      composeForm: {
        selectedUsers: [],
        selectedGroup: null,
        subject: '',
        content: '',
        attachments: []
      },
      allUsers: [],
      myGroups: [],
      orgTree: [],
      editor: null,
      toolbarConfig: {
        toolbarKeys: [
          'bold',
          'italic',
          'underline',
          'through',
          '|',
          'fontFamily',
          'fontSize',
          '|',
          'color',
          'bgColor',
          '|',
          'headerSelect',
          '|',
          'bulletedList',
          'numberedList',
          'todo',
          '|',
          'justifyLeft',
          'justifyCenter',
          'justifyRight',
          'justifyJustify',
          '|',
          'indent',
          'delIndent',
          '|',
          'blockquote',
          'code',
          '|',
          'insertLink',
          'insertImage',
          'insertVideo',
          '|',
          'insertTable',
          '|',
          'undo',
          'redo',
          '|',
          'fullScreen'
        ]
      },
      editorConfig: {
        placeholder: '请输入邮件内容...',
        MENU_CONF: {
          uploadImage: {
            server: '/email-system/api/file/upload',
            fieldName: 'file',
            maxFileSize: 50 * 1024 * 1024, // 50MB
            maxNumberOfFiles: 10,
            allowedFileTypes: ['image/*'],
            customInsert(res, insertFn) {
              console.log('图片上传结果:', res);
              if (res.code === 200) {
                // 使用下载接口获取图片
                const url = window.location.origin + '/email-system/api/file/download?path=' + res.data;
                insertFn(url, '', url);
              } else {
                alert(res.msg || '图片上传失败');
              }
            },
            onError(file, err, res) {
              console.error('图片上传错误:', err, res);
              alert('图片上传失败：' + (err.message || '未知错误'));
            }
          }
        }
      }
    };
  },
  computed: {
    user() { return this.$store.getters.user || {}; },
    recipientDisplayText() {
      if (this.composeForm.selectedGroup) {
        return `群组：${this.getGroupName(this.composeForm.selectedGroup)}`;
      }
      if (this.composeForm.selectedUsers.length > 0) {
        return `已选择 ${this.composeForm.selectedUsers.length} 个收件人`;
      }
      return '';
    },
    filteredUsers() {
      if (!this.userSearchText) {
        return this.allUsers;
      }
      const text = this.userSearchText.toLowerCase();
      return this.allUsers.filter(u => 
        (u.nickname && u.nickname.toLowerCase().includes(text)) ||
        u.username.toLowerCase().includes(text) ||
        (u.departmentName && u.departmentName.toLowerCase().includes(text))
      );
    }
  },
  beforeDestroy() {
    const editor = this.editor;
    if (editor == null) return;
    editor.destroy();
  },
  created() {
    this.loadOutbox();
    this.loadUsersAndGroups();
  },
  methods: {
    onEditorCreated(editor) {
      this.editor = Object.seal(editor);
    },
    loadOutbox() {
      this.loading = true;
      emailApi.getOutbox(this.user.id, 0).then(res => {
        this.loading = false;
        this.outboxList = res.data;
      }).catch(() => { this.loading = false; });
    },
    loadUsersAndGroups() {
      userApi.getAllUsers().then(res => { this.allUsers = res.data; });
      groupApi.getUserGroups(this.user.id).then(res => { this.myGroups = res.data; });
      userApi.getOrgTree().then(res => { this.orgTree = res.data || []; });
    },
    sendMail(isDraft) {
      if (!this.composeForm.subject) {
        this.$message.warning('请输入邮件主题');
        return;
      }
      if (this.composeForm.selectedUsers.length === 0 && !this.composeForm.selectedGroup && isDraft === 0) {
        this.$message.warning('请选择收件人');
        return;
      }
      const data = {
        senderId: this.user.id,
        subject: this.composeForm.subject,
        content: this.composeForm.content,
        attachments: JSON.stringify(this.composeForm.attachments.map(a => ({ name: a.name, path: a.path }))),
        recipientIds: this.composeForm.selectedUsers,
        groupId: this.composeForm.selectedGroup,
        isDraft: isDraft
      };
      emailApi.sendEmail(data).then(() => {
        this.$message.success(isDraft ? '草稿已保存' : '邮件已发送');
        this.showComposeDialog = false;
        this.resetComposeForm();
        this.loadOutbox();
      }).catch(() => {});
    },
    resetComposeForm() {
      this.composeForm = { selectedUsers: [], selectedGroup: null, subject: '', content: '', attachments: [] };
    },
    handleUpload({ file }) {
      fileApi.upload(file).then(res => {
        this.composeForm.attachments.push({
          name: file.name,
          path: res.data
        });
        this.$message.success('附件上传成功');
      }).catch(() => {
        this.$message.error('附件上传失败');
      });
    },
    removeAttachment(index) {
      this.composeForm.attachments.splice(index, 1);
    },
    downloadAttachment(path) {
      fileApi.download(path);
    },
    confirmRecipient() {
      if (this.recipientTab === 'group') {
        // 选择了群组
        if (!this.tempSelectedGroup) {
          this.$message.warning('请选择一个群组');
          return;
        }
        this.composeForm.selectedGroup = this.tempSelectedGroup;
        this.composeForm.selectedUsers = [];
      } else {
        // 选择了用户
        if (this.tempSelectedUsers.length === 0) {
          this.$message.warning('请选择至少一个用户');
          return;
        }
        this.composeForm.selectedUsers = [...this.tempSelectedUsers];
        this.composeForm.selectedGroup = null;
      }
      this.showRecipientDialog = false;
    },
    removeRecipient(userId) {
      const index = this.composeForm.selectedUsers.indexOf(userId);
      if (index > -1) {
        this.composeForm.selectedUsers.splice(index, 1);
      }
    },
    getUserName(userId) {
      const user = this.allUsers.find(u => u.id === userId);
      return user ? (user.nickname || user.username) : '未知用户';
    },
    getGroupName(groupId) {
      const group = this.myGroups.find(g => g.id === groupId);
      return group ? group.name : '未知群组';
    },
    openComposeDialog() {
      this.showComposeDialog = true;
      this.resetComposeForm();
      this.resetTempRecipient();
    },
    openRecipientDialog() {
      // 打开选择收件人对话框时，同步当前已选的收件人到临时变量
      this.tempSelectedUsers = [...this.composeForm.selectedUsers];
      this.tempSelectedGroup = this.composeForm.selectedGroup;
      this.userSearchText = '';
      this.recipientTab = this.composeForm.selectedGroup ? 'group' : 'user';
      this.showRecipientDialog = true;
    },
    resetTempRecipient() {
      // 重置临时选择（用于写邮件对话框打开时）
      this.tempSelectedUsers = [];
      this.tempSelectedGroup = null;
      this.userSearchText = '';
      this.recipientTab = 'user';
    },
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
    },
    handleDelete(row) {
      this.$confirm('确定删除此邮件吗？删除后将移入回收箱。', '提示', { confirmButtonText: '确定', cancelButtonText: '取消' })
        .then(() => {
          emailApi.moveToSenderTrash(row.id, this.user.id).then(() => {
            this.$message.success('已移入回收箱');
            this.loadOutbox();
          });
        });
    }
  }
};
</script>

<style scoped>
.mail-subject { color: #409EFF; cursor: pointer; }
.mail-subject:hover { text-decoration: underline; }

/* wangEditor 样式 */
::v-deep .w-e-text-container {
  background: #fff;
}
::v-deep .w-e-toolbar {
  background: #fafafa;
}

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
