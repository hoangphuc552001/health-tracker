export const isValidEmail = (email) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  return emailRegex.test(email)
}

export const isValidNumber = (value) => {
  return !isNaN(value) && value !== '' && value !== null && value !== undefined
}


export const isEmpty = (value) => {
  if (value === null || value === undefined) return true
  if (typeof value === 'string') return value.trim() === ''
  if (Array.isArray(value)) return value.length === 0
  if (typeof value === 'object') return Object.keys(value).length === 0
  return false
}

export const validateRequiredFields = (data, requiredFields) => {
  const errors = {}
  
  requiredFields.forEach(field => {
    if (isEmpty(data[field])) {
      errors[field] = `${field} is required`
    }
  })
  
  return {
    isValid: Object.keys(errors).length === 0,
    errors
  }
}
