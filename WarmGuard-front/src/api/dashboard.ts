import myAxios from '@/utils/myAxios'

/* 1. 残疾人总数 */
export async function getTotalPersons() {
  const { data } = await myAxios.post('/disabled-person/count', {})
  return data.data as number
}

/* 2. 服务记录总数 */
export async function getTotalRecords() {
  const { data } = await myAxios.post('/service-record/count', {})
  return data.data as number
}

/* 3. 本月服务次数 */
export async function getMonthlyRecords() {
  const { data } = await myAxios.post('/service-record/month-count', {})
  return data.data as number
}