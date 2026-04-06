import React, { useState, useEffect } from 'react';
import { Box, Typography, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Chip, IconButton, Button } from '@mui/material';
import axiosInstance from '../../api/axiosInstance';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import EditNoteIcon from '@mui/icons-material/EditNote';
import { useNavigate } from 'react-router-dom';

const statusColors = {
    BOOKED: 'info',
    CONFIRMED: 'success',
    PENDING: 'warning',
    CHECKED_IN: 'secondary',
    COMPLETED: 'default',
    CANCELLED: 'error',
};

const DoctorAppointments = () => {
    const [appointments, setAppointments] = useState([]);
    const [loading, setLoading] = useState(true);
    const navigate = useNavigate();

    useEffect(() => {
        axiosInstance.get('/doctor/appointments').then(res => {
            if (res.data.success) setAppointments(res.data.data);
        }).catch(err => console.error('Failed to load', err))
          .finally(() => setLoading(false));
    }, []);

    const confirmAppointment = async (id) => {
        try {
            const res = await axiosInstance.put(`/doctor/appointments/${id}/confirm`);
            if (res.data.success) {
                setAppointments(appointments.map(a => a.id === id ? { ...a, status: 'CONFIRMED' } : a));
            }
        } catch (err) { console.error('Failed to confirm', err); }
    };

    return (
        <Box>
            <Typography variant="h4" sx={{ mb: 4, fontWeight: 'bold' }}>My Appointments</Typography>
            <TableContainer component={Paper}>
                <Table>
                    <TableHead>
                        <TableRow>
                            <TableCell>Patient</TableCell>
                            <TableCell>Date</TableCell>
                            <TableCell>Time</TableCell>
                            <TableCell>Symptoms</TableCell>
                            <TableCell>Status</TableCell>
                            <TableCell align="right">Actions</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {appointments.map((row) => (
                            <TableRow key={row.id}>
                                <TableCell>{row.patientName}</TableCell>
                                <TableCell>{row.appointmentDate}</TableCell>
                                <TableCell>{row.timeSlot}</TableCell>
                                <TableCell>{row.symptoms || '—'}</TableCell>
                                <TableCell>
                                    <Chip label={row.status} color={statusColors[row.status] || 'default'} size="small" />
                                </TableCell>
                                <TableCell align="right">
                                    {(row.status === 'PENDING' || row.status === 'BOOKED') && (
                                        <IconButton color="success" onClick={() => confirmAppointment(row.id)} title="Confirm">
                                            <CheckCircleIcon />
                                        </IconButton>
                                    )}
                                    {row.status === 'CONFIRMED' && (
                                        <Button size="small" variant="outlined" startIcon={<EditNoteIcon />}
                                            onClick={() => navigate(`/doctor/prescriptions?appointmentId=${row.id}`)}>
                                            Prescribe
                                        </Button>
                                    )}
                                </TableCell>
                            </TableRow>
                        ))}
                        {appointments.length === 0 && !loading && (
                            <TableRow><TableCell colSpan={6} align="center">No appointments found</TableCell></TableRow>
                        )}
                    </TableBody>
                </Table>
            </TableContainer>
        </Box>
    );
};
export default DoctorAppointments;
