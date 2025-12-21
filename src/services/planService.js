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
  },

  async updatePlan(userId, token, planId, planData) {
    return makeRequest(
      `/users/${userId}/plans?planId=${planId}`,
      {
        method: 'PUT',
        headers: createAuthHeaders(token, true),
        body: JSON.stringify(planData)
      },
      'Failed to update plan'
    )
  },

  async deletePlan(userId, token, planId) {
    return makeRequest(
      `/users/${userId}/plans?planId=${planId}`,
      {
        method: 'DELETE',
        headers: createAuthHeaders(token, false)
      },
      'Failed to delete plan'
    )
  }
}

