<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>Live Production Overview</h2>
        <p class="subtitle">Real-time metrics updated every 2 seconds via WebSocket</p>
      </div>
    </div>

    <!-- KPI Cards -->
    <div class="kpi-grid">
      <div class="card kpi-card">
        <div class="kpi-label">Total Machines</div>
        <div class="kpi-value">{{ machines.length }}</div>
      </div>
      <div class="card kpi-card">
        <div class="kpi-label">Running</div>
        <div class="kpi-value running">{{ runningCount }}</div>
      </div>
      <div class="card kpi-card">
        <div class="kpi-label">Faulted</div>
        <div class="kpi-value danger">{{ faultedCount }}</div>
      </div>
      <div class="card kpi-card">
        <div class="kpi-label">Active Alerts</div>
        <div class="kpi-value warning">{{ alertsStore.unreadCount }}</div>
      </div>
    </div>

    <!-- Machine tiles with live charts -->
    <div class="machines-grid">
      <div class="card machine-tile" v-for="machine in machines" :key="machine.id">
        <div class="machine-header">
          <div>
            <div class="machine-name">{{ machine.name }}</div>
            <div class="machine-code">{{ machine.code }} · {{ machine.productionLine }}</div>
          </div>
          <span class="badge" :class="`badge-${machine.status?.toLowerCase()}`">{{ machine.status }}</span>
        </div>

        <div class="metrics-row">
          <div class="metric" v-for="type in metricTypes" :key="type">
            <div class="metric-label">{{ type }}</div>
            <div class="metric-value">
              {{ getLatestMetric(machine.id, type) }}
              <span class="unit">{{ getUnit(type) }}</span>
            </div>
          </div>
        </div>

        <LiveChart :machine-id="machine.id" metric-type="TEMPERATURE" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useMachinesStore } from '@/stores/machines'
import { useAlertsStore } from '@/stores/alerts'
import LiveChart from '@/components/charts/LiveChart.vue'

const machinesStore = useMachinesStore()
const alertsStore   = useAlertsStore()

const machines     = computed(() => machinesStore.machines)
const runningCount = computed(() => machines.value.filter(m => m.status === 'RUNNING').length)
const faultedCount = computed(() => machines.value.filter(m => m.status === 'FAULT').length)
const metricTypes  = ['TEMPERATURE', 'PRESSURE', 'RPM', 'OEE']

const units = { TEMPERATURE: '°C', PRESSURE: 'bar', RPM: 'rpm', OEE: '%', VIBRATION: 'mm/s' }
function getUnit(type) { return units[type] || '' }

function getLatestMetric(machineId, metricType) {
  const series = machinesStore.metrics[machineId]?.[metricType]
  if (!series || series.length === 0) return '—'
  return series[series.length - 1].value.toFixed(1)
}
</script>

<style scoped>
.page { padding: 28px; }
.page-header { display: flex; align-items: flex-start; justify-content: space-between; margin-bottom: 24px; }
h2 { font-size: 20px; font-weight: 600; margin-bottom: 4px; }
.subtitle { font-size: 12px; color: var(--text-muted); }
.kpi-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-bottom: 24px; }
.kpi-card { text-align: center; padding: 18px; }
.kpi-label { font-size: 11px; color: var(--text-muted); text-transform: uppercase; letter-spacing: .06em; margin-bottom: 8px; }
.kpi-value { font-size: 32px; font-weight: 700; }
.kpi-value.running { color: var(--success); }
.kpi-value.danger  { color: var(--danger); }
.kpi-value.warning { color: var(--warning); }
.machines-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(360px, 1fr)); gap: 16px; }
.machine-tile { padding: 16px; }
.machine-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 14px; }
.machine-name { font-size: 14px; font-weight: 600; margin-bottom: 2px; }
.machine-code { font-size: 11px; color: var(--text-muted); }
.metrics-row { display: flex; gap: 0; margin-bottom: 14px; border: 1px solid var(--border); border-radius: 6px; overflow: hidden; }
.metric { flex: 1; padding: 8px 10px; text-align: center; border-right: 1px solid var(--border); }
.metric:last-child { border-right: none; }
.metric-label { font-size: 9px; color: var(--text-muted); text-transform: uppercase; letter-spacing: .05em; margin-bottom: 3px; }
.metric-value { font-size: 15px; font-weight: 600; }
.unit { font-size: 10px; color: var(--text-muted); font-weight: 400; }
</style>
