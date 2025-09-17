import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface DisabledPerson {
  id: number
  name: string
  gender: '男' | '女'
  birthDate: string
  age: number
  idCard: string
  disabilityType: string
  disabilityLevel: string
  phone: string
  address: string
  emergencyContact: string
  emergencyPhone: string
  remarks: string
  createdAt: string
  updatedAt: string
}

export const useDisabledPersonStore = defineStore('disabledPerson', () => {
  const persons = ref<DisabledPerson[]>([])

  // 初始化模拟数据
  const initMockData = () => {
    persons.value = [
      {
        id: 1,
        name: '张三',
        gender: '男',
        birthDate: '1980-05-15',
        age: 44,
        idCard: '110101198005151234',
        disabilityType: '肢体残疾',
        disabilityLevel: '一级',
        phone: '13800138001',
        address: '北京市朝阳区幸福路123号',
        emergencyContact: '张四',
        emergencyPhone: '13800138002',
        remarks: '需要轮椅辅助',
        createdAt: '2024-01-15',
        updatedAt: '2024-01-15'
      },
      {
        id: 2,
        name: '李四',
        gender: '女',
        birthDate: '1975-08-20',
        age: 49,
        idCard: '110101197508202345',
        disabilityType: '视力残疾',
        disabilityLevel: '二级',
        phone: '13900139001',
        address: '北京市海淀区光明路45号',
        emergencyContact: '李五',
        emergencyPhone: '13900139002',
        remarks: '需要导盲犬',
        createdAt: '2024-01-16',
        updatedAt: '2024-01-16'
      }
    ]
  }

  const getPersonById = (id: number) => {
    return persons.value.find(person => person.id === id)
  }

  const addPerson = (person: Omit<DisabledPerson, 'id' | 'createdAt' | 'updatedAt'>) => {
    const newPerson: DisabledPerson = {
      ...person,
      id: Math.max(...persons.value.map(p => p.id), 0) + 1,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString()
    }
    persons.value.push(newPerson)
    return newPerson
  }

  const updatePerson = (id: number, updates: Partial<DisabledPerson>) => {
    const index = persons.value.findIndex(person => person.id === id)
    if (index !== -1) {
      persons.value[index] = {
        ...persons.value[index],
        ...updates,
        updatedAt: new Date().toISOString()
      }
      return persons.value[index]
    }
    return null
  }

  const deletePerson = (id: number) => {
    const index = persons.value.findIndex(person => person.id === id)
    if (index !== -1) {
      persons.value.splice(index, 1)
      return true
    }
    return false
  }

  const searchPersons = (keyword?: string, type?: string) => {
    let filtered = persons.value
    
    if (keyword) {
      filtered = filtered.filter(person => 
        person.name.includes(keyword) || 
        person.idCard.includes(keyword)
      )
    }
    
    if (type) {
      filtered = filtered.filter(person => person.disabilityType === type)
    }
    
    return filtered
  }

  return {
    persons,
    initMockData,
    getPersonById,
    addPerson,
    updatePerson,
    deletePerson,
    searchPersons
  }
})