<template>
  <div class="py-4">
    <div class="container">
      <div class="d-flex justify-content-between mb-4">
        <h1>
          <i class="bi bi-people me-2"></i>
          User Management
        </h1>
      </div>
      <div v-if="error" class="alert alert-danger">
        {{ error }}
      </div>
      <div v-if="successMessage" class="alert alert-success">
        {{ successMessage }}
      </div>
      <div class="table-responsive">
        <table class="table table-striped table-hover">
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Email</th>
              <th>Role</th>
              <th>Status</th>
              <th>Last Login</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="users.length === 0">
              <td colspan="7" class="text-center text-muted">No users found</td>
            </tr>
            <tr v-else v-for="user in users" :key="user.id">
              <td>{{ user.id }}</td>
              <td>{{ user.name }}</td>
              <td>{{ user.email }}</td>
              <td>
                <span class="badge" :class="user.role === 'ADMIN' ? 'bg-danger' : 'bg-info'">
                  {{ user.role }}
                </span>
              </td>
              <td>
                <span class="badge" :class="getStatusBadgeClass(user.status)">
                  {{ user.status }}
                </span>
              </td>
              <td>{{ formatDate(user.lastLoginAt) }}</td>
              <td>
                <div class="d-flex gap-2">
                  <button 
                    v-if="user.status === 'ACTIVE'" 
                    class="btn btn-sm btn-warning"
                    @click="updateStatus(user.id, 'INACTIVE')"
                    :disabled="user.role === 'ADMIN'"
                  >
                    <i class="bi bi-pause-circle me-1"></i>
                    Deactivate
                  </button>
                  <button 
                    v-else-if="user.status === 'INACTIVE'" 
                    class="btn btn-sm btn-success"
                    @click="updateStatus(user.id, 'ACTIVE')"
                  >
                    <i class="bi bi-check-circle me-1"></i>
                    Activate
                  </button>
                  <span v-else class="badge bg-secondary">{{ user.status }}</span>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { userService } from '@/services/userService'
import { formatDateToLocalDateString } from '@/utils/index.js'
const authStore = useAuthStore()
const users = ref([])
const error = ref(null)
const successMessage = ref(null)
function getStatusBadgeClass(status) {
  switch (status) {
    case 'ACTIVE':
      return 'bg-success'
    case 'INACTIVE':
      return 'bg-secondary'
    case 'BANNED':
      return 'bg-danger'
    default:
      return 'bg-secondary'
  }
}
function formatDate(dateString) {
  if (!dateString) return ''
  return formatDateToLocalDateString(dateString)
}
async function fetchUsers() {
  error.value = null
  try {
    const result = await userService.getAllUsers(authStore.token.value)
    if (result.success) {
      users.value = result.data || []
    } else {
      error.value = result.message
    }
  } catch (err) {
    error.value = 'Failed to load users'
    console.error(err)
  }
}
async function updateStatus(userId, newStatus) {
  error.value = null
  successMessage.value = null
  try {
    const result = await userService.updateUserStatus(authStore.token.value, userId, newStatus)
    if (result.success) {
      successMessage.value = `User status updated to ${newStatus}`
      await fetchUsers()
      setTimeout(() => {
        successMessage.value = null
      }, 3000)
    } else {
      error.value = result.message
    }
  } catch (err) {
    error.value = 'Failed to update user status'
    console.error(err)
  }
}
onMounted(() => {
  fetchUsers()
})
</script>