<template>
  <div class="d-flex flex-column min-vh-100">
    <Header />
    <div class="d-flex flex-grow-1">
      <ProfileSidebar v-if="showProfileSidebar" />
      <main class="flex-grow-1 main-content">
        <router-view />
      </main>
    </div>
    <Footer />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import Header from './Header.vue'
import Footer from './Footer.vue'
import ProfileSidebar from './ProfileSidebar.vue'

const route = useRoute()
const authStore = useAuthStore()

const showProfileSidebar = computed(() => {
  const profileRoutes = ['Profile', 'Stats']
  return authStore.isAuthenticated.value && profileRoutes.includes(route.name)
})
</script>

<style scoped>
.main-content {
  overflow-x: auto;
}
</style>
