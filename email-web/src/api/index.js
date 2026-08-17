import axios from 'axios';
import { Message } from 'element-ui';

const request = axios.create({
  baseURL: '/email-system/api',
  timeout: 30000
});

request.interceptors.response.use(
  response => {
    const res = response.data;
    if (res.code !== 200) {
      Message.error(res.msg || '请求失败');
      return Promise.reject(new Error(res.msg || '请求失败'));
    }
    return res;
  },
  error => {
    Message.error('网络异常，请稍后重试');
    return Promise.reject(error);
  }
);

// User APIs
export const userApi = {
  login: (data) => request.post('/login', data),
  getOrgTree: () => request.get('/org/tree'),
  getAllUsers: () => request.get('/user/all'),
  getUnapproved: () => request.get('/user/unapproved'),
  getPending: () => request.get('/user/unapproved'),  // 别名，与 getUnapproved 相同
  getApproved: () => request.get('/user/approved'),
  approve: (userId) => request.post('/user/approve', null, { params: { userId } }),
  updateDepartment: (userId, departmentId) => request.post('/user/updateDepartment', null, { params: { userId, departmentId } }),
  resetPassword: (userId, newPassword) => request.post('/user/resetPassword', null, { params: { userId, newPassword } }),
  setRole: (userId, role) => request.post('/user/setRole', null, { params: { userId, role } }),
  deleteUser: (userId) => request.post('/user/delete', null, { params: { userId } })
};

// Email APIs
export const emailApi = {
  sendEmail: (data) => request.post('/email/send', data),
  getOutbox: (userId, status = 0) => request.get('/email/outbox', { params: { userId, status } }),
  getInbox: (userId, status = 0) => request.get('/email/inbox', { params: { userId, status } }),
  getEmailDetail: (emailId) => request.get('/email/detail', { params: { emailId } }),
  markAsRead: (emailId, recipientId) => request.post('/email/markRead', null, { params: { emailId, recipientId } }),
  moveToSenderTrash: (emailId, senderId) => request.post('/email/moveToSenderTrash', null, { params: { emailId, senderId } }),
  moveToRecipientTrash: (emailId, recipientId) => request.post('/email/moveToRecipientTrash', null, { params: { emailId, recipientId } }),
  restoreFromSenderTrash: (emailId, senderId) => request.post('/email/restoreFromSenderTrash', null, { params: { emailId, senderId } }),
  restoreFromRecipientTrash: (emailId, recipientId) => request.post('/email/restoreFromRecipientTrash', null, { params: { emailId, recipientId } }),
  permanentlyDeleteSender: (emailId, senderId) => request.post('/email/permanentlyDeleteSender', null, { params: { emailId, senderId } }),
  permanentlyDeleteRecipient: (emailId, recipientId) => request.post('/email/permanentlyDeleteRecipient', null, { params: { emailId, recipientId } }),
  forwardEmail: (data) => request.post('/email/forward', data)
};

// Group APIs
export const groupApi = {
  getUserGroups: (userId) => request.get('/group/list', { params: { userId } }),
  createGroup: (data) => request.post('/group/create', data),
  updateGroup: (data) => request.post('/group/update', data),
  getGroupMembers: (groupId) => request.get('/group/members', { params: { groupId } }),
  deleteGroup: (groupId) => request.post('/group/delete', null, { params: { groupId } })
};

// File APIs
export const fileApi = {
  upload: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return request.post('/file/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
  },
  download: (path) => {
    window.open(`/email-system/api/file/download?path=${encodeURIComponent(path)}`, '_blank');
  }
};

export default request;
