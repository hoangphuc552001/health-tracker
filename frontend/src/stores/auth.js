import { ref, computed } from 'vue'

const token = ref(localStorage.getItem('authToken') || null)
const user = ref(JSON.parse(localStorage.getItem('authUser') || 'null'))

const isAuthenticated = computed(() => !!token.value)
export function useAuthStore() {

  const setToken = (newToken) => {
    token.value = newToken
    if (newToken) {
      localStorage.setItem('authToken', newToken)
    } else {
      localStorage.removeItem('authToken')
    }
  }

  const setUser = (userData) => {
    user.value = userData
    if (userData) {
      localStorage.setItem('authUser', JSON.stringify(userData))
    } else {
      localStorage.removeItem('authUser')
    }
  }

  const logout = () => {
    token.value = null
    user.value = null
    localStorage.removeItem('authToken')
    localStorage.removeItem('authUser')
  }

  console.log("user:", user.value)

  return {
    token,
    user,
    isAuthenticated,
    setToken,
    setUser,
    logout
  }
}
