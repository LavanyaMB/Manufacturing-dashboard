import { defineStore } from 'pinia'
import { ref } from 'vue'
import { alertsApi } from '@/api/alerts'

export const useAlertsStore = defineStore('alerts', () => {
  const alerts      = ref([])
  const unreadCount = ref(0)
  const loading     = ref(false)

  async function fetchAlerts() {
    loading.value = true
    try {
      const [alertsRes, countRes] = await Promise.all([
        alertsApi.getUnacknowledged(),
        alertsApi.getCount()
      ])
      alerts.value      = alertsRes.data.content || []
      unreadCount.value = countRes.data.count
    } finally { loading.value = false }
  }

  function addLiveAlert(alert) {
    alerts.value.unshift(alert)
    unreadCount.value++
  }

  async function acknowledge(id) {
    await alertsApi.acknowledge(id)
    const a = alerts.value.find(a => a.id === id)
    if (a) { a.isAcknowledged = true; unreadCount.value-- }
  }

  return { alerts, unreadCount, loading, fetchAlerts, addLiveAlert, acknowledge }
})
