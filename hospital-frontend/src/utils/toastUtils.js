/**
 * Toast Notification Utility
 * Provides centralized toast notification system for success, error, warning, and info messages
 * Works with Snackbar-based UI or can be extended for other notification libraries
 */

let toastCallbacks = {
  success: null,
  error: null,
  warning: null,
  info: null,
};

/**
 * Register toast callback functions
 * Should be called from a root component or layout
 */
export const registerToastCallbacks = (callbacks) => {
  toastCallbacks = { ...toastCallbacks, ...callbacks };
};

/**
 * Show success toast notification
 */
export const showSuccessToast = (message) => {
  if (toastCallbacks.success) {
    toastCallbacks.success(message);
  } else {
    console.log('✓ Success:', message);
  }
};

/**
 * Show error toast notification
 */
export const showErrorToast = (message) => {
  if (toastCallbacks.error) {
    toastCallbacks.error(message);
  } else {
    console.error('✗ Error:', message);
  }
};

/**
 * Show warning toast notification
 */
export const showWarningToast = (message) => {
  if (toastCallbacks.warning) {
    toastCallbacks.warning(message);
  } else {
    console.warn('⚠ Warning:', message);
  }
};

/**
 * Show info toast notification
 */
export const showInfoToast = (message) => {
  if (toastCallbacks.info) {
    toastCallbacks.info(message);
  } else {
    console.info('ℹ Info:', message);
  }
};
