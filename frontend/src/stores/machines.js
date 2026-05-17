import { defineStore } from 'pinia'
import { ref } from 'vue'
import { machinesApi } from '@/api/machines'

export const useMachinesStore = defineStore('machines', () => {
  const machines = ref([])
  const loading  = ref(false)
  const metrics  = ref({}) // { machineId: { TEMPERATURE: [{value, timestamp}] } }

  async function fetchMachines() {
    loading.value = true
    try {
      const { data } = await machinesApi.getAll()
      machines.value = data
    } finally { loading.value = false }
  }

  function updateMetric(event) {
    const { machineId, metricType, value, timestamp } = event
    if (!metrics.value[machineId]) metrics.value[machineId] = {}
    if (!metrics.value[machineId][metricType]) metrics.value[machineId][metricType] = []
    const series = metrics.value[machineId][metricType]
    series.push({ value, timestamp })
    if (series.length > 30) series.shift()
  }

  return { machines, loading, metrics, fetchMachines, updateMetric }
})
