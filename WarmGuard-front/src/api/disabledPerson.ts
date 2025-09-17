import myAxios from '@/utils/myAxios'

/* 1. 下拉列表（仅 id + name） */
/** 获取全部残疾人列表（下拉框） */
export async function listDisabledPerson() {
  const { data } = await myAxios.post('/disabled-person/list', {})
  return data.data as { id: number; name: string; idCard?: string }[]
}

/* 2. 分页查询 */
/** 分页查询残疾人档案 */
export async function pageDisabledPerson(payload: {
  current: number
  size: number
  name?: string
  idCard?: string
  disabilityType?: string
  disabilityLevel?: string
}) {
  const { data } = await myAxios.post('/disabled-person/page', payload)
  return data.data as {
    records: any[]
    total: number
    size: number
    current: number
  }
}

/* 3. 新增档案 */
/** 新增残疾人档案 */
export async function addDisabledPerson(payload: {
  name: string
  gender: '男' | '女'
  birthDate: string // yyyy-MM-dd
  age: number
  idCard: string
  disabilityType: string
  disabilityLevel: '一级' | '二级' | '三级' | '四级'
  phone: string
  address: string
  emergencyContact: string
  emergencyPhone: string
  remarks?: string
}) {
  const { data } = await myAxios.post('/disabled-person/add', payload)
  return data.data as number /* 新档案ID */
}

/* 4. 修改档案 */
/** 修改残疾人档案 */
export async function updateDisabledPerson(payload: {
  id: string
  name: string
  gender: '男' | '女'
  birthDate: string
  age: number
  idCard: string
  disabilityType: string
  disabilityLevel: '一级' | '二级' | '三级' | '四级'
  phone: string
  address: string
  emergencyContact: string
  emergencyPhone: string
  remarks?: string
}) {
  const { data } = await myAxios.put(`/disabled-person/update/${payload.id}`, payload)
  return data.data as boolean
}

/* 5. 单条查询 */
/** 根据 id 查询单条档案 */
export async function getDisabledPerson(id: string) {
  const { data } = await myAxios.get(`/disabled-person/get/${id}`)
  return data.data as any
}

/* 6. 删除档案 */
/** 删除残疾人档案 */
export async function deleteDisabledPerson(id: string) {
  const { data } = await myAxios.delete(`/disabled-person/delete/${id}`)
  return data.data as boolean
}