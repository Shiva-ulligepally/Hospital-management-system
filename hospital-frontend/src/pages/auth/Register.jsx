import React, { useState } from 'react';
import { Box, Button, TextField, Typography, Paper, Alert, Container, CircularProgress, MenuItem } from '@mui/material';
import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import * as yup from 'yup';
import axiosInstance from '../../api/axiosInstance';
import { useNavigate, Link } from 'react-router-dom';
import LocalHospitalIcon from '@mui/icons-material/LocalHospital';

const schema = yup.object({
  fullName: yup.string().required('Full Name is required').min(2, 'Full Name must be at least 2 characters'),
  email: yup.string().email('Invalid email address').required('Email is required'),
  password: yup.string()
    .min(8, 'Password must be at least 8 characters')
    .matches(/^(?=.*[A-Z])(?=.*[0-9]).*$/, 'Password must contain at least 1 uppercase and 1 number')
    .required('Password is required'),
  phone: yup.string().min(10, 'Phone number must be at least 10 digits'),
  role: yup.string().required('Role is required'),
}).required();

const Register = () => {
  const { register, handleSubmit, formState: { errors } } = useForm({
    resolver: yupResolver(schema),
    defaultValues: { 
      fullName: '',
      email: '',
      password: '',
      phone: '',
      role: ''
    }
  });
  const navigate = useNavigate();
  const [errorMsg, setErrorMsg] = useState('');
  const [successMsg, setSuccessMsg] = useState('');
  const [loading, setLoading] = useState(false);

  const onSubmit = async (data) => {
    setLoading(true);
    setErrorMsg('');
    setSuccessMsg('');
    try {
      // Validate all required fields are present
      if (!data.fullName?.trim()) throw new Error('Full Name is required');
      if (!data.email?.trim()) throw new Error('Email is required');
      if (!data.password?.trim()) throw new Error('Password is required');
      if (!data.phone?.trim()) throw new Error('Phone number is required');
      if (!data.role?.trim()) throw new Error('Role is required');

      const payload = {
        fullName: data.fullName.trim(),
        email: data.email.trim().toLowerCase(),
        password: data.password,
        phone: data.phone.trim(),
        role: data.role.toUpperCase()
      };

      // Validate payload before sending
      if (payload.fullName.length < 2) throw new Error('Full Name must be at least 2 characters');
      if (payload.password.length < 8) throw new Error('Password must be at least 8 characters');
      if (payload.phone.length < 10) throw new Error('Phone number must be at least 10 digits');

      const response = await axiosInstance.post('/auth/register', payload);
      
      if (!response.data) {
        throw new Error('No response received from server');
      }

      const { success, message } = response.data;
      
      if (success || response.status === 200) {
        setSuccessMsg(message || 'Registration successful! Redirecting to login...');
        setTimeout(() => navigate('/login'), 2000);
      } else {
        throw new Error(message || 'Registration failed. Please try again.');
      }
    } catch (err) {
      let errorMessage = 'Registration failed. Please try again.';
      
      if (err.response?.data?.message) {
        errorMessage = err.response.data.message;
      } else if (err.response?.data?.errors) {
        const fieldErrors = Object.values(err.response.data.errors).join(', ');
        errorMessage = `Validation error: ${fieldErrors}`;
      } else if (err.message) {
        errorMessage = err.message;
      }
      
      setErrorMsg(errorMessage);
      console.error('Registration error:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Container component="main" maxWidth="xs">
      <Box sx={{ mt: 8, mb: 8, display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
        <LocalHospitalIcon color="primary" sx={{ fontSize: 40, mb: 1 }} />
        <Typography component="h1" variant="h5" fontWeight="bold">
          Create Hospital Account
        </Typography>
        <Paper elevation={3} sx={{ mt: 3, p: 4, width: '100%' }}>
          {errorMsg && <Alert severity="error" sx={{ mb: 2 }}>{errorMsg}</Alert>}
          {successMsg && <Alert severity="success" sx={{ mb: 2 }}>{successMsg}</Alert>}
          <Box component="form" onSubmit={handleSubmit(onSubmit)} noValidate>
            <TextField
              margin="normal"
              required
              fullWidth
              label="Full Name"
              {...register('fullName')}
              error={!!errors.fullName}
              helperText={errors.fullName?.message}
              disabled={loading}
            />
            <TextField
              margin="normal"
              required
              fullWidth
              label="Email Address"
              placeholder="email@example.com"
              {...register('email')}
              error={!!errors.email}
              helperText={errors.email?.message}
              disabled={loading}
            />
            <TextField
              margin="normal"
              required
              fullWidth
              label="Phone Number"
              placeholder="10-digit phone number"
              {...register('phone')}
              error={!!errors.phone}
              helperText={errors.phone?.message || 'minimum 10 digits'}
              disabled={loading}
            />
            <TextField
              margin="normal"
              required
              fullWidth
              label="Password"
              type="password"
              placeholder="Min 8 chars, 1 uppercase, 1 number"
              {...register('password')}
              error={!!errors.password}
              helperText={errors.password?.message}
              disabled={loading}
            />
            <TextField
              margin="normal"
              select
              required
              fullWidth
              label="Register As"
              {...register('role')}
              error={!!errors.role}
              helperText={errors.role?.message}
              disabled={loading}
            >
              <MenuItem value="PATIENT">Patient</MenuItem>
              <MenuItem value="DOCTOR">Doctor</MenuItem>
            </TextField>

            <Button
              type="submit"
              fullWidth
              variant="contained"
              sx={{ mt: 3, mb: 2, height: 48 }}
              disabled={loading}
            >
              {loading ? <CircularProgress size={24} /> : 'Sign Up'}
            </Button>
            <Box textAlign="center">
              <Link to="/login" style={{ textDecoration: 'none', color: '#1565C0' }}>
                Already have an account? Sign In
              </Link>
            </Box>
          </Box>
        </Paper>
      </Box>
    </Container>
  );
};

export default Register;
