// Custom Form Hook with Validation
import { useState, useCallback, useRef } from 'react';
import { validateField, validateForm } from './validation';

export function useForm(
  initialValues,
  validationConfig,
  options = {}
) {
  const {
    validateOnChange = true,
    validateOnBlur = true,
    resetOnSubmit = false,
    onSubmit,
    onValidationError
  } = options;

  const initialValuesRef = useRef(initialValues);
  
  const [formState, setFormState] = useState({
    values: initialValues,
    errors: {},
    touched: {},
    isSubmitting: false,
    isValid: true,
    isDirty: false,
  });

  // Helper to check if form is dirty
  const checkIsDirty = useCallback((values) => {
    return Object.keys(values).some(
      key => values[key] !== initialValuesRef.current[key]
    );
  }, []);

  // Helper to check if form is valid
  const checkIsValid = useCallback((errors) => {
    return Object.keys(errors).length === 0;
  }, []);

  // Set field value
  const setFieldValue = useCallback((field, value) => {
    setFormState(prev => {
      const newValues = { ...prev.values, [field]: value };
      const isDirty = checkIsDirty(newValues);
      
      let newErrors = prev.errors;
      
      // Validate field if validateOnChange is enabled
      if (validateOnChange && validationConfig) {
        const fieldError = validateField(field, value, validationConfig);
        newErrors = {
          ...prev.errors,
          [field]: fieldError || undefined
        };

        // Remove undefined errors
        if (!fieldError) {
          const { [field]: removed, ...rest } = newErrors;
          newErrors = rest;
        }
      }
      
      return {
        ...prev,
        values: newValues,
        errors: newErrors,
        isDirty,
        isValid: checkIsValid(newErrors)
      };
    });
  }, [validateOnChange, validationConfig, checkIsDirty, checkIsValid]);

  // Set field error
  const setFieldError = useCallback((field, error) => {
    setFormState(prev => {
      const newErrors = error 
        ? { ...prev.errors, [field]: error }
        : Object.fromEntries(
            Object.entries(prev.errors).filter(([key]) => key !== field)
          );
      
      return {
        ...prev,
        errors: newErrors,
        isValid: checkIsValid(newErrors)
      };
    });
  }, [checkIsValid]);

  // Set field touched
  const setFieldTouched = useCallback((field, touched = true) => {
    setFormState(prev => ({
      ...prev,
      touched: { ...prev.touched, [field]: touched }
    }));
  }, []);

  // Handle input change
  const handleChange = useCallback((e) => {
    const { name, value, type } = e.target;
    
    let processedValue = value;
    
    // Handle different input types
    if (type === 'checkbox') {
      processedValue = e.target.checked;
    } else if (type === 'number') {
      processedValue = value === '' ? '' : Number(value);
    } else if (type === 'file') {
      processedValue = e.target.files;
    }
    
    setFieldValue(name, processedValue);
  }, [setFieldValue]);

  // Handle input blur
  const handleBlur = useCallback((e) => {
    const { name, value } = e.target;
    
    setFieldTouched(name, true);
    
    // Validate field on blur if enabled
    if (validateOnBlur && validationConfig) {
      const fieldError = validateField(name, value, validationConfig, formState.values);
      setFieldError(name, fieldError);
    }
  }, [validateOnBlur, validationConfig, formState.values, setFieldTouched, setFieldError]);

  // Validate single field
  const validateSingleField = useCallback((field) => {
    if (!validationConfig) return true;
    
    const value = formState.values[field];
    const error = validateField(field, value, validationConfig, formState.values);
    
    setFieldError(field, error);
    setFieldTouched(field, true);
    
    return !error;
  }, [validationConfig, formState.values, setFieldError, setFieldTouched]);

  // Validate all fields
  const validateAllFields = useCallback(() => {
    if (!validationConfig) return true;
    
    const errors = validateForm(formState.values, validationConfig);
    
    // Mark all fields as touched
    const allTouched = Object.keys(formState.values).reduce(
      (acc, key) => ({ ...acc, [key]: true }),
      {}
    );
    
    setFormState(prev => ({
      ...prev,
      errors,
      touched: allTouched,
      isValid: checkIsValid(errors)
    }));
    
    const isValid = Object.keys(errors).length === 0;
    
    if (!isValid && onValidationError) {
      onValidationError(errors);
    }
    
    return isValid;
  }, [validationConfig, formState.values, checkIsValid, onValidationError]);

  // Handle form submission
  const handleSubmit = useCallback(async (e) => {
    e.preventDefault();
    
    // Validate all fields
    const isValid = validateAllFields();
    
    if (!isValid) {
      return false;
    }
    
    setFormState(prev => ({ ...prev, isSubmitting: true }));
    
    try {
      if (onSubmit) {
        await onSubmit(formState.values);
      }
      
      if (resetOnSubmit) {
        resetForm();
      }
      
      return true;
    } catch (error) {
      console.error('Form submission error:', error);
      return false;
    } finally {
      setFormState(prev => ({ ...prev, isSubmitting: false }));
    }
  }, [validateAllFields, onSubmit, formState.values, resetOnSubmit]);

  // Reset form
  const resetForm = useCallback((newValues) => {
    const resetValues = newValues ? { ...initialValues, ...newValues } : initialValues;
    
    setFormState({
      values: resetValues,
      errors: {},
      touched: {},
      isSubmitting: false,
      isValid: true,
      isDirty: false,
    });
    
    if (newValues) {
      initialValuesRef.current = resetValues;
    }
  }, [initialValues]);

  // Clear errors
  const clearErrors = useCallback(() => {
    setFormState(prev => ({
      ...prev,
      errors: {},
      isValid: true
    }));
  }, []);

  // Clear form
  const clearForm = useCallback(() => {
    const clearedValues = Object.keys(initialValues).reduce(
      (acc, key) => ({
        ...acc,
        [key]: typeof initialValues[key] === 'string' ? '' : 
               typeof initialValues[key] === 'number' ? 0 :
               typeof initialValues[key] === 'boolean' ? false :
               Array.isArray(initialValues[key]) ? [] :
               null
      }),
      {}
    );
    
    setFormState({
      values: clearedValues,
      errors: {},
      touched: {},
      isSubmitting: false,
      isValid: true,
      isDirty: true,
    });
  }, [initialValues]);

  // Set submitting state
  const setSubmitting = useCallback((isSubmitting) => {
    setFormState(prev => ({ ...prev, isSubmitting }));
  }, []);

  // Get field props helper
  const getFieldProps = useCallback((field) => {
    const fieldName = field;
    const value = formState.values[field];
    const error = formState.errors[field];
    const touched = formState.touched[field];
    
    return {
      name: fieldName,
      value: value ?? '',
      onChange: handleChange,
      onBlur: handleBlur,
      error: touched ? error : undefined,
      isInvalid: touched && !!error,
      isValid: touched && !error,
    };
  }, [formState.values, formState.errors, formState.touched, handleChange, handleBlur]);

  return {
    values: formState.values,
    errors: formState.errors,
    touched: formState.touched,
    isSubmitting: formState.isSubmitting,
    isValid: formState.isValid,
    isDirty: formState.isDirty,
    setFieldValue,
    setFieldError,
    setFieldTouched,
    handleChange,
    handleBlur,
    handleSubmit,
    resetForm,
    clearErrors,
    clearForm,
    setSubmitting,
    validateField: validateSingleField,
    validateAllFields,
    getFieldProps,
  };
}

// Default export
export default useForm;
