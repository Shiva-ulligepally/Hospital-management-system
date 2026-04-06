import React, { useEffect, useState } from 'react';
import { Box, Typography, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Chip } from '@mui/material';
import axiosInstance from '../../api/axiosInstance';

const DoctorSchedule = () => {
    const [appointments, setAppointments] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        axiosInstance.get('/doctor/appointments').then(res => {
            if (res.data.success) {
                // Show only today and future non-cancelled appointments
                const today = new Date().toISOString().split('T')[0];
                const upcoming = res.data.data.filter(a =>
                    a.appointmentDate >= today && a.status !== 'CANCELLED'
                );
                setAppointments(upcoming);
            }
        }).catch(err => console.error(err))
          .finally(() => setLoading(false));
    }, []);

    const grouped = appointments.reduce((acc, appt) => {
        const date = appt.appointmentDate;
        if (!acc[date]) acc[date] = [];
        acc[date].push(appt);
        return acc;
    }, {});

    const statusColors = {
        BOOKED: 'info', CONFIRMED: 'success', PENDING: 'warning',
        CHECKED_IN: 'secondary', COMPLETED: 'default',
    };

    return (
        <Box>
            <Typography variant="h4" sx={{ mb: 4, fontWeight: 'bold' }}>My Schedule</Typography>
            {Object.keys(grouped).sort().map(date => (
                <Box key={date} sx={{ mb: 4 }}>
                    <Typography variant="h6" sx={{ mb: 2, color: 'primary.main' }}>
                        {new Date(date + 'T00:00:00').toLocaleDateString('en-IN', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' })}
                    </Typography>
                    <TableContainer component={Paper}>
                        <Table size="small">
                            <TableHead>
                                <TableRow>
                                    <TableCell>Time</TableCell>
                                    <TableCell>Patient</TableCell>
                                    <TableCell>Symptoms</TableCell>
                                    <TableCell>Status</TableCell>
                                </TableRow>
                            </TableHead>
                            <TableBody>
                                {grouped[date].sort((a, b) => a.timeSlot.localeCompare(b.timeSlot)).map(row => (
                                    <TableRow key={row.id}>
                                        <TableCell>{row.timeSlot}</TableCell>
                                        <TableCell>{row.patientName}</TableCell>
                                        <TableCell>{row.symptoms || '—'}</TableCell>
                                        <TableCell>
                                            <Chip label={row.status} color={statusColors[row.status] || 'default'} size="small" />
                                        </TableCell>
                                    </TableRow>
                                ))}
                            </TableBody>
                        </Table>
                    </TableContainer>
                </Box>
            ))}
            {!loading && Object.keys(grouped).length === 0 && (
                <Paper sx={{ p: 4, textAlign: 'center' }}>
                    <Typography color="text.secondary">No upcoming appointments in schedule.</Typography>
                </Paper>
            )}
        </Box>
    );
};
export default DoctorSchedule;
