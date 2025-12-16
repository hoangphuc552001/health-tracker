import { makeRequest, createAuthHeaders } from '@/utils/httpUtils'

export const activityService = {
  async fetchActivities(userId, token) {
    return makeRequest(
      `/users/${userId}/activities`,
      {
        method: 'GET',
        headers: createAuthHeaders(token, false)
      },
      'Failed to fetch activities'
    )
  },

  async createActivity(userId, token, activityData) {
    const payload = {
      description: activityData.description,
      duration: activityData.duration,
      calories: activityData.calories,
      started: new Date(activityData.started).toISOString(),
      activityType: activityData.activityType
    }

    if (activityData.distanceKm) payload.distanceKm = activityData.distanceKm
    if (activityData.paceMinPerKm) payload.paceMinPerKm = activityData.paceMinPerKm
    if (activityData.elevationGainM) payload.elevationGainM = activityData.elevationGainM
    if (activityData.averageHeartRate) payload.averageHeartRate = activityData.averageHeartRate
    if (activityData.maxHeartRate) payload.maxHeartRate = activityData.maxHeartRate
    if (activityData.perceivedEffort) payload.perceivedEffort = activityData.perceivedEffort
    if (activityData.weatherCondition) payload.weatherCondition = activityData.weatherCondition
    if (activityData.temperatureC !== null) payload.temperatureC = activityData.temperatureC
    if (activityData.location) payload.location = activityData.location
    if (activityData.notes) payload.notes = activityData.notes

    return makeRequest(
      `/users/${userId}/activities`,
      {
        method: 'POST',
        headers: createAuthHeaders(token, true),
        body: JSON.stringify(payload)
      },
      'Failed to create activity'
    )
  },

  async updateActivity(userId, token, activityId, activityData) {
    const payload = {
      description: activityData.description,
      duration: activityData.duration,
      calories: activityData.calories,
      started: new Date(activityData.started).toISOString(),
      activityType: activityData.activityType
    }

    if (activityData.distanceKm) payload.distanceKm = activityData.distanceKm
    if (activityData.paceMinPerKm) payload.paceMinPerKm = activityData.paceMinPerKm
    if (activityData.elevationGainM) payload.elevationGainM = activityData.elevationGainM
    if (activityData.averageHeartRate) payload.averageHeartRate = activityData.averageHeartRate
    if (activityData.maxHeartRate) payload.maxHeartRate = activityData.maxHeartRate
    if (activityData.perceivedEffort) payload.perceivedEffort = activityData.perceivedEffort
    if (activityData.weatherCondition) payload.weatherCondition = activityData.weatherCondition
    if (activityData.temperatureC !== null) payload.temperatureC = activityData.temperatureC
    if (activityData.location) payload.location = activityData.location
    if (activityData.notes) payload.notes = activityData.notes

    return makeRequest(
      `/users/${userId}/activities?activityId=${activityId}`,
      {
        method: 'PUT',
        headers: createAuthHeaders(token, true),
        body: JSON.stringify(payload)
      },
      'Failed to update activity'
    )
  },

  async deleteActivity(userId, token, activityId) {
    return makeRequest(
      `/users/${userId}/activities?activityId=${activityId}`,
      {
        method: 'DELETE',
        headers: createAuthHeaders(token, false)
      },
      'Failed to delete activity'
    )
  },

  async getActivityStats(userId, token) {
    return makeRequest(
      `/users/${userId}/activities/stats`,
      {
        method: 'GET',
        headers: createAuthHeaders(token, false)
      },
      'Failed to fetch activity stats'
    )
  },

  async getActivityTimeline(userId, token, startDate, endDate) {
    return makeRequest(
      `/users/${userId}/activities/timeline?startDate=${startDate}&endDate=${endDate}`,
      {
        method: 'GET',
        headers: createAuthHeaders(token, false)
      },
      'Failed to fetch activity timeline'
    )
  }
}

