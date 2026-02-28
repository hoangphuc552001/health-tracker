import { makeRequest } from '@/utils/httpUtils'

export const authService = {
  async login(email, password) {
    return makeRequest(
      '/auth/login',
      {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          email,
          password
        })
      },
      'Login failed'
    )
  },

  async signup(email, password, name) {
    return makeRequest(
      '/auth/signup',
      {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          email,
          password,
          name
        })
      },
      'Signup failed'
    )
  }
}
