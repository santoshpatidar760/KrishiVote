// Form Validation Utilities

// Common validation patterns
export const VALIDATION_PATTERNS = {
  EMAIL: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
  PHONE: /^[6-9]\d{9}$/,
  AADHAR: /^\d{4}\s?\d{4}\s?\d{4}$/,
  PIN: /^\d{6}$/,
  PASSWORD: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/,
  NAME: /^[a-zA-Z\s]{2,50}$/,
  USERNAME: /^[a-zA-Z0-9_]{3,20}$/
};

// Common validation messages
export const VALIDATION_MESSAGES = {
  REQUIRED: 'This field is required',
  EMAIL: 'Please enter a valid email address',
  PHONE: 'Please enter a valid 10-digit mobile number',
  AADHAR: 'Please enter a valid 12-digit Aadhar number',
  PIN: 'Please enter a valid 6-digit PIN code',
  PASSWORD: 'Password must be at least 8 characters with uppercase, lowercase, number and special character',
  NAME: 'Name should contain only letters and spaces (2-50 characters)',
  USERNAME: 'Username should be 3-20 characters with letters, numbers and underscore only',
  MIN_LENGTH: (min) => `Minimum ${min} characters required`,
  MAX_LENGTH: (max) => `Maximum ${max} characters allowed`,
  MATCH: (field) => `Must match ${field}`,
  NUMERIC: 'Please enter a valid number',
  POSITIVE: 'Please enter a positive number',
  RANGE: (min, max) => `Value must be between ${min} and ${max}`
};

// Validation function
export const validateField = (value, rules, allValues) => {
  const errors = [];

  // Required validation
  if (rules.required) {
    const isEmpty = value === null || value === undefined || value === '' || 
                   (Array.isArray(value) && value.length === 0);
    if (isEmpty) {
      const message = typeof rules.required === 'string' ? rules.required : VALIDATION_MESSAGES.REQUIRED;
      errors.push(message);
      return errors; // If required and empty, no need to check other rules
    }
  }

  // Skip other validations if value is empty and not required
  if (!value && value !== 0) {
    return errors;
  }

  // String validations
  const stringValue = String(value);

  // Min length validation
  if (rules.minLength && stringValue.length < rules.minLength.value) {
    errors.push(rules.minLength.message);
  }

  // Max length validation
  if (rules.maxLength && stringValue.length > rules.maxLength.value) {
    errors.push(rules.maxLength.message);
  }

  // Pattern validation
  if (rules.pattern && !rules.pattern.value.test(stringValue)) {
    errors.push(rules.pattern.message);
  }

  // Email validation
  if (rules.email && !VALIDATION_PATTERNS.EMAIL.test(stringValue)) {
    const message = typeof rules.email === 'string' ? rules.email : VALIDATION_MESSAGES.EMAIL;
    errors.push(message);
  }

  // Phone validation
  if (rules.phone && !VALIDATION_PATTERNS.PHONE.test(stringValue.replace(/\s/g, ''))) {
    const message = typeof rules.phone === 'string' ? rules.phone : VALIDATION_MESSAGES.PHONE;
    errors.push(message);
  }

  // Aadhar validation
  if (rules.aadhar && !VALIDATION_PATTERNS.AADHAR.test(stringValue.replace(/\s/g, ''))) {
    const message = typeof rules.aadhar === 'string' ? rules.aadhar : VALIDATION_MESSAGES.AADHAR;
    errors.push(message);
  }

  // PIN validation
  if (rules.pin && !VALIDATION_PATTERNS.PIN.test(stringValue)) {
    const message = typeof rules.pin === 'string' ? rules.pin : VALIDATION_MESSAGES.PIN;
    errors.push(message);
  }

  // Custom validation
  if (rules.custom) {
    const result = rules.custom.validate(value);
    if (result !== true) {
      const message = typeof result === 'string' ? result : rules.custom.message;
      errors.push(message);
    }
  }

  return errors;
};

// Validate entire form
export const validateForm = (formData, validationRules) => {
  const errors = {};

  Object.keys(validationRules).forEach(fieldName => {
    const fieldErrors = validateField(formData[fieldName], validationRules[fieldName], formData);
    if (fieldErrors.length > 0) {
      errors[fieldName] = fieldErrors;
    }
  });

  return errors;
};

// Check if form has errors
export const hasFormErrors = (errors) => {
  return Object.keys(errors).length > 0;
};

// Get first error for a field
export const getFieldError = (errors, fieldName) => {
  return errors[fieldName] && errors[fieldName].length > 0 ? errors[fieldName][0] : null;
};

// Common validation rule sets
export const COMMON_VALIDATIONS = {
  EMAIL: {
    required: true,
    email: true
  },
  PASSWORD: {
    required: true,
    minLength: { value: 8, message: VALIDATION_MESSAGES.MIN_LENGTH(8) },
    pattern: { value: VALIDATION_PATTERNS.PASSWORD, message: VALIDATION_MESSAGES.PASSWORD }
  },
  NAME: {
    required: true,
    pattern: { value: VALIDATION_PATTERNS.NAME, message: VALIDATION_MESSAGES.NAME }
  },
  PHONE: {
    required: true,
    phone: true
  },
  AADHAR: {
    aadhar: true
  },
  PIN: {
    required: true,
    pin: true
  },
  USERNAME: {
    required: true,
    pattern: { value: VALIDATION_PATTERNS.USERNAME, message: VALIDATION_MESSAGES.USERNAME }
  }
};

// Specific validation functions
export const validateEmail = (email) => {
  return VALIDATION_PATTERNS.EMAIL.test(email);
};

export const validatePhone = (phone) => {
  return VALIDATION_PATTERNS.PHONE.test(phone.replace(/\s/g, ''));
};

export const validateAadhar = (aadhar) => {
  return VALIDATION_PATTERNS.AADHAR.test(aadhar.replace(/\s/g, ''));
};

export const validatePassword = (password) => {
  return VALIDATION_PATTERNS.PASSWORD.test(password);
};

// Password strength checker
export const getPasswordStrength = (password) => {
  let score = 0;
  
  if (password.length >= 8) score++;
  if (password.length >= 12) score++;
  if (/[a-z]/.test(password)) score++;
  if (/[A-Z]/.test(password)) score++;
  if (/\d/.test(password)) score++;
  if (/[@$!%*?&]/.test(password)) score++;
  
  if (score <= 2) return { strength: 'weak', score };
  if (score <= 4) return { strength: 'medium', score };
  if (score <= 5) return { strength: 'strong', score };
  return { strength: 'very-strong', score };
};

// Form data sanitization
export const sanitizeFormData = (data) => {
  const sanitized = {};
  
  Object.keys(data).forEach(key => {
    const value = data[key];
    if (typeof value === 'string') {
      sanitized[key] = value.trim();
    } else {
      sanitized[key] = value;
    }
  });
  
  return sanitized;
};

// Format functions for display
export const formatters = {
  phone: (phone) => {
    const cleaned = phone.replace(/\D/g, '');
    if (cleaned.length === 10) {
      return `${cleaned.slice(0, 5)} ${cleaned.slice(5)}`;
    }
    return phone;
  },
  
  aadhar: (aadhar) => {
    const cleaned = aadhar.replace(/\D/g, '');
    if (cleaned.length === 12) {
      return `${cleaned.slice(0, 4)} ${cleaned.slice(4, 8)} ${cleaned.slice(8)}`;
    }
    return aadhar;
  },
  
  pin: (pin) => {
    return pin.replace(/\D/g, '').slice(0, 6);
  }
};

export default {
  validateField,
  validateForm,
  hasFormErrors,
  getFieldError,
  VALIDATION_PATTERNS,
  VALIDATION_MESSAGES,
  COMMON_VALIDATIONS,
  validateEmail,
  validatePhone,
  validateAadhar,
  validatePassword,
  getPasswordStrength,
  sanitizeFormData,
  formatters
};
