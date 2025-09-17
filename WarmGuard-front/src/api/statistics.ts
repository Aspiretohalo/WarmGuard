import myAxios from '@/utils/myAxios'

/* 1. 残疾人总数 */
export async function getTotalDisabledPersons() {
  const { data } = await myAxios.post('/statistics/total-persons', {})
  return data.data as number
}

/* 2. 服务总次数 */
export async function getTotalServices() {
  const { data } = await myAxios.post('/statistics/total-services', {})
  return data.data as number
}

/* 3. 本月服务次数 */
export async function getMonthlyServices() {
  const { data } = await myAxios.post('/statistics/monthly-services', {})
  return data.data as number
}

/* 4. 按残疾类别统计 */
export async function getDisabilityCategoryStats() {
  const { data } = await myAxios.post('/statistics/disability-category', {})
  return data.data as Record<string, number>
}

/* 5. 每月服务次数（最近 12 个月） */
export async function getMonthlyServiceStats() {
  const { data } = await myAxios.post('/statistics/monthly-service-stats', {})
  return data.data as Record<string, number> // { '2025-09': 123 }
}

/* 6. 服务类型分布 */
export async function getServiceTypeStats() {
  const { data } = await myAxios.post('/statistics/service-type', {})
  return data.data as Record<string, number>
}

/* 7. 残疾等级分布 */
export async function getDisabilityLevelStats() {
  const { data } = await myAxios.post('/statistics/disability-level', {})
  return data.data as Record<string, number>
}