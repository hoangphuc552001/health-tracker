import { makeRequest, createAuthHeaders } from '@/utils/httpUtils'


export const leaderboardService = {
  async getCampaigns(token, campaignData = {}) {
    const queryString = Object.keys(campaignData).length > 0 
      ? `?${new URLSearchParams(campaignData).toString()}` 
      : ''
    return makeRequest(
      `/campaigns${queryString}`,
      {
        method: 'GET',
        headers: createAuthHeaders(token, false)
      },
      'Failed to fetch campaigns'
    )
  },

  async joinCampaign(token, campaignId) {
    return makeRequest(
      `/campaigns/${campaignId}/join`,
      {
        method: 'POST',
        headers: createAuthHeaders(token, true),
        body: JSON.stringify({})
      },
      'Failed to join campaign'
    )
  },

  async getLeaderboard(token, campaignId) {
    return makeRequest(
      `/campaigns/${campaignId}/leaderboard`,
      {
        method: 'GET',
        headers: createAuthHeaders(token, false)
      },
      'Failed to fetch leaderboard'
    )
  }
}