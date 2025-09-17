import * as VueRouter from "vue-router";
import { useUserStore } from "@/stores/user";
import { ElMessage } from "element-plus";
import { ref } from "vue";

const routes = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/Login.vue"),
    meta: { requiresAuth: false },
  },
  {
    path: "/",
    component: () => import("@/views/Layout.vue"),
    children: [
      {
        path: "",
        name: "Dashboard",
        component: () => import("@/views/Dashboard.vue"),
        meta: { requiresAuth: true },
      },
      {
        path: "/disabled-persons",
        name: "DisabledPersons",
        component: () => import("@/views/DisabledPersons.vue"),
        meta: { requiresAuth: true },
      },
      {
        path: "/disabled-persons/add",
        name: "AddDisabledPerson",
        component: () => import("@/views/DisabledPersonForm.vue"),
        meta: { requiresAuth: true },
      },
      {
        path: "/disabled-persons/:id",
        name: "DisabledPersonDetail",
        component: () => import("@/views/DisabledPersonDetail.vue"),
        meta: { requiresAuth: true },
      },
      {
        path: "/disabled-persons/edit/:id",
        name: "EditDisabledPerson",
        component: () => import("@/views/DisabledPersonForm.vue"),
        meta: { requiresAuth: true },
      },
      {
        path: "/service-records",
        name: "ServiceRecords",
        component: () => import("@/views/ServiceRecords.vue"),
        meta: { requiresAuth: true },
      },
      {
        path: "/service-records/add",
        name: "AddServiceRecord",
        component: () => import("@/views/ServiceRecordForm.vue"),
        meta: { requiresAuth: true },
      },
      {
        path: "/service-records/:id",
        name: "ServiceRecordDetail",
        component: () => import("@/views/ServiceRecordDetail.vue"),
        meta: { requiresAuth: true },
      },
      {
        path: "/service-records/edit/:id",
        name: "EditServiceRecord",
        component: () => import("@/views/ServiceRecordForm.vue"),
        meta: { requiresAuth: true },
      },
      {
        path: "/users",
        name: "Users",
        component: () => import("@/views/Users.vue"),
        // meta: { requiresAuth: true, requiresAdmin: true },
        meta: { requiresAuth: true },
      },
      {
        path: "/users/add",
        name: "AddUser",
        component: () => import("@/views/UserForm.vue"),
        meta: { requiresAuth: true },
      },
      {
        path: "/users/edit/:id",
        name: "EditUser",
        component: () => import("@/views/UserForm.vue"),
        meta: { requiresAuth: true },
      },
      {
        path: "/statistics",
        name: "Statistics",
        component: () => import("@/views/Statistics.vue"),
        meta: { requiresAuth: true },
      },
    ],
  },
];

const router = VueRouter.createRouter({
  history: VueRouter.createWebHashHistory(),
  routes,
});
const jwt = ref()

// 全局路由守卫
router.beforeEach(async (to: any, from: any) => {
    jwt.value = localStorage.getItem('token')

    // 白名单路由，不需要登录就能访问
    const whiteList = ['/', '/login', '/register'] // 主页和登录页不需要验证

    // 如果没有token且访问的不是白名单页面
    if (!jwt.value && !whiteList.includes(to.path)) {
        ElMessage({
            showClose: true,
            message: '请先登录！',
            type: 'warning',
        })
        // 将用户重定向到登录页面
        return { path: '/login' }
    }
})

export default router;
