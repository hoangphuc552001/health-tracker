import { makeRequest, createAuthHeaders } from '@/utils/httpUtils'

export const userService = {
  async getMe(token) {
    return makeRequest(
      '/me',
      {
        method: 'GET',
        headers: createAuthHeaders(token)
      },
      'Failed to fetch user profile'
    )
  },

  async updateUser(token, userData) {
    return makeRequest(
        '/users',
      {
        method: 'PUT',
        headers: createAuthHeaders(token, true),
        body: JSON.stringify(userData)
      },
      'Failed to update user profile'
    )
  },

  async getAllUsers(token) {
    return makeRequest(
      '/users',
      {
        method: 'GET',
        headers: createAuthHeaders(token)
      },
      'Failed to fetch users'
    )
  }
}
