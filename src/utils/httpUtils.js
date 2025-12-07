const API_BASE_URL = import.meta.env.VITE_API_BASE_URL + '/api/v1'

export const makeRequest = async (url, options = {}, defaultErrorMessage = 'Request failed') => {
  try {
    const response = await fetch(`${API_BASE_URL}${url}`, options)
    
    const contentType = response.headers.get('content-type')
    const hasJsonContent = contentType && contentType.includes('application/json')
    const isNoContent = response.status === 204
    
    let data = null
    if (!isNoContent && hasJsonContent) {
      data = await response.json()
    } else if (!isNoContent) {
      const text = await response.text()
      if (text) {
        try {
          data = JSON.parse(text)
        } catch {
          data = { message: text }
        }
      }
    }

    if (!response.ok) {
      return {
        success: false,
        message: data?.message || defaultErrorMessage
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
