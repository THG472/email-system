import Vue from 'vue';
import VueRouter from 'vue-router';

Vue.use(VueRouter);

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/main',
    name: 'Main',
    component: () => import('../components/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: 'outbox', name: 'Outbox', component: () => import('../views/Outbox.vue') },
      { path: 'inbox', name: 'Inbox', component: () => import('../views/Inbox.vue') },
      { path: 'trash', name: 'Trash', component: () => import('../views/Trash.vue') },
      { path: 'groups', name: 'Groups', component: () => import('../views/Groups.vue') },
      { path: 'users', name: 'UserManagement', component: () => import('../views/UserManagement.vue'), meta: { requiresAdmin: true } }
    ]
  }
];

const router = new VueRouter({
  mode: 'hash',
  routes
});

router.beforeEach((to, from, next) => {
  if (to.meta.requiresAuth) {
    const user = sessionStorage.getItem('emailUser');
    if (!user) {
      next('/login');
    } else if (to.meta.requiresAdmin) {
      const u = JSON.parse(user);
      if (u.role !== 1) {
        alert('仅管理员可访问');
        next('/main/outbox');
      } else {
        next();
      }
    } else {
      next();
    }
  } else {
    next();
  }
});

export default router;
