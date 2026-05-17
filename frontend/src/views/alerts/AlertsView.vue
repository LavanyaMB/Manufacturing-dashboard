<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>Alerts</h2>
        <p class="subtitle">{{ alertsStore.unreadCount }} unacknowledged alerts</p>
      </div>
      <button class="btn btn-ghost" @click="alertsStore.fetchAlerts()">Refresh</button>
    </div>

    <div class="card">
      <div v-if="alertsStore.loading" class="empty">Loading...</div>
      <div v-else-if="alerts.length === 0" class="empty">No active alerts ✓</div>
      <table v-else class="table">
        <thead>
          <tr>
            <th>Severity</th><th>Machine</th><th>Metric</th>
            <th>Value</th><th>Threshold</th><th>Message</th><th>Time</th><th>Action</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="a in alerts" :key="a.alertId || a.id" :class="{ acknowledged: a.isAcknowledged }">
            <td><span class="badge" :class="`badge-${a.severity?.toLowerCase()}`">{{ a.severity }}</span></td>
            <td>{{ a.machineName || a.machine?.name }}</td>
            <td>{{ a.metricType }}</td>
            <td class="value-cell">{{ a.actualValue?.toFixed(2) }}</td>
            <td class="muted">{{ a.thresholdValue?.toFixed(2) }}</td>
            <td class="message">{{ a.message }}</td>
            <td class="muted">{{ formatTime(a.occurredAt || a.createdAt) }}</td>
            <td>
              <button v-if="!a.isAcknowledged" class="btn btn-ghost ack-btn"
                      @click="alertsStore.acknowledge(a.alertId || a.id)">
                Ack
              </button>
              <span v-else class="muted">Done</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useAlertsStore } from '@/stores/alerts'

const alertsStore = useAlertsStore()
const alerts = computed(() => alertsStore.alerts)

function formatTime(ts) {
  if (!ts) return '—'
  return new Date(ts).toLocaleTimeString()
}
</script>

<style scoped>
.page { padding: 28px; }
.page-header { display: flex; align-items: flex-start; justify-content: space-between; margin-bottom: 24px; }
h2 { font-size: 20px; font-weight: 600; margin-bottom: 4px; }
.subtitle { font-size: 12px; color: var(--text-muted); }
.table { width: 100%; border-collapse: collapse; }
.table th, .table td { padding: 10px 14px; text-align: left; border-bottom: 1px solid var(--border); font-size: 13px; }
.table th { color: var(--text-muted); font-size: 11px; text-transform: uppercase; letter-spacing: .05em; }
.acknowledged { opacity: 0.45; }
.value-cell { font-weight: 600; color: var(--danger); }
.muted { color: var(--text-muted); }
.message { max-width: 220px; font-size: 12px; color: var(--text-muted); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.ack-btn { padding: 4px 10px; font-size: 11px; }
.empty { text-align: center; padding: 40px; color: var(--text-muted); }
</style>
