import { API_BASE_URL } from './constantsUtils.js'

export const makeRequest = async (
    url,
    options = {},
    defaultErrorMessage = 'Request failed'
) => {
  try {
    const response = await fetch(`${API_BASE_URL}${url}`, options)
    const text = await response.text()
    const data = text ? (() => {
      try {
        return JSON.parse(text)
      } catch {
        return { message: text }
      }
    })() : null
    if (!response.ok) {
      return {
        success: false,
        message: data?.message || defaultErrorMessage
      }
    }
    return {
      success: true,
      data
    }
  } catch (error) {
    return {
      success: false,
      message: error?.message || 'Network error occurred'
    }
  }
}

export const createAuthHeaders = (token, includeContentType = false) => {
  const headers = {
    'Authorization': `Bearer ${token}`
  }
  
  if (includeContentType) {
    headers['Content-Type'] = 'application/json'
  }
  
  return headers
}

export const createJsonHeaders = () => ({
  'Content-Type': 'application/json'
})
