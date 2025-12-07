const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

export const userService = {
  async getMe(token) {
    try {
      const response = await fetch(`${API_BASE_URL}/me`, {
        method: 'GET',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      })

      const data = await response.json()

      if (!response.ok) {
        return {
          success: false,
          message: data.message || 'Failed to fetch user profile'
        }
      }

      return {
        success: true,
        data: data
      }
    } catch (error) {
      return {
        success: false,
        message: error.message || 'Network error occurred'
      }
    }
  }
}
