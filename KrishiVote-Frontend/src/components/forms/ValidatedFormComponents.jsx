// Validated Form Components
import React from 'react';
import { Form, InputGroup, Alert } from 'react-bootstrap';

// Validated Input Component
export const ValidatedInput = ({
  name,
  label,
  error,
  isInvalid,
  isValid,
  required,
  helpText,
  className,
  type = 'text',
  placeholder,
  value,
  onChange,
  onBlur,
  disabled,
  readOnly,
  size,
  prepend,
  append,
  autoComplete,
  maxLength,
  min,
  max,
  step,
  ...props
}) => {
  const hasAddons = prepend || append;

  const inputElement = (
    <Form.Control
      type={type}
      name={name}
      value={value}
      onChange={onChange}
      onBlur={onBlur}
      placeholder={placeholder}
      disabled={disabled}
      readOnly={readOnly}
      size={size}
      isInvalid={isInvalid}
      isValid={isValid}
      autoComplete={autoComplete}
      maxLength={maxLength}
      min={min}
      max={max}
      step={step}
      {...props}
    />
  );

  return (
    <Form.Group className={className}>
      {label && (
        <Form.Label>
          {label}
          {required && <span className="text-danger ms-1">*</span>}
        </Form.Label>
      )}
      
      {hasAddons ? (
        <InputGroup hasValidation>
          {prepend && <InputGroup.Text>{prepend}</InputGroup.Text>}
          {inputElement}
          {append && <InputGroup.Text>{append}</InputGroup.Text>}
        </InputGroup>
      ) : (
        inputElement
      )}
      
      {error && <Form.Control.Feedback type="invalid">{error}</Form.Control.Feedback>}
      {helpText && !error && <Form.Text className="text-muted">{helpText}</Form.Text>}
    </Form.Group>
  );
};

// Validated Textarea Component
export const ValidatedTextarea = ({
  name,
  label,
  error,
  isInvalid,
  isValid,
  required,
  helpText,
  className,
  placeholder,
  value,
  onChange,
  onBlur,
  disabled,
  readOnly,
  rows = 3,
  maxLength,
  resize = true,
  ...props
}) => {
  return (
    <Form.Group className={className}>
      {label && (
        <Form.Label>
          {label}
          {required && <span className="text-danger ms-1">*</span>}
        </Form.Label>
      )}
      
      <Form.Control
        as="textarea"
        name={name}
        value={value}
        onChange={onChange}
        onBlur={onBlur}
        placeholder={placeholder}
        disabled={disabled}
        readOnly={readOnly}
        rows={rows}
        isInvalid={isInvalid}
        isValid={isValid}
        maxLength={maxLength}
        style={!resize ? { resize: 'none' } : undefined}
        {...props}
      />
      
      {error && <Form.Control.Feedback type="invalid">{error}</Form.Control.Feedback>}
      {helpText && !error && <Form.Text className="text-muted">{helpText}</Form.Text>}
      {maxLength && (
        <Form.Text className="text-muted text-end">
          {value.length}/{maxLength}
        </Form.Text>
      )}
    </Form.Group>
  );
};

// Validated Select Component
export const ValidatedSelect = ({
  name,
  label,
  error,
  isInvalid,
  isValid,
  required,
  helpText,
  className,
  value,
  onChange,
  onBlur,
  disabled,
  size,
  options,
  placeholder,
  ...props
}) => {
  return (
    <Form.Group className={className}>
      {label && (
        <Form.Label>
          {label}
          {required && <span className="text-danger ms-1">*</span>}
        </Form.Label>
      )}
      
      <Form.Select
        name={name}
        value={value}
        onChange={onChange}
        onBlur={onBlur}
        disabled={disabled}
        size={size}
        isInvalid={isInvalid}
        isValid={isValid}
        {...props}
      >
        {placeholder && <option value="">{placeholder}</option>}
        {options.map((option) => (
          <option 
            key={option.value} 
            value={option.value}
            disabled={option.disabled}
          >
            {option.label}
          </option>
        ))}
      </Form.Select>
      
      {error && <Form.Control.Feedback type="invalid">{error}</Form.Control.Feedback>}
      {helpText && !error && <Form.Text className="text-muted">{helpText}</Form.Text>}
    </Form.Group>
  );
};

// Validated Checkbox Component
export const ValidatedCheckbox = ({
  name,
  label,
  error,
  required,
  helpText,
  className,
  checked,
  onChange,
  onBlur,
  disabled,
  inline,
  ...props
}) => {
  return (
    <Form.Group className={className}>
      <Form.Check
        type="checkbox"
        name={name}
        label={
          <>
            {label}
            {required && <span className="text-danger ms-1">*</span>}
          </>
        }
        checked={checked}
        onChange={onChange}
        onBlur={onBlur}
        disabled={disabled}
        inline={inline}
        isInvalid={!!error}
        {...props}
      />
      
      {error && <div className="invalid-feedback d-block">{error}</div>}
      {helpText && !error && <Form.Text className="text-muted">{helpText}</Form.Text>}
    </Form.Group>
  );
};

// Validated Radio Group Component
export const ValidatedRadio = ({
  name,
  label,
  error,
  isInvalid,
  required,
  helpText,
  className,
  value,
  onChange,
  onBlur,
  disabled,
  options,
  inline,
  ...props
}) => {
  return (
    <Form.Group className={className}>
      {label && (
        <Form.Label>
          {label}
          {required && <span className="text-danger ms-1">*</span>}
        </Form.Label>
      )}
      
      {options.map((option) => (
        <Form.Check
          key={option.value}
          type="radio"
          name={name}
          id={`${name}-${option.value}`}
          label={option.label}
          value={option.value}
          checked={value === option.value}
          onChange={onChange}
          onBlur={onBlur}
          disabled={disabled || option.disabled}
          inline={inline}
          isInvalid={isInvalid}
          {...props}
        />
      ))}
      
      {error && <div className="invalid-feedback d-block">{error}</div>}
      {helpText && !error && <Form.Text className="text-muted">{helpText}</Form.Text>}
    </Form.Group>
  );
};

// File Upload Component
export const ValidatedFile = ({
  name,
  label,
  error,
  isInvalid,
  isValid,
  required,
  helpText,
  className,
  onChange,
  onBlur,
  disabled,
  accept,
  multiple,
  size,
  ...props
}) => {
  return (
    <Form.Group className={className}>
      {label && (
        <Form.Label>
          {label}
          {required && <span className="text-danger ms-1">*</span>}
        </Form.Label>
      )}
      
      <Form.Control
        type="file"
        name={name}
        onChange={onChange}
        onBlur={onBlur}
        disabled={disabled}
        accept={accept}
        multiple={multiple}
        size={size}
        isInvalid={isInvalid}
        isValid={isValid}
        {...props}
      />
      
      {error && <Form.Control.Feedback type="invalid">{error}</Form.Control.Feedback>}
      {helpText && !error && <Form.Text className="text-muted">{helpText}</Form.Text>}
    </Form.Group>
  );
};

// Form Error Alert Component
export const FormErrorAlert = ({
  errors,
  title = 'Please correct the following errors:',
  dismissible = true,
  onDismiss
}) => {
  if (!errors || (Array.isArray(errors) && errors.length === 0)) {
    return null;
  }

  const errorList = Array.isArray(errors) ? errors : [errors];

  return (
    <Alert variant="danger" dismissible={dismissible} onClose={onDismiss}>
      <Alert.Heading className="h6">{title}</Alert.Heading>
      {errorList.length === 1 ? (
        <p className="mb-0">{errorList[0]}</p>
      ) : (
        <ul className="mb-0">
          {errorList.map((error, index) => (
            <li key={index}>{error}</li>
          ))}
        </ul>
      )}
    </Alert>
  );
};

// Form Success Alert Component
export const FormSuccessAlert = ({
  message,
  title = 'Success!',
  dismissible = true,
  onDismiss
}) => {
  return (
    <Alert variant="success" dismissible={dismissible} onClose={onDismiss}>
      <Alert.Heading className="h6">{title}</Alert.Heading>
      <p className="mb-0">{message}</p>
    </Alert>
  );
};

export default {
  ValidatedInput,
  ValidatedTextarea,
  ValidatedSelect,
  ValidatedCheckbox,
  ValidatedRadio,
  ValidatedFile,
  FormErrorAlert,
  FormSuccessAlert
};
