<template>
  <header class="navbar navbar-expand-lg navbar-dark bg-dark">
    <div class="container">
      <router-link to="/" class="navbar-brand">
        <i class="bi bi-speedometer2 me-2"></i>
        Running Tracker
      </router-link>
      <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav"
              aria-controls="navbarNav" aria-expanded="false" aria-label="Toggle navigation">
        <span class="navbar-toggler-icon"></span>
      </button>
      <div class="collapse navbar-collapse" id="navbarNav">
        <ul class="navbar-nav me-auto">
          <li class="nav-item" v-if="isAuthenticated">
            <router-link to="/" class="nav-link" active-class="active">
              Activity
            </router-link>
          </li>
          <li class="nav-item" v-if="isAuthenticated">
            <router-link to="/plan" class="nav-link" active-class="active">
              Plan
            </router-link>
          </li>
          <li class="nav-item" v-if="isAuthenticated">
            <router-link to="/leaderboard" class="nav-link" active-class="active">
              Leaderboard
            </router-link>
          </li>
          <li class="nav-item" v-if="isAuthenticated && isAdmin">
            <router-link to="/user-management" class="nav-link" active-class="active">
              User Management
            </router-link>
          </li>
        </ul>
        <ul class="navbar-nav ms-auto">
          <li class="nav-item">
            <router-link to="/login" class="nav-link" v-if="!isAuthenticated">
              Login
            </router-link>
          </li>
          <li class="nav-item" v-if="isAuthenticated">
            <router-link to="/profile" class="nav-link">
              <i class="bi bi-person-circle"></i>
              <span class="ms-2">{{ authStore.user.value?.name || 'Profile' }}</span>
            </router-link>
          </li>
          <li class="nav-item" v-if="isAuthenticated">
            <a href="#" class="nav-link" @click.prevent="handleLogout">
              Logout
            </a>
          </li>
        </ul>
      </div>
    </div>
  </header>
</template>

<script setup>
import {computed} from 'vue'
import {useRouter} from 'vue-router'
import {useAuthStore} from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const isAuthenticated = computed(() => authStore.isAuthenticated.value)
const isAdmin = computed(() => authStore.user.value?.role === 'ADMIN')

const handleLogout = () => {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.navbar-brand {
  font-weight: bold;
}
</style>
