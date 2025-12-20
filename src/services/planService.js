import { makeRequest, createAuthHeaders } from '@/utils/httpUtils'

export const planService = {
  async getPlans(userId, token) {
    return makeRequest(
      `/users/${userId}/plans`,
      {
        method: 'GET',
        headers: createAuthHeaders(token, false)
      },
      'Failed to fetch plans'
    )
  },

  async createPlan(userId, token, planData) {
    return makeRequest(
      `/users/${userId}/plans`,
      {
        method: 'POST',
        headers: createAuthHeaders(token, true),
        body: JSON.stringify(planData)
      },
      'Failed to create plan'
    )
  }
}

