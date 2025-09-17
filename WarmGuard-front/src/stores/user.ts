// stores/user.ts
import { defineStore } from "pinia";
import { ref, computed } from "vue";

export interface User {
  id: number;
  userName: string;
  userAccount: string;
  role: "admin" | "user";
  createTime: string;
}

export const useUserStore = defineStore("user", () => {
  /* -------- 当前登录用户 -------- */
  const user = ref<User | null>(null);
  const token = ref<string>("");

  /* -------- 全部用户列表（mock） -------- */
  const users = ref<User[]>([]);

  /* -------- 计算属性 -------- */
  const isAuthenticated = computed(() => !!token.value);
  const isAdmin = computed(() => user.value?.role === "admin");

  /* -------- 登录 / 登出 -------- */
  const setUser = (u: User) => (user.value = u);
  const setToken = (t: string) => {
    token.value = t;
    localStorage.setItem("token", t);
  };
  const logout = () => {
    user.value = null;
    token.value = "";
    localStorage.removeItem("token");
  };

  const login = async (userName: string, password: string) => {
    if (userName === "admin" && password === "admin123") {
      const u: User = {
        id: 1,
        userName: "admin",
        userAccount: "admin",
        role: "admin",
        createTime: "2025-01-01 10:00:00",
      };
      setUser(u);
      setToken("mock-jwt-token");
      return { success: true, user: u };
    }
    if (userName === "user") {
      const u: User = {
        id: 2,
        userName: "user",
        userAccount: "user",
        role: "user",
        createTime: "2025-01-02 11:00:00",
      };
      setUser(u);
      return { success: true, user: u };
    }
    return { success: false, message: "用户名或密码错误" };
  };

  /* -------- 用户管理 -------- */
  const getAllUsers = () => users.value;

  const getUserById = (id: number): User | undefined =>
    users.value.find((u) => u.id === id);

  const updateUser = (id: number, payload: Partial<Omit<User, "id">>) => {
    const idx = users.value.findIndex((u) => u.id === id);
    if (idx === -1) return false;
    users.value[idx] = { ...users.value[idx], ...payload };
    return true;
  };

  const deleteUser = (id: number) => {
    const idx = users.value.findIndex((u) => u.id === id);
    if (idx === -1) return false;
    users.value.splice(idx, 1);
    return true;
  };
  const addUser = (u: Omit<User, "id">) => {
    const newId = users.value.length
      ? Math.max(...users.value.map((it) => it.id)) + 1
      : 1;
    const newUser: User = { ...u, id: newId };
    users.value.push(newUser);
    return newUser;
  };

  return {
    user,
    token,
    isAuthenticated,
    isAdmin,
    setUser,
    setToken,
    logout,
    login,
    getAllUsers,
    addUser,
    updateUser,
    deleteUser,
    getUserById,
  };
});
