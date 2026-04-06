import React, { useState } from 'react';
import { Box, Card, CardContent, TextField, Button, CircularProgress, Alert, Typography, Grid, Paper } from '@mui/material';
import AutoAwesomeIcon from '@mui/icons-material/AutoAwesome';
import axiosInstance from '../api/axiosInstance';

/**
 * AI Assistant Component for symptom analysis and department suggestions
 * Provides intelligent recommendations for appropriate hospital departments
 */
const AiAssistant = () => {
  const [symptoms, setSymptoms] = useState('');
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  const examples = [
    { symptoms: 'fever, cold, cough', dept: 'Pulmonology', icon: '🫁' },
    { symptoms: 'chest pain, dizziness', dept: 'Cardiology', icon: '❤️' },
    { symptoms: 'skin rash, itching', dept: 'Dermatology', icon: '🩹' },
    { symptoms: 'severe headache, migraine', dept: 'Neurology', icon: '🧠' },
    { symptoms: 'bone pain, fracture', dept: 'Orthopedics', icon: '🦴' },
    { symptoms: 'stomach pain, nausea', dept: 'Gastroenterology', icon: '🍽️' },
  ];

  const handleSuggest = async () => {
    if (!symptoms.trim()) {
      setError('Please describe your symptoms');
      return;
    }

    setLoading(true);
    setError('');
    setResult(null);

    try {
      const response = await axiosInstance.post('/ai/suggest-department', {
        symptoms: symptoms.trim(),
      });

      if (response.data.success) {
        setResult(response.data.data);
      } else {
        setError(response.data.message || 'Failed to get suggestion');
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Error analyzing symptoms. Please try again.');
      console.error('Error:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleExampleClick = (exampleSymptoms) => {
    setSymptoms(exampleSymptoms);
    setError('');
    setResult(null);
  };

  const getConfidenceColor = (confidence) => {
    switch (confidence) {
      case 'HIGH':
        return '#4caf50';
      case 'MEDIUM':
        return '#ff9800';
      case 'LOW':
        return '#f44336';
      default:
        return '#2196f3';
    }
  };

  return (
    <Box sx={{ maxWidth: 900, mx: 'auto', py: 4 }}>
      <Card sx={{ borderRadius: 3, boxShadow: '0 8px 24px rgba(0,0,0,0.12)' }}>
        <CardContent sx={{ p: 4 }}>
          {/* Header */}
          <Box sx={{ display: 'flex', alignItems: 'center', mb: 3 }}>
            <AutoAwesomeIcon sx={{ fontSize: 32, color: '#2196f3', mr: 2 }} />
            <div>
              <Typography variant="h4" sx={{ fontWeight: 'bold', mb: 0.5 }}>
                Medical AI Assistant
              </Typography>
              <Typography variant="body2" sx={{ color: 'text.secondary' }}>
                Describe your symptoms and get department recommendations
              </Typography>
            </div>
          </Box>

          {/* Input Section */}
          <Box sx={{ mb: 4 }}>
            <TextField
              fullWidth
              multiline
              rows={4}
              placeholder="Example: chest pain, shortness of breath, dizziness"
              value={symptoms}
              onChange={(e) => {
                setSymptoms(e.target.value);
                setError('');
              }}
              variant="outlined"
              sx={{
                '& .MuiOutlinedInput-root': {
                  borderRadius: 2,
                  '&:hover fieldset': {
                    borderColor: '#2196f3',
                  },
                  '&.Mui-focused fieldset': {
                    borderColor: '#2196f3',
                  },
                },
              }}
            />
            <Box sx={{ mt: 2, display: 'flex', gap: 1, justifyContent: 'flex-end' }}>
              <Button
                variant="outlined"
                onClick={() => {
                  setSymptoms('');
                  setResult(null);
                  setError('');
                }}
                sx={{ textTransform: 'none' }}
              >
                Clear
              </Button>
              <Button
                variant="contained"
                onClick={handleSuggest}
                disabled={loading || !symptoms.trim()}
                sx={{
                  background: 'linear-gradient(45deg, #2196F3 30%, #21CBF3 90%)',
                  textTransform: 'none',
                  fontSize: '16px',
                  fontWeight: 'bold',
                  px: 4,
                }}
              >
                {loading ? <CircularProgress size={24} /> : 'Get Suggestion'}
              </Button>
            </Box>
          </Box>

          {/* Error Alert */}
          {error && (
            <Alert severity="error" sx={{ mb: 3, borderRadius: 2 }}>
              {error}
            </Alert>
          )}

          {/* Result Section */}
          {result && (
            <Paper
              sx={{
                p: 3,
                mb: 4,
                background: `linear-gradient(135deg, ${getConfidenceColor(result.confidence)}22 0%, ${getConfidenceColor(result.confidence)}11 100%)`,
                border: `2px solid ${getConfidenceColor(result.confidence)}`,
                borderRadius: 2,
              }}
            >
              <Typography variant="h6" sx={{ mb: 1, color: '#1976d2', fontWeight: 'bold' }}>
                Recommended Department
              </Typography>
              <Typography variant="h5" sx={{ mb: 2, fontWeight: 'bold', color: '#333' }}>
                {result.department}
              </Typography>
              <Box sx={{ mb: 2 }}>
                <Typography variant="body2" sx={{ color: 'text.secondary', mb: 0.5 }}>
                  Confidence Level:
                </Typography>
                <Box
                  sx={{
                    display: 'inline-block',
                    px: 2,
                    py: 0.5,
                    backgroundColor: getConfidenceColor(result.confidence),
                    color: 'white',
                    borderRadius: 1,
                    fontWeight: 'bold',
                    fontSize: '14px',
                  }}
                >
                  {result.confidence}
                </Box>
              </Box>
              <Typography variant="body2" sx={{ color: '#555', fontStyle: 'italic' }}>
                {result.reasoning}
              </Typography>
            </Paper>
          )}

          {/* Examples Section */}
          <Box>
            <Typography variant="subtitle2" sx={{ mb: 2, fontWeight: 'bold', color: 'text.secondary' }}>
              COMMON EXAMPLES
            </Typography>
            <Grid container spacing={2}>
              {examples.map((example, index) => (
                <Grid item xs={12} sm={6} key={index}>
                  <Paper
                    onClick={() => handleExampleClick(example.symptoms)}
                    sx={{
                      p: 2,
                      cursor: 'pointer',
                      borderRadius: 2,
                      border: '1px solid #e0e0e0',
                      transition: 'all 0.3s ease',
                      '&:hover': {
                        boxShadow: '0 4px 12px rgba(33, 150, 243, 0.2)',
                        borderColor: '#2196f3',
                        backgroundColor: '#f5f5f5',
                      },
                    }}
                  >
                    <Box sx={{ display: 'flex', alignItems: 'center' }}>
                      <Typography sx={{ fontSize: '24px', mr: 2 }}>
                        {example.icon}
                      </Typography>
                      <Box>
                        <Typography variant="body2" sx={{ color: '#666', mb: 0.5 }}>
                          {example.symptoms}
                        </Typography>
                        <Typography variant="caption" sx={{ fontWeight: 'bold', color: '#2196f3' }}>
                          → {example.dept}
                        </Typography>
                      </Box>
                    </Box>
                  </Paper>
                </Grid>
              ))}
            </Grid>
          </Box>
        </CardContent>
      </Card>
    </Box>
  );
};

export default AiAssistant;