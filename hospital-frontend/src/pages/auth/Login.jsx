import React, { useState } from 'react';
import { Box, Button, TextField, Typography, Paper, Alert, Container, CircularProgress } from '@mui/material';
import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import * as yup from 'yup';
import { useAuth } from '../../context/AuthContext';
import { useNavigate, Link } from 'react-router-dom';
import LocalHospitalIcon from '@mui/icons-material/LocalHospital';
import { ROLES, hasRole } from '../../utils/roleHelpers';

const schema = yup.object({
  email: yup.string().email('Invalid email address').required('Email is required'),
  password: yup.string().required('Password is required').min(1, 'Password is required'),
}).required();

const Login = () => {
  const { register, handleSubmit, formState: { errors } } = useForm({
    resolver: yupResolver(schema),
    defaultValues: { 
      email: '',
      password: '' 
    }
  });
  const { login } = useAuth();
  const navigate = useNavigate();
  const [errorMsg, setErrorMsg] = useState('');
  const [loading, setLoading] = useState(false);

  const onSubmit = async (data) => {
    setLoading(true);
    setErrorMsg('');
    try {
      // Validate input
      if (!data.email?.trim()) throw new Error('Email is required');
      if (!data.password?.trim()) throw new Error('Password is required');

      const user = await login(data.email.trim().toLowerCase(), data.password);
      
      if (!user) {
        throw new Error('Login failed: No user data received');
      }

      // Route based on role
      if (user.roles && user.roles.length > 0) {
        const roles = Array.isArray(user.roles) 
          ? user.roles.map(r => typeof r === 'string' ? r : (r.toUpperCase ? r.toUpperCase() : r))
          : [];
        
        if (roles.includes('ADMIN')) {
          navigate('/admin/dashboard');
        } else if (roles.includes('DOCTOR')) {
          navigate('/doctor/dashboard');
        } else if (roles.includes('PATIENT')) {
          navigate('/patient/dashboard');
        } else {
          navigate('/patient/dashboard');
        }
      } else {
        setErrorMsg('No roles assigned. Please contact administrator.');
      }
    } catch (err) {
      const message = err.message || err.response?.data?.message || 'Login failed. Please check your credentials.';
      setErrorMsg(message);
      console.error('Login error:', err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Container component="main" maxWidth="xs">
      <Box sx={{ mt: 8, display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
        <LocalHospitalIcon color="primary" sx={{ fontSize: 40, mb: 1 }} />
        <Typography component="h1" variant="h5" fontWeight="bold">
          Smart Hospital Login
        </Typography>
        <Paper elevation={3} sx={{ mt: 3, p: 4, width: '100%' }}>
          {errorMsg && <Alert severity="error" sx={{ mb: 2 }}>{errorMsg}</Alert>}
          <Box component="form" onSubmit={handleSubmit(onSubmit)} noValidate>
            <TextField
              margin="normal"
              required
              fullWidth
              id="email"
              label="Email Address"
              autoComplete="email"
              autoFocus
              {...register('email')}
              error={!!errors.email}
              helperText={errors.email?.message}
              disabled={loading}
            />
            <TextField
              margin="normal"
              required
              fullWidth
              label="Password"
              type="password"
              id="password"
              autoComplete="current-password"
              {...register('password')}
              error={!!errors.password}
              helperText={errors.password?.message}
              disabled={loading}
            />
            <Button
              type="submit"
              fullWidth
              variant="contained"
              sx={{ mt: 3, mb: 2, height: 48 }}
              disabled={loading}
            >
              {loading ? <CircularProgress size={24} /> : 'Sign In'}
            </Button>
            <Box textAlign="center">
              <Link to="/register" style={{ textDecoration: 'none', color: '#1565C0' }}>
                Don't have an account? Sign Up
              </Link>
            </Box>
          </Box>
        </Paper>
      </Box>
    </Container>
  );
};

export default Login;
