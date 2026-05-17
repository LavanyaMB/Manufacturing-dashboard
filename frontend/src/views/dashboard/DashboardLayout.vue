<template>
  <div class="layout">
    <!-- Sidebar -->
    <aside class="sidebar">
      <div class="sidebar-logo">
        <span class="logo-icon">⚙️</span>
        <span class="logo-text">MFG Dashboard</span>
      </div>

      <nav class="nav">
        <router-link to="/" exact-active-class="active" class="nav-item">
          <span class="nav-icon">📊</span> Dashboard
        </router-link>
        <router-link to="/machines" active-class="active" class="nav-item">
          <span class="nav-icon">🏭</span> Machines
        </router-link>
        <router-link to="/alerts" active-class="active" class="nav-item">
          <span class="nav-icon">🔔</span> Alerts
          <span v-if="alertsStore.unreadCount > 0" class="alert-badge">{{ alertsStore.unreadCount }}</span>
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <div class="ws-status">
          <span class="ws-dot" :class="{ connected }"></span>
          {{ connected ? 'Live' : 'Connecting...' }}
        </div>
        <div class="user-row">
          <div class="user-info">
            <span class="user-email">{{ auth.email }}</span>
            <span class="user-role">{{ auth.role }}</span>
          </div>
          <button class="btn btn-ghost" @click="auth.logout()" style="padding:6px 10px;font-size:11px">Out</button>
        </div>
      </div>
    </aside>

    <!-- Main -->
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useAlertsStore } from '@/stores/alerts'
import { useMachinesStore } from '@/stores/machines'
import { useWebSocket } from '@/composables/useWebSocket'

const auth = useAuthStore()
const alertsStore = useAlertsStore()
const machinesStore = useMachinesStore()
const { connected, connect } = useWebSocket()

onMounted(async () => {
  await Promise.all([machinesStore.fetchMachines(), alertsStore.fetchAlerts()])
  connect()
})
</script>

<style scoped>
.layout { display: flex; min-height: 100vh; }
.sidebar {
  width: 220px; min-width: 220px; background: var(--surface);
  border-right: 1px solid var(--border);
  display: flex; flex-direction: column; padding: 20px 0;
}
.sidebar-logo {
  display: flex; align-items: center; gap: 10px;
  padding: 0 20px 20px; border-bottom: 1px solid var(--border); margin-bottom: 16px;
}
.logo-icon { font-size: 22px; }
.logo-text { font-size: 14px; font-weight: 600; }
.nav { display: flex; flex-direction: column; gap: 2px; padding: 0 10px; flex: 1; }
.nav-item {
  display: flex; align-items: center; gap: 10px;
  padding: 9px 12px; border-radius: 8px;
  color: var(--text-muted); text-decoration: none; font-size: 13px; font-weight: 500;
  transition: all .15s; position: relative;
}
.nav-item:hover { background: var(--surface2); color: var(--text); }
.nav-item.active { background: rgba(59,130,246,.15); color: var(--primary); }
.nav-icon { font-size: 16px; }
.alert-badge {
  margin-left: auto; background: var(--danger); color: #fff;
  font-size: 10px; font-weight: 700; padding: 2px 6px; border-radius: 10px;
}
.sidebar-footer { padding: 16px 20px; border-top: 1px solid var(--border); display: flex; flex-direction: column; gap: 10px; }
.ws-status { display: flex; align-items: center; gap: 6px; font-size: 11px; color: var(--text-muted); }
.ws-dot { width: 7px; height: 7px; border-radius: 50%; background: var(--border); }
.ws-dot.connected { background: var(--success); box-shadow: 0 0 6px var(--success); }
.user-row { display: flex; align-items: center; gap: 8px; }
.user-info { flex: 1; display: flex; flex-direction: column; }
.user-email { font-size: 11px; color: var(--text); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.user-role { font-size: 10px; color: var(--text-muted); }
.main { flex: 1; overflow: auto; }
</style>
