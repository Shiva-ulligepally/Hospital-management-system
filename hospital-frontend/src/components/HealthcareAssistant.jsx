import React, { useState, useRef, useEffect } from 'react';
import {
  Container,
  Box,
  Card,
  CardContent,
  TextField,
  Button,
  CircularProgress,
  Alert,
  Typography,
  Grid,
  Chip,
  Paper,
  Divider,
  List,
  ListItem,
  ListItemText,
  Stack,
  IconButton,
} from '@mui/material';
import SendIcon from '@mui/icons-material/Send';
import RestartAltIcon from '@mui/icons-material/RestartAlt';
import DeleteIcon from '@mui/icons-material/Delete';
import HealthAndSafetyIcon from '@mui/icons-material/HealthAndSafety';
import axiosInstance from '../api/axiosInstance';
import { showSuccessToast, showErrorToast } from '../utils/toastUtils';

/**
 * Enhanced Healthcare AI Assistant Component
 * Features:
 * - Chat-style interface with message history
 * - Loading spinner and proper error handling
 * - Common symptom suggestions
 * - Two-panel split layout (Input on left, Response on right)
 * - Modern, responsive design with healthcare theme
 * - Improved form UX (auto-focus, clear input after submit)
 * - Toast notifications for feedback
 */
const HealthcareAssistant = () => {
  // State Management
  const [symptoms, setSymptoms] = useState('');
  const [department, setDepartment] = useState('');
  const [query, setQuery] = useState('');
  const [response, setResponse] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [chatHistory, setChatHistory] = useState([]);
  const textFieldRef = useRef(null);

  // Common departments
  const commonDepartments = [
    'Cardiology',
    'Dermatology',
    'Orthopedics',
    'Neurology',
    'Gastroenterology',
    'Pulmonology',
    'General Medicine',
  ];

  // Common symptoms for quick suggestions
  const commonSymptoms = [
    { label: 'Fever', icon: '🤒' },
    { label: 'Cold', icon: '❄️' },
    { label: 'Headache', icon: '🤕' },
    { label: 'Stomach Pain', icon: '🤢' },
  ];

  // Auto-focus on mount
  useEffect(() => {
    textFieldRef.current?.focus();
  }, []);

  // Auto-resize textarea based on content
  const handleTextAreaChange = (e) => {
    const field = e.target;
    field.style.height = 'auto';
    field.style.height = Math.min(field.scrollHeight, 200) + 'px';
  };

  // Handle department selection
  const handleDepartmentSelect = (dept) => {
    setDepartment(dept === department ? '' : dept);
  };

  // Handle symptom suggestion click
  const handleSymptomClick = (symptom) => {
    setSymptoms(prev => {
      if (prev.includes(symptom)) {
        return prev.replace(symptom + ', ', '').replace(', ' + symptom, '').replace(symptom, '');
      }
      return prev ? prev + ', ' + symptom : symptom;
    });
    setError(null);
  };

  // Handle form submission
  const handleSubmit = async (e) => {
    e.preventDefault();
    
    // Validate input
    if (!symptoms && !department && !query) {
      setError('Please provide at least one input: symptoms, department, or a general query');
      showErrorToast('Please provide at least one input');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const payload = {
        symptoms: symptoms.trim() || null,
        departmentName: department.trim() || null,
        userQuery: query.trim() || null,
      };

      const res = await axiosInstance.post('/ai/healthcare/process', payload);

      if (res.data && res.data.success) {
        setResponse(res.data.data);
        
        // Add to chat history
        const historyEntry = {
          id: Date.now(),
          input: { symptoms, department, query },
          response: res.data.data,
          timestamp: new Date().toLocaleTimeString(),
        };
        setChatHistory(prev => [historyEntry, ...prev]);
        
        showSuccessToast('Health information generated successfully!');
        
        // Clear inputs
        setSymptoms('');
        setDepartment('');
        setQuery('');
        textFieldRef.current?.focus();
      } else {
        const errorMsg = res.data?.message || res.data?.error || 'Failed to process request';
        setError(errorMsg);
        showErrorToast(errorMsg);
      }
    } catch (err) {
      const errorMsg = err.response?.data?.message || 
                      err.response?.data?.error || 
                      err.message || 
                      'Error processing request. Please try again.';
      setError(errorMsg);
      showErrorToast(errorMsg);
      console.error('API Error:', err);
    } finally {
      setLoading(false);
    }
  };

  // Handle reset
  const handleReset = () => {
    setSymptoms('');
    setDepartment('');
    setQuery('');
    setResponse(null);
    setError(null);
    textFieldRef.current?.focus();
  };

  // Clear chat history
  const clearChatHistory = () => {
    setChatHistory([]);
    showSuccessToast('Chat history cleared');
  };

  // Load previous chat entry
  const loadChatEntry = (entry) => {
    setResponse(entry.response);
    setSymptoms(entry.input.symptoms || '');
    setDepartment(entry.input.department || '');
    setQuery(entry.input.query || '');
  };

  // Get color for urgency level
  const getUrgencyColor = (urgency) => {
    if (!urgency) return 'default';
    switch (urgency.toLowerCase()) {
      case 'high':
        return 'error';
      case 'medium':
        return 'warning';
      case 'low':
        return 'success';
      default:
        return 'default';
    }
  };

  // Get image URL for unsplash
  const getImageUrl = (keyword) => {
    if (!keyword) return 'https://images.unsplash.com/photo-1576091160550-2173dba999ef?w=400&h=300&fit=crop';
    return `https://images.unsplash.com/search?query=${encodeURIComponent(keyword)}&w=400&h=300&fit=crop`;
  };

  return (
    <Container maxWidth="xxl" sx={{ py: 3 }}>
      {/* Header */}
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 4, gap: 2 }}>
        <HealthAndSafetyIcon sx={{ fontSize: 40, color: '#1976d2' }} />
        <Box>
          <Typography variant="h4" sx={{ fontWeight: 'bold', color: '#1a1a1a', mb: 0.5 }}>
            Healthcare AI Assistant
          </Typography>
          <Typography variant="body2" sx={{ color: 'text.secondary' }}>
            Get personalized health information and department recommendations
          </Typography>
        </Box>
      </Box>

      <Grid container spacing={3}>
        {/* Input Panel */}
        <Grid item xs={12} md={5} lg={4}>
          <Box sx={{ position: 'sticky', top: 20 }}>
            <Card
              elevation={3}
              sx={{
                borderRadius: 3,
                background: 'linear-gradient(135deg, #ffffff 0%, #f5f5f5 100%)',
                boxShadow: '0 8px 24px rgba(0,0,0,0.1)',
              }}
            >
              <CardContent sx={{ p: 3 }}>
                <Typography variant="h6" sx={{ fontWeight: 'bold', mb: 2, color: '#1976d2' }}>
                  � Tell Me About Your Health
                </Typography>
                <Typography variant="caption" sx={{ color: 'text.secondary', mb: 2, display: 'block' }}>
                  Type in natural English. I'll understand and provide personalized advice.
                </Typography>

                <Box component="form" onSubmit={handleSubmit} sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
                  {/* Symptoms Field */}
                  <Box>
                    <TextField
                      inputRef={textFieldRef}
                      label="Symptoms"
                      multiline
                      minRows={3}
                      maxRows={8}
                      value={symptoms}
                      onChange={(e) => {
                        setSymptoms(e.target.value);
                        handleTextAreaChange(e);
                        setError(null);
                      }}
                      placeholder="e.g., fever, cough, body aches"
                      fullWidth
                      variant="outlined"
                      disabled={loading}
                      sx={{
                        '& .MuiOutlinedInput-root': {
                          borderRadius: 2,
                          '&:hover fieldset': { borderColor: '#1976d2' },
                          '&.Mui-focused fieldset': { borderColor: '#1976d2' },
                        },
                      }}
                    />
                  </Box>

                  {/* Common Symptoms Chips */}
                  <Box>
                    <Typography variant="subtitle2" sx={{ mb: 1, fontWeight: 'bold', color: '#666' }}>
                      Quick Add:
                    </Typography>
                    <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1 }}>
                      {commonSymptoms.map((symptom) => (
                        <Chip
                          key={symptom.label}
                          icon={<span>{symptom.icon}</span>}
                          label={symptom.label}
                          onClick={() => handleSymptomClick(symptom.label)}
                          variant={symptoms.includes(symptom.label) ? 'filled' : 'outlined'}
                          color={symptoms.includes(symptom.label) ? 'primary' : 'default'}
                          disabled={loading}
                          sx={{ cursor: 'pointer' }}
                        />
                      ))}
                    </Box>
                  </Box>

                  {/* Department Selection */}
                  <Box>
                    <Typography variant="subtitle2" sx={{ mb: 1, fontWeight: 'bold', color: '#666' }}>
                      Select Department (Optional)
                    </Typography>
                    <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1 }}>
                      {commonDepartments.map((dept) => (
                        <Chip
                          key={dept}
                          label={dept}
                          onClick={() => handleDepartmentSelect(dept)}
                          color={department === dept ? 'primary' : 'default'}
                          variant={department === dept ? 'filled' : 'outlined'}
                          disabled={loading}
                          sx={{ cursor: 'pointer' }}
                        />
                      ))}
                    </Box>
                  </Box>

                  {/* Natural Language Query Field */}
                  <TextField
                    label="Describe your problem in simple English"
                    multiline
                    rows={2}
                    value={query}
                    onChange={(e) => {
                      setQuery(e.target.value);
                      handleTextAreaChange(e);
                      setError(null);
                    }}
                    placeholder="Example: I have fever and headache since yesterday"
                    fullWidth
                    variant="outlined"
                    disabled={loading}
                    sx={{
                      '& .MuiOutlinedInput-root': {
                        borderRadius: 2,
                        '&:hover fieldset': { borderColor: '#1976d2' },
                        '&.Mui-focused fieldset': { borderColor: '#1976d2' },
                      },
                    }}
                  />

                  {/* Error Alert */}
                  {error && (
                    <Alert
                      severity="error"
                      sx={{
                        borderRadius: 2,
                        backgroundColor: '#ffebee',
                        color: '#c62828',
                        '& .MuiAlert-icon': { color: '#c62828' },
                      }}
                    >
                      {error}
                    </Alert>
                  )}

                  {/* Action Buttons */}
                  <Box sx={{ display: 'flex', gap: 1 }}>
                    <Button
                      type="submit"
                      fullWidth
                      variant="contained"
                      disabled={loading || (!symptoms && !department && !query)}
                      startIcon={loading ? <CircularProgress size={20} color="inherit" /> : <SendIcon />}
                      sx={{
                        background: 'linear-gradient(45deg, #1976d2 30%, #21cbf3 90%)',
                        fontWeight: 'bold',
                        textTransform: 'none',
                        fontSize: '15px',
                        py: 1.5,
                        borderRadius: 2,
                        transition: 'all 0.3s ease',
                        '&:hover:not(:disabled)': {
                          boxShadow: '0 6px 20px rgba(25, 118, 210, 0.4)',
                          transform: 'translateY(-2px)',
                        },
                        '&:disabled': {
                          background: '#ccc',
                        },
                      }}
                    >
                      {loading ? 'Analyzing your symptoms...' : 'Get Health Advice'}
                    </Button>
                    <Button
                      type="button"
                      variant="outlined"
                      onClick={handleReset}
                      startIcon={<RestartAltIcon />}
                      disabled={loading}
                      sx={{
                        borderRadius: 2,
                        textTransform: 'none',
                        fontWeight: 'bold',
                      }}
                    >
                      Reset
                    </Button>
                  </Box>
                </Box>
              </CardContent>
            </Card>

            {/* Chat History - Sidebar */}
            {chatHistory.length > 0 && (
              <Card
                elevation={2}
                sx={{
                  mt: 3,
                  borderRadius: 3,
                  background: 'linear-gradient(135deg, #f0f7ff 0%, #fff9e6 100%)',
                }}
              >
                <CardContent sx={{ p: 2 }}>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
                    <Typography variant="subtitle1" sx={{ fontWeight: 'bold' }}>
                      📜 Chat History
                    </Typography>
                    <IconButton
                      size="small"
                      onClick={clearChatHistory}
                      title="Clear history"
                      sx={{ color: '#f44336' }}
                    >
                      <DeleteIcon fontSize="small" />
                    </IconButton>
                  </Box>
                  <Divider sx={{ mb: 2 }} />
                  <List dense sx={{ maxHeight: 300, overflowY: 'auto' }}>
                    {chatHistory.slice(0, 5).map((entry) => (
                      <ListItem
                        key={entry.id}
                        button
                        onClick={() => loadChatEntry(entry)}
                        sx={{
                          borderRadius: 1,
                          mb: 1,
                          backgroundColor: '#f5f5f5',
                          '&:hover': { backgroundColor: '#e8e8e8' },
                          cursor: 'pointer',
                        }}
                      >
                        <ListItemText
                          primary={`${entry.input.symptoms || entry.input.department || entry.input.query}`.substring(0, 40) + '...'}
                          secondary={entry.timestamp}
                          primaryTypographyProps={{ variant: 'caption', sx: { fontWeight: 'bold' } }}
                          secondaryTypographyProps={{ variant: 'caption' }}
                        />
                      </ListItem>
                    ))}
                  </List>
                </CardContent>
              </Card>
            )}
          </Box>
        </Grid>

        {/* Response Panel */}
        <Grid item xs={12} md={7} lg={8}>
          {response ? (
            <Box sx={{ display: 'flex', flexDirection: 'column', gap: 3 }}>
              {/* Article Section */}
              {response.article && (
                <Card
                  elevation={3}
                  sx={{
                    borderRadius: 3,
                    overflow: 'hidden',
                    background: 'linear-gradient(135deg, #e3f2fd 0%, #fff3e0 100%)',
                    transition: 'all 0.3s ease',
                    '&:hover': {
                      boxShadow: '0 12px 32px rgba(0,0,0,0.15)',
                      transform: 'translateY(-4px)',
                    },
                  }}
                >
                  <CardContent>
                    <Typography variant="h6" sx={{ fontWeight: 'bold', mb: 2, color: '#1976d2' }}>
                      📰 Health Article
                    </Typography>
                    <Divider sx={{ my: 2 }} />

                    <Grid container spacing={2}>
                      <Grid item xs={12} sm={4}>
                        <Box
                          component="img"
                          src={getImageUrl(response.article.imageKeyword)}
                          alt={response.article.title}
                          sx={{
                            width: '100%',
                            height: '200px',
                            objectFit: 'cover',
                            borderRadius: '12px',
                            boxShadow: '0 4px 12px rgba(0,0,0,0.1)',
                          }}
                          onError={(e) => {
                            e.target.src = 'https://images.unsplash.com/photo-1576091160550-2173dba999ef?w=400&h=300&fit=crop';
                          }}
                        />
                      </Grid>
                      <Grid item xs={12} sm={8}>
                        <Typography variant="h6" sx={{ fontWeight: 'bold', mb: 1 }}>
                          {response.article.title}
                        </Typography>
                        <Typography variant="body2" sx={{ mb: 2, color: 'text.secondary', lineHeight: 1.6 }}>
                          {response.article.content}
                        </Typography>

                        {response.article.tips && response.article.tips.length > 0 && (
                          <Box>
                            <Typography variant="subtitle2" sx={{ fontWeight: 'bold', mb: 1, color: '#2e7d32' }}>
                              💡 Key Tips:
                            </Typography>
                            <Stack spacing={0.5}>
                              {response.article.tips.map((tip, index) => (
                                <Typography key={index} variant="body2" sx={{ color: '#555' }}>
                                  • {tip}
                                </Typography>
                              ))}
                            </Stack>
                          </Box>
                        )}
                      </Grid>
                    </Grid>
                  </CardContent>
                </Card>
              )}

              {/* Department Info Section */}
              {response.departmentInfo && (
                <Card
                  elevation={3}
                  sx={{
                    borderRadius: 3,
                    background: 'linear-gradient(135deg, #f3e5f5 0%, #fce4ec 100%)',
                    transition: 'all 0.3s ease',
                    '&:hover': {
                      boxShadow: '0 12px 32px rgba(0,0,0,0.15)',
                      transform: 'translateY(-4px)',
                    },
                  }}
                >
                  <CardContent>
                    <Typography variant="h6" sx={{ fontWeight: 'bold', mb: 2, color: '#c2185b' }}>
                      🏥 Department Information
                    </Typography>
                    <Divider sx={{ my: 2 }} />

                    <Typography variant="h6" sx={{ mb: 1, color: '#1976d2', fontWeight: 'bold' }}>
                      {response.departmentInfo.name}
                    </Typography>
                    <Typography variant="body2" sx={{ color: 'text.secondary', lineHeight: 1.8 }}>
                      {response.departmentInfo.description}
                    </Typography>
                  </CardContent>
                </Card>
              )}

              {/* Analysis Section */}
              {response.analysis && (
                <Card
                  elevation={3}
                  sx={{
                    borderRadius: 3,
                    background: 'linear-gradient(135deg, #e8f5e9 0%, #f1f8e9 100%)',
                    transition: 'all 0.3s ease',
                    '&:hover': {
                      boxShadow: '0 12px 32px rgba(0,0,0,0.15)',
                      transform: 'translateY(-4px)',
                    },
                  }}
                >
                  <CardContent>
                    <Typography variant="h6" sx={{ fontWeight: 'bold', mb: 2, color: '#2e7d32' }}>
                      🔍 Medical Analysis
                    </Typography>
                    <Divider sx={{ my: 2 }} />

                    <Grid container spacing={2} sx={{ mb: 2 }}>
                      {response.analysis.condition && (
                        <Grid item xs={12} sm={6}>
                          <Paper sx={{ p: 2, backgroundColor: '#fff3cd', borderRadius: 2 }}>
                            <Typography variant="subtitle2" sx={{ fontWeight: 'bold', color: '#856404' }}>
                              Possible Condition
                            </Typography>
                            <Typography variant="body2" sx={{ color: '#856404', mt: 0.5 }}>
                              {response.analysis.condition}
                            </Typography>
                          </Paper>
                        </Grid>
                      )}

                      {response.analysis.department && (
                        <Grid item xs={12} sm={6}>
                          <Paper sx={{ p: 2, backgroundColor: '#cfe8fc', borderRadius: 2 }}>
                            <Typography variant="subtitle2" sx={{ fontWeight: 'bold', color: '#004085' }}>
                              Recommended Department
                            </Typography>
                            <Typography variant="body2" sx={{ color: '#004085', mt: 0.5 }}>
                              {response.analysis.department}
                            </Typography>
                          </Paper>
                        </Grid>
                      )}

                      {response.analysis.urgency && (
                        <Grid item xs={12} sm={6}>
                          <Paper sx={{ p: 2, backgroundColor: '#f8d7da', borderRadius: 2 }}>
                            <Typography variant="subtitle2" sx={{ fontWeight: 'bold', color: '#721c24' }}>
                              Urgency Level
                            </Typography>
                            <Chip
                              label={response.analysis.urgency}
                              color={getUrgencyColor(response.analysis.urgency)}
                              sx={{ mt: 1, fontWeight: 'bold' }}
                            />
                          </Paper>
                        </Grid>
                      )}
                    </Grid>

                    {response.analysis.medicines && response.analysis.medicines.length > 0 && (
                      <Box sx={{ mb: 2 }}>
                        <Typography variant="subtitle2" sx={{ fontWeight: 'bold', color: '#2e7d32', mb: 1 }}>
                          💊 Suggested OTC Medicines:
                        </Typography>
                        <Stack spacing={0.5}>
                          {response.analysis.medicines.map((med, idx) => (
                            <Typography key={idx} variant="body2" sx={{ color: '#2e7d32' }}>
                              • {med}
                            </Typography>
                          ))}
                        </Stack>
                      </Box>
                    )}

                    {response.analysis.homeRemedies && response.analysis.homeRemedies.length > 0 && (
                      <Box sx={{ mb: 2 }}>
                        <Typography variant="subtitle2" sx={{ fontWeight: 'bold', color: '#2e7d32', mb: 1 }}>
                          🏠 Home Remedies:
                        </Typography>
                        <Stack spacing={0.5}>
                          {response.analysis.homeRemedies.map((remedy, idx) => (
                            <Typography key={idx} variant="body2" sx={{ color: '#2e7d32' }}>
                              • {remedy}
                            </Typography>
                          ))}
                        </Stack>
                      </Box>
                    )}

                    {response.analysis.advice && (
                      <Box sx={{ mb: 2, p: 2, backgroundColor: '#e8f5e9', borderRadius: 2 }}>
                        <Typography variant="subtitle2" sx={{ fontWeight: 'bold', color: '#2e7d32', mb: 1 }}>
                          📝 Professional Advice:
                        </Typography>
                        <Typography variant="body2" sx={{ color: '#2e7d32', lineHeight: 1.7 }}>
                          {response.analysis.advice}
                        </Typography>
                      </Box>
                    )}

                    {response.analysis.disclaimer && (
                      <Alert severity="warning" sx={{ borderRadius: 2, mt: 2 }}>
                        <strong>⚠️ Disclaimer:</strong> {response.analysis.disclaimer}
                      </Alert>
                    )}
                  </CardContent>
                </Card>
              )}
            </Box>
          ) : (
            <Paper
              sx={{
                p: 4,
                textAlign: 'center',
                backgroundColor: '#f5f5f5',
                borderRadius: 3,
                border: '2px dashed #ddd',
                minHeight: 400,
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
              }}
            >
              <Box>
                <HealthAndSafetyIcon sx={{ fontSize: 80, color: '#bdbdbd', mb: 2 }} />
                <Typography variant="h6" sx={{ color: '#999', mb: 1 }}>
                  No Results Yet
                </Typography>
                <Typography variant="body2" sx={{ color: '#bdbdbd' }}>
                  Fill in the form on the left and click "Get Health Advice" to see results here
                </Typography>
              </Box>
            </Paper>
          )}
        </Grid>
      </Grid>

      {/* Disclaimer */}
      <Box sx={{ mt: 4, p: 2, backgroundColor: '#fff3cd', borderRadius: 2, borderLeft: '4px solid #ffc107' }}>
        <Typography variant="caption" sx={{ color: '#856404', lineHeight: 1.6 }}>
          <strong>⚠️ Medical Disclaimer:</strong> This AI assistant provides general health information only and is NOT a substitute for professional medical advice. Always consult a qualified healthcare provider for accurate diagnosis and treatment. In case of emergency, please call emergency services (911) immediately.
        </Typography>
      </Box>
    </Container>
  );
};

export default HealthcareAssistant;
