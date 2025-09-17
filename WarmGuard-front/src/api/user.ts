import myAxios from '@/utils/myAxios'
import type { User } from '@/stores/user'

/** 获取用户列表 */
export async function getUserList() {
  const { data } = await myAxios.get('/user/list')
  return data.data
}

/** 新增用户 */
export async function addUser(payload: {
  userAccount:string;
  userPassword: string;
  role: string;
}) {
  const { data } = await myAxios.post('/user/add', payload);
  return data.data;
}

/** 更新用户 */
export async function updateUser(id: number, payload: Partial<User>) {
  const { data } = await myAxios.put(`/user/${id}`, payload)
  return data.data
}

/** 删除用户 */
export async function deleteUser(id: number) {
  const { data } = await myAxios.delete(`/user/delete/${id}`)
  return data.data
}