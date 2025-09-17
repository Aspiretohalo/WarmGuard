import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface ServiceRecord {
  id: number
  personId: number
  personName: string
  serviceType: string
  serviceContent: string
  serviceTime: string
  serviceProvider: string
  remarks: string
  createdAt: string
  updatedAt: string
}

export const useServiceRecordStore = defineStore('serviceRecord', () => {
  const records = ref<ServiceRecord[]>([])

  // 初始化模拟数据
  const initMockData = () => {
    records.value = [
      {
        id: 1,
        personId: 1,
        personName: '张三',
        serviceType: '生活照料',
        serviceContent: '协助洗澡、理发、整理房间',
        serviceTime: '2024-01-20 09:00:00',
        serviceProvider: '王护士',
        remarks: '服务对象配合度良好',
        createdAt: '2024-01-20',
        updatedAt: '2024-01-20'
      },
      {
        id: 2,
        personId: 2,
        personName: '李四',
        serviceType: '心理慰藉',
        serviceContent: '陪聊、心理疏导、情绪安抚',
        serviceTime: '2024-01-21 14:30:00',
        serviceProvider: '李社工',
        remarks: '情绪状态有所改善',
        createdAt: '2024-01-21',
        updatedAt: '2024-01-21'
      }
    ]
  }

  const getRecordById = (id: number) => {
    return records.value.find(record => record.id === id)
  }

  const addRecord = (record: Partial<Omit<ServiceRecord, 'id' | 'createdAt' | 'updatedAt'>>) => {
    const newRecord: ServiceRecord = {
      personId: record.personId || 0,
      personName: record.personName || '未知姓名',
      serviceType: record.serviceType || '其他服务',
      serviceContent: record.serviceContent || '',
      serviceTime: record.serviceTime || new Date().toLocaleString('zh-CN'),
      serviceProvider: record.serviceProvider || '未知服务者',
      remarks: record.remarks || '',
      id: Math.max(...records.value.map(r => r.id), 0) + 1,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
    records.value.push(newRecord)
    return newRecord
  }

  const updateRecord = (id: number, updates: Partial<ServiceRecord>) => {
    const index = records.value.findIndex(record => record.id === id)
    if (index !== -1) {
      records.value[index] = {
        ...records.value[index],
        ...updates,
        updatedAt: new Date().toISOString()
      }
      return records.value[index]
    }
    return null
  }

  const deleteRecord = (id: number) => {
    const index = records.value.findIndex(record => record.id === id)
    if (index !== -1) {
      records.value.splice(index, 1)
      return true
    }
    return false
  }

  const searchRecords = (personName?: string, serviceType?: string) => {
    let filtered = records.value
    
    if (personName) {
      filtered = filtered.filter(record => 
        record.personName.includes(personName)
      )
    }
    
    if (serviceType) {
      filtered = filtered.filter(record => record.serviceType === serviceType)
    }
    
    return filtered
  }

  const getMonthlyStatistics = () => {
    const statistics: { [key: string]: number } = {}
    
    records.value.forEach(record => {
      const month = record.serviceTime.substring(0, 7) // YYYY-MM
      statistics[month] = (statistics[month] || 0) + 1
    })
    
    return Object.entries(statistics)
      .sort(([a], [b]) => a.localeCompare(b))
      .map(([month, count]) => ({ month, count }))
  }

  return {
    records,
    initMockData,
    getRecordById,
    addRecord,
    updateRecord,
    deleteRecord,
    searchRecords,
    getMonthlyStatistics
  }
})