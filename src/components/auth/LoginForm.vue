<template>
  <div class="container">
    <div class="row justify-content-center">
      <div class="col-md-6 col-lg-4">
        <div class="card shadow mt-5">
          <div class="card-body p-4">
            <h2 class="card-title text-center mb-4">
              <i class="fa-solid fa-house"></i> Login
            </h2>
            <form @submit.prevent="handleLogin">
              <div class="mb-3">
                <label for="email" class="form-label">Email address</label>
                <input
                    type="email"
                    class="form-control"
                    id="email"
                    v-model="formData.email"
                    required
                    aria-describedby="emailHelp"
                >
              </div>
              <div class="mb-3">
                <label for="password" class="form-label">Password</label>
                <input
                    type="password"
                    class="form-control"
                    id="password"
                    v-model="formData.password"
                    required
                >
              </div>
              <div class="mb-3 form-check">
                <input
                    type="checkbox"
                    class="form-check-input"
                    id="rememberMe"
                    v-model="formData.rememberMe"
                >
                <label class="form-check-label" for="rememberMe">Remember me</label>
              </div>
              <div v-if="errorMessage" class="alert alert-danger" role="alert">
                {{ errorMessage }}
              </div>
              <button type="submit" class="btn btn-primary w-100" :disabled="loading">
                <span v-if="loading" class="spinner-border spinner-border-sm me-2" role="status"
                      aria-hidden="true"></span>
                {{ loading ? 'Logging in...' : 'Login' }}
              </button>
            </form>
            <div class="text-center mt-3">
              <p class="mb-0">
                Don't have an account?
                <router-link to="/signup">Sign up</router-link>
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {ref} from 'vue'
import {useRouter} from 'vue-router'
import {useAuthStore} from '@/stores/auth'
import {authService} from '@/services/authService'

const router = useRouter()
const authStore = useAuthStore()

const formData = ref({
  email: '',
  password: '',
  rememberMe: false
})

const loading = ref(false)
const errorMessage = ref('')

const handleLogin = async () => {
  loading.value = true
  errorMessage.value = ''

  try {
    const response = await authService.login(formData.value.email, formData.value.password)

    if (response.success) {
      const token =  response.data?.data?.token
      const user = response.data?.data?.user
      authStore.setToken(token)
      authStore.setUser(user)
      await router.push('/')
    } else {
      errorMessage.value = response.message || 'Login failed. Please try again.'
    }
  } catch (error) {
    errorMessage.value = error.message || 'An error occurred during login. Please try again.'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.card {
  border: none;
  border-radius: 10px;
}
</style>
