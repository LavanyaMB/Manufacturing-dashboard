<template>
  <div class="chart-wrap">
    <canvas ref="chartRef" height="80"></canvas>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onUnmounted } from 'vue'
import { Chart, LineController, LineElement, PointElement, LinearScale, CategoryScale, Filler } from 'chart.js'
import { useMachinesStore } from '@/stores/machines'

Chart.register(LineController, LineElement, PointElement, LinearScale, CategoryScale, Filler)

const props = defineProps({
  machineId:  { type: String, required: true },
  metricType: { type: String, default: 'TEMPERATURE' }
})

const chartRef     = ref(null)
const machinesStore = useMachinesStore()
let chart = null

const COLOR_MAP = {
  TEMPERATURE: 'rgba(239,68,68,',
  PRESSURE:    'rgba(59,130,246,',
  RPM:         'rgba(16,185,129,',
  OEE:         'rgba(245,158,11,',
  VIBRATION:   'rgba(124,58,237,'
}

function buildChart() {
  const ctx = chartRef.value.getContext('2d')
  const color = COLOR_MAP[props.metricType] || 'rgba(148,163,184,'
  chart = new Chart(ctx, {
    type: 'line',
    data: {
      labels: [],
      datasets: [{
        data: [],
        borderColor: `${color}1)`,
        backgroundColor: `${color}0.1)`,
        borderWidth: 1.5,
        pointRadius: 0,
        fill: true,
        tension: 0.4
      }]
    },
    options: {
      animation: false,
      responsive: true,
      maintainAspectRatio: false,
      plugins: { legend: { display: false } },
      scales: {
        x: { display: false },
        y: { display: true, grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#64748b', font: { size: 10 }, maxTicksLimit: 4 } }
      }
    }
  })
}

function updateChart() {
  if (!chart) return
  const series = machinesStore.metrics[props.machineId]?.[props.metricType] || []
  chart.data.labels   = series.map((_, i) => i)
  chart.data.datasets[0].data = series.map(s => s.value)
  chart.update('none')
}

watch(() => machinesStore.metrics[props.machineId]?.[props.metricType], updateChart, { deep: true })

onMounted(buildChart)
onUnmounted(() => { if (chart) chart.destroy() })
</script>

<style scoped>
.chart-wrap { height: 80px; position: relative; }
</style>
