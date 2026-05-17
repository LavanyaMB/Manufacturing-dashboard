<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-header">
        <div class="logo">⚙️</div>
        <h1>Manufacturing Dashboard</h1>
        <p>Real-time production monitoring</p>
      </div>

      <form @submit.prevent="handleLogin" class="login-form">
        <div class="form-group">
          <label>Email</label>
          <input v-model="email" type="email" placeholder="admin@manufacturing.com" required />
        </div>
        <div class="form-group">
          <label>Password</label>
          <input v-model="password" type="password" placeholder="••••••••" required />
        </div>
        <p v-if="auth.error" class="error-text">{{ auth.error }}</p>
        <button type="submit" class="btn btn-primary" :disabled="auth.loading" style="width:100%;justify-content:center">
          {{ auth.loading ? 'Signing in...' : 'Sign in' }}
        </button>
      </form>

      <div class="demo-creds">
        <p>Demo credentials:</p>
        <div class="cred-row" v-for="c in creds" :key="c.role" @click="fillCred(c)">
          <span class="badge badge-running">{{ c.role }}</span>
          <span>{{ c.email }}</span>
          <span class="pwd">Admin@123</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const email = ref('admin@manufacturing.com')
const password = ref('Admin@123')

const creds = [
  { role: 'ADMIN',      email: 'admin@manufacturing.com' },
  { role: 'SUPERVISOR', email: 'supervisor@manufacturing.com' },
  { role: 'OPERATOR',   email: 'operator@manufacturing.com' },
]

function fillCred(c) { email.value = c.email; password.value = 'Admin@123' }
function handleLogin() { 
  auth.login(email.value, password.value) 
  }
</script>

<style scoped>
.login-page {
  min-height: 100vh; display: flex; align-items: center; justify-content: center;
  background: var(--bg);
}
.login-card {
  width: 100%; max-width: 400px; background: var(--surface);
  border: 1px solid var(--border); border-radius: 12px; padding: 36px 32px;
}
.login-header { text-align: center; margin-bottom: 28px; }
.logo { font-size: 40px; margin-bottom: 10px; }
h1 { font-size: 20px; font-weight: 600; margin-bottom: 4px; }
p { color: var(--text-muted); font-size: 13px; }
.login-form { display: flex; flex-direction: column; gap: 16px; margin-bottom: 24px; }
.demo-creds { border-top: 1px solid var(--border); padding-top: 16px; }
.demo-creds p { font-size: 11px; color: var(--text-muted); margin-bottom: 8px; text-transform: uppercase; letter-spacing: .05em; }
.cred-row {
  display: flex; align-items: center; gap: 10px; padding: 8px;
  border-radius: 6px; cursor: pointer; transition: background .15s;
  font-size: 12px; color: var(--text-muted);
}
.cred-row:hover { background: var(--surface2); }
.pwd { margin-left: auto; font-family: monospace; color: var(--text-muted); }
</style>
