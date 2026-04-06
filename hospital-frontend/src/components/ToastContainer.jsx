import React, { useState, useCallback } from 'react';
import { Snackbar, Alert, Box } from '@mui/material';
import { registerToastCallbacks } from '../utils/toastUtils';

/**
 * Global Toast Notification Component
 * Provides centralized toast notifications for the entire application
 * Should be placed in the root layout/App component
 */
const ToastContainer = () => {
  const [toasts, setToasts] = useState([]);

  const showToast = useCallback((message, severity = 'info', autoHideDuration = 5000) => {
    const id = Date.now();
    setToasts(prev => [...prev, { id, message, severity, autoHideDuration }]);
  }, []);

  const removeToast = useCallback((id) => {
    setToasts(prev => prev.filter(t => t.id !== id));
  }, []);

  // Register callbacks globally
  React.useEffect(() => {
    registerToastCallbacks({
      success: (msg) => showToast(msg, 'success', 4000),
      error: (msg) => showToast(msg, 'error', 6000),
      warning: (msg) => showToast(msg, 'warning', 5000),
      info: (msg) => showToast(msg, 'info', 4000),
    });
  }, [showToast]);

  return (
    <Box sx={{ position: 'fixed', top: 16, right: 16, zIndex: 9999 }}>
      {toasts.map((toast) => (
        <Snackbar
          key={toast.id}
          open={true}
          autoHideDuration={toast.autoHideDuration}
          onClose={() => removeToast(toast.id)}
          sx={{ mb: 1 }}
        >
          <Alert
            onClose={() => removeToast(toast.id)}
            severity={toast.severity}
            sx={{
              width: '100%',
              boxShadow: '0 4px 12px rgba(0,0,0,0.15)',
              borderRadius: '8px',
            }}
          >
            {toast.message}
          </Alert>
        </Snackbar>
      ))}
    </Box>
  );
};

export default ToastContainer;
