<template>
  <div class="page">
    <div class="page-header">
      <div>
        <h2>Machines</h2>
        <p class="subtitle">{{ machines.length }} machines registered</p>
      </div>
    </div>

    <div class="card">
      <table class="table">
        <thead>
          <tr>
            <th>Code</th><th>Name</th><th>Production Line</th><th>Location</th><th>Status</th>
            <th v-if="auth.isSupervisor">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="m in machines" :key="m.id">
            <td><code>{{ m.code }}</code></td>
            <td>{{ m.name }}</td>
            <td>{{ m.productionLine }}</td>
            <td>{{ m.location }}</td>
            <td><span class="badge" :class="`badge-${m.status?.toLowerCase()}`">{{ m.status }}</span></td>
            <td v-if="auth.isSupervisor">
              <select @change="e => changeStatus(m.id, e.target.value)" :value="m.status" class="status-select">
                <option v-for="s in statuses" :key="s" :value="s">{{ s }}</option>
              </select>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useMachinesStore } from '@/stores/machines'
import { useAuthStore } from '@/stores/auth'
import { machinesApi } from '@/api/machines'

const machinesStore = useMachinesStore()
const auth = useAuthStore()
const machines = computed(() => machinesStore.machines)
const statuses = ['RUNNING', 'IDLE', 'MAINTENANCE', 'FAULT']

async function changeStatus(id, status) {
  await machinesApi.updateStatus(id, status)
  await machinesStore.fetchMachines()
}
</script>

<style scoped>
.page { padding: 28px; }
.page-header { margin-bottom: 24px; }
h2 { font-size: 20px; font-weight: 600; margin-bottom: 4px; }
.subtitle { font-size: 12px; color: var(--text-muted); }
.table { width: 100%; border-collapse: collapse; }
.table th, .table td { padding: 10px 14px; text-align: left; border-bottom: 1px solid var(--border); font-size: 13px; }
.table th { color: var(--text-muted); font-size: 11px; text-transform: uppercase; letter-spacing: .05em; }
code { font-size: 12px; background: var(--surface2); padding: 2px 6px; border-radius: 4px; }
.status-select { background: var(--surface2); border: 1px solid var(--border); color: var(--text); border-radius: 6px; padding: 4px 8px; font-size: 12px; width: auto; }
</style>
