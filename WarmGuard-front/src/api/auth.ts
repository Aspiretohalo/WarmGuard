import myAxios from '@/utils/myAxios'

export interface LoginParams {
  userAccount: string
  userPassword: string
}

export interface LoginResult {
  code: number
  message?: string
  data?: any
}

/** 登录 */
export async function login(payload: LoginParams) {
  const { data } = await myAxios.post('/user/login', payload)
  return data.data
}
