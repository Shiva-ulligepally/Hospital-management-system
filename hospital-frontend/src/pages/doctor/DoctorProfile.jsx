import React, { useState, useEffect } from 'react';
import { Box, Typography, Paper, Grid, TextField, Button, Alert, CircularProgress, Chip } from '@mui/material';
import axiosInstance from '../../api/axiosInstance';
import { useAuth } from '../../context/AuthContext';

const DoctorProfile = () => {
    const [profile, setProfile] = useState(null);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [message, setMessage] = useState('');
    const { user } = useAuth();

    useEffect(() => {
        axiosInstance.get('/doctor/profile').then(res => {
            setProfile(res.data.data);
            setLoading(false);
        }).catch(err => { console.error(err); setLoading(false); });
    }, []);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setSaving(true);
        setMessage('');
        try {
            await axiosInstance.put('/doctor/profile', profile);
            setMessage('Profile updated successfully');
        } catch (err) {
            setMessage('Update failed: ' + (err.response?.data?.message || err.message));
        } finally {
            setSaving(false);
        }
    };

    if (loading || !profile) return <CircularProgress />;

    return (
        <Box sx={{ maxWidth: 800, mx: 'auto' }}>
            <Typography variant="h4" sx={{ mb: 4, fontWeight: 'bold' }}>My Profile</Typography>
            <Paper sx={{ p: 4 }}>
                {message && <Alert severity={message.includes('failed') ? 'error' : 'success'} sx={{ mb: 2 }}>{message}</Alert>}
                <form onSubmit={handleSubmit}>
                    <Grid container spacing={3}>
                        <Grid item xs={12} sm={6}>
                            <TextField fullWidth label="Full Name" value={profile.user?.fullName || ''}
                                onChange={e => setProfile({ ...profile, user: { ...profile.user, fullName: e.target.value } })} required />
                        </Grid>
                        <Grid item xs={12} sm={6}>
                            <TextField fullWidth label="Phone" value={profile.user?.phone || ''}
                                onChange={e => setProfile({ ...profile, user: { ...profile.user, phone: e.target.value } })} />
                        </Grid>
                        <Grid item xs={12} sm={6}>
                            <TextField fullWidth label="Specialization" value={profile.specialization || ''}
                                onChange={e => setProfile({ ...profile, specialization: e.target.value })} />
                        </Grid>
                        <Grid item xs={12} sm={6}>
                            <TextField fullWidth label="Qualification" value={profile.qualification || ''}
                                onChange={e => setProfile({ ...profile, qualification: e.target.value })} />
                        </Grid>
                        <Grid item xs={12} sm={6}>
                            <TextField fullWidth type="number" label="Experience (years)" value={profile.experience || ''}
                                onChange={e => setProfile({ ...profile, experience: e.target.value })} />
                        </Grid>
                        <Grid item xs={12} sm={6}>
                            <TextField fullWidth type="number" label="Consultation Fee (₹)" value={profile.consultationFee || ''}
                                onChange={e => setProfile({ ...profile, consultationFee: e.target.value })} />
                        </Grid>
                        <Grid item xs={12} sm={6}>
                            <TextField fullWidth type="time" label="Available From" InputLabelProps={{ shrink: true }}
                                value={profile.availableTimeStart || ''}
                                onChange={e => setProfile({ ...profile, availableTimeStart: e.target.value })} />
                        </Grid>
                        <Grid item xs={12} sm={6}>
                            <TextField fullWidth type="time" label="Available Until" InputLabelProps={{ shrink: true }}
                                value={profile.availableTimeEnd || ''}
                                onChange={e => setProfile({ ...profile, availableTimeEnd: e.target.value })} />
                        </Grid>
                        <Grid item xs={12}>
                            <TextField fullWidth label="Available Days (comma-separated)" value={profile.availableDays || ''}
                                onChange={e => setProfile({ ...profile, availableDays: e.target.value })}
                                helperText="e.g. Monday,Tuesday,Wednesday" />
                        </Grid>
                        <Grid item xs={12}>
                            <TextField fullWidth multiline rows={3} label="Bio" value={profile.bio || ''}
                                onChange={e => setProfile({ ...profile, bio: e.target.value })} />
                        </Grid>
                        <Grid item xs={12}>
                            <Button type="submit" variant="contained" color="primary" disabled={saving}>
                                {saving ? 'Saving...' : 'Save Changes'}
                            </Button>
                        </Grid>
                    </Grid>
                </form>
            </Paper>
        </Box>
    );
};
export default DoctorProfile;
