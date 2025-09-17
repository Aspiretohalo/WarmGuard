import myAxios from '@/utils/myAxios'

/* 1. 新增服务记录 */
/** 新增服务记录 */
export async function addServiceRecord(payload: {
  personId: string;
  serviceType: string;
  serviceContent: string;
  serviceTime: string;   // yyyy-MM-dd HH:mm:ss
  serviceProvider: string;
  remarks?: string;
}) {
  const { data } = await myAxios.post('/service-record/add', payload)
  return data.data as string          // 返回新记录ID
}

/* 2. 删除服务记录 */
/** 删除服务记录 */
export async function deleteServiceRecord(id: string) {
  const { data } = await myAxios.delete(`/service-record/delete/${id}`)
  return data.data as boolean
}

/* 3. 修改服务记录 */
/** 修改服务记录 */
export async function updateServiceRecord(payload: {
  id: string;
  personId: string;
  serviceType: string;
  serviceContent: string;
  serviceTime: string;
  serviceProvider: string;
  remarks?: string;
}) {
  const { data } = await myAxios.put(`/service-record/update/${payload.id}`, payload)
  return data.data as boolean
}

/* 4. 单条查询 */
/** 根据ID查询服务记录 */
export async function getServiceRecord(id: string) {
  const { data } = await myAxios.get(`/service-record/get/${id}`)
  return data.data
}

/* 5. 分页查询 */
/** 分页查询服务记录 */
export async function pageServiceRecord(payload: {
  current: number;
  size: number;
  personName?: string;
  serviceType?: string;
  serviceProvider?: string;
}) {
  const { data } = await myAxios.post('/service-record/page', payload)
  return data.data
}

/** 根据 personId 查询服务记录列表 */
export async function listServiceRecordByPerson(personId: string) {
  const { data } = await myAxios.post('/service-record/list-by-person', { personId })
  return data.data as any[]
}