// Validation Configurations for Different Entities

// User Registration Validation Config
export const userRegistrationValidation = {
  username: {
    required: 'Username is required',
    minLength: { value: 3, message: 'Username must be at least 3 characters' },
    maxLength: { value: 20, message: 'Username cannot exceed 20 characters' },
    pattern: { value: /^[a-zA-Z0-9_]+$/, message: 'Username can only contain letters, numbers, and underscores' }
  },
  email: {
    required: 'Email is required',
    email: 'Please enter a valid email address'
  },
  password: {
    required: 'Password is required',
    minLength: { value: 8, message: 'Password must be at least 8 characters' },
    pattern: { value: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/, message: 'Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character' }
  },
  confirmPassword: {
    required: 'Please confirm your password',
    custom: { validate: (value, formData) => value === formData.password || 'Passwords do not match', message: 'Passwords do not match' }
  },
  fullName: {
    required: 'Full name is required',
    minLength: { value: 2, message: 'Full name must be at least 2 characters' },
    maxLength: { value: 50, message: 'Full name cannot exceed 50 characters' }
  },
  phoneNumber: {
    required: 'Phone number is required',
    phone: 'Please enter a valid phone number'
  }
};

// User Login Validation Config
export const userLoginValidation = {
  usernameOrEmail: {
    required: 'Username or email is required'
  },
  password: {
    required: 'Password is required'
  }
};

// Farmer Registration Validation Config
export const farmerRegistrationValidation = {
  ...userRegistrationValidation,
  farmName: {
    required: 'Farm name is required',
    minLength: { value: 2, message: 'Farm name must be at least 2 characters' },
    maxLength: { value: 100, message: 'Farm name cannot exceed 100 characters' }
  },
  farmLocation: {
    required: 'Farm location is required',
    minLength: { value: 5, message: 'Farm location must be at least 5 characters' },
    maxLength: { value: 200, message: 'Farm location cannot exceed 200 characters' }
  },
  farmSize: {
    required: 'Farm size is required'
  },
  aadharNumber: {
    required: 'Aadhar number is required',
    aadhar: 'Please enter a valid 12-digit Aadhar number'
  },
  pinCode: {
    required: 'PIN code is required',
    pin: 'Please enter a valid 6-digit PIN code'
  },
  address: {
    required: 'Address is required',
    minLength: { value: 10, message: 'Address must be at least 10 characters' },
    maxLength: { value: 300, message: 'Address cannot exceed 300 characters' }
  }
};

// Crop Management Validation Config
export const cropValidation = {
  cropName: {
    required: { value: true, message: 'Crop name is required' },
    minLength: { value: 2, message: 'Crop name must be at least 2 characters' },
    maxLength: { value: 50, message: 'Crop name cannot exceed 50 characters' }
  },
  variety: {
    minLength: { value: 2, message: 'Variety name must be at least 2 characters' },
    maxLength: { value: 50, message: 'Variety name cannot exceed 50 characters' }
  },
  plantingDate: {
    required: { value: true, message: 'Planting date is required' },
    custom: {
      validate: (value) => {
        const date = new Date(value);
        const today = new Date();
        const maxDate = new Date();
        maxDate.setFullYear(today.getFullYear() + 1);
        
        if (date > maxDate) {
          return 'Planting date cannot be more than 1 year in the future';
        }
        return true;
      }
    }
  },
  harvestDate: {
    custom: {
      validate: (value, formData) => {
        if (!value) return true; // Optional field
        
        const harvestDate = new Date(value);
        const plantingDate = new Date(formData.plantingDate);
        
        if (harvestDate <= plantingDate) {
          return 'Harvest date must be after planting date';
        }
        return true;
      }
    }
  },
  area: {
    required: { value: true, message: 'Area is required' },
    min: { value: 0.01, message: 'Area must be at least 0.01 acres' },
    max: { value: 1000, message: 'Area cannot exceed 1000 acres' }
  },
  expectedYield: {
    min: { value: 0, message: 'Expected yield cannot be negative' },
    max: { value: 100000, message: 'Expected yield seems unrealistic' }
  },
  soilType: {
    required: { value: true, message: 'Soil type is required' }
  },
  irrigationType: {
    required: { value: true, message: 'Irrigation type is required' }
  }
};

// Poll Creation Validation Config
export const pollValidation = {
  question: {
    required: { value: true, message: 'Poll question is required' },
    minLength: { value: 10, message: 'Question must be at least 10 characters' },
    maxLength: { value: 500, message: 'Question cannot exceed 500 characters' }
  },
  description: {
    maxLength: { value: 1000, message: 'Description cannot exceed 1000 characters' }
  },
  category: {
    required: { value: true, message: 'Category is required' }
  },
  tags: {
    custom: {
      validate: (value) => {
        if (value && value.length > 10) {
          return 'Cannot have more than 10 tags';
        }
        return true;
      }
    }
  },
  startDate: {
    required: { value: true, message: 'Start date is required' },
    custom: {
      validate: (value) => {
        const startDate = new Date(value);
        const now = new Date();
        
        if (startDate < now) {
          return 'Start date cannot be in the past';
        }
        return true;
      }
    }
  },
  endDate: {
    required: { value: true, message: 'End date is required' },
    custom: {
      validate: (value, formData) => {
        const endDate = new Date(value);
        const startDate = new Date(formData.startDate);
        
        if (endDate <= startDate) {
          return 'End date must be after start date';
        }
        
        const maxDuration = 365 * 24 * 60 * 60 * 1000; // 1 year in milliseconds
        if (endDate.getTime() - startDate.getTime() > maxDuration) {
          return 'Poll duration cannot exceed 1 year';
        }
        
        return true;
      }
    }
  },
  options: {
    required: { value: true, message: 'Poll options are required' },
    custom: {
      validate: (value) => {
        if (!value || value.length < 2) {
          return 'Poll must have at least 2 options';
        }
        if (value.length > 10) {
          return 'Poll cannot have more than 10 options';
        }
        
        // Check for empty options
        const nonEmptyOptions = value.filter(option => option.trim() !== '');
        if (nonEmptyOptions.length < 2) {
          return 'Poll must have at least 2 non-empty options';
        }
        
        // Check for duplicate options
        const uniqueOptions = new Set(nonEmptyOptions.map(option => option.trim().toLowerCase()));
        if (uniqueOptions.size !== nonEmptyOptions.length) {
          return 'Poll options must be unique';
        }
        
        return true;
      }
    }
  }
};

// Contact Form Validation Config
export const contactValidation = {
  name: {
    required: { value: true, message: 'Name is required' },
    minLength: { value: 2, message: 'Name must be at least 2 characters' },
    maxLength: { value: 50, message: 'Name cannot exceed 50 characters' }
  },
  email: {
    required: { value: true, message: 'Email is required' },
    email: { value: true, message: 'Please enter a valid email address' }
  },
  subject: {
    required: { value: true, message: 'Subject is required' },
    minLength: { value: 5, message: 'Subject must be at least 5 characters' },
    maxLength: { value: 100, message: 'Subject cannot exceed 100 characters' }
  },
  message: {
    required: { value: true, message: 'Message is required' },
    minLength: { value: 10, message: 'Message must be at least 10 characters' },
    maxLength: { value: 1000, message: 'Message cannot exceed 1000 characters' }
  }
};

// Profile Update Validation Config
export const profileUpdateValidation = {
  fullName: {
    required: { value: true, message: 'Full name is required' },
    minLength: { value: 2, message: 'Full name must be at least 2 characters' },
    maxLength: { value: 50, message: 'Full name cannot exceed 50 characters' }
  },
  email: {
    required: { value: true, message: 'Email is required' },
    email: { value: true, message: 'Please enter a valid email address' }
  },
  phoneNumber: {
    required: { value: true, message: 'Phone number is required' },
    phone: { value: true, message: 'Please enter a valid phone number' }
  },
  bio: {
    maxLength: { value: 500, message: 'Bio cannot exceed 500 characters' }
  }
};

// Password Change Validation Config
export const passwordChangeValidation = {
  currentPassword: {
    required: { value: true, message: 'Current password is required' }
  },
  newPassword: {
    required: { value: true, message: 'New password is required' },
    minLength: { value: 8, message: 'Password must be at least 8 characters' },
    password: { value: true, message: 'Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character' },
    custom: {
      validate: (value, formData) => {
        if (value === formData.currentPassword) {
          return 'New password must be different from current password';
        }
        return true;
      }
    }
  },
  confirmNewPassword: {
    required: { value: true, message: 'Please confirm your new password' },
    custom: {
      validate: (value, formData) => {
        return value === formData.newPassword || 'Passwords do not match';
      }
    }
  }
};

// Search and Filter Validation Config
export const searchValidation = {
  query: {
    minLength: { value: 2, message: 'Search query must be at least 2 characters' },
    maxLength: { value: 100, message: 'Search query cannot exceed 100 characters' }
  },
  category: {
    // Optional field, no validation needed
  },
  dateFrom: {
    custom: {
      validate: (value, formData) => {
        if (!value) return true; // Optional field
        
        const fromDate = new Date(value);
        const toDate = new Date(formData.dateTo);
        
        if (formData.dateTo && fromDate > toDate) {
          return 'From date cannot be after to date';
        }
        return true;
      }
    }
  },
  dateTo: {
    custom: {
      validate: (value, formData) => {
        if (!value) return true; // Optional field
        
        const toDate = new Date(value);
        const fromDate = new Date(formData.dateFrom);
        
        if (formData.dateFrom && toDate < fromDate) {
          return 'To date cannot be before from date';
        }
        return true;
      }
    }
  }
};

// Export all validation configs
export const validationConfigs = {
  userRegistration: userRegistrationValidation,
  userLogin: userLoginValidation,
  farmerRegistration: farmerRegistrationValidation,
  crop: cropValidation,
  poll: pollValidation,
  contact: contactValidation,
  profileUpdate: profileUpdateValidation,
  passwordChange: passwordChangeValidation,
  search: searchValidation
};

export default validationConfigs;
