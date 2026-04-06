import React, { useState, useEffect } from 'react';
import { Box, Typography, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Chip, Select, MenuItem, FormControl } from '@mui/material';
import axiosInstance from '../../api/axiosInstance';

const statusColors = {
    BOOKED: 'info',
    CONFIRMED: 'success',
    PENDING: 'warning',
    CHECKED_IN: 'secondary',
    COMPLETED: 'default',
    CANCELLED: 'error',
};

const ManageAppointments = () => {
    const [appointments, setAppointments] = useState([]);
    const [filter, setFilter] = useState('ALL');

    useEffect(() => {
        axiosInstance.get('/admin/appointments').then(res => {
            if (res.data.success) setAppointments(res.data.data);
        }).catch(err => console.error('Failed to load appointments', err));
    }, []);

    const displayed = filter === 'ALL' ? appointments : appointments.filter(a => a.status === filter);

    return (
        <Box>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 4 }}>
                <Typography variant="h4" sx={{ fontWeight: 'bold' }}>All Appointments</Typography>
                <FormControl size="small" sx={{ minWidth: 160 }}>
                    <Select value={filter} onChange={e => setFilter(e.target.value)}>
                        <MenuItem value="ALL">All Statuses</MenuItem>
                        <MenuItem value="BOOKED">Booked</MenuItem>
                        <MenuItem value="PENDING">Pending</MenuItem>
                        <MenuItem value="CONFIRMED">Confirmed</MenuItem>
                        <MenuItem value="CHECKED_IN">Checked In</MenuItem>
                        <MenuItem value="COMPLETED">Completed</MenuItem>
                        <MenuItem value="CANCELLED">Cancelled</MenuItem>
                    </Select>
                </FormControl>
            </Box>
            <TableContainer component={Paper}>
                <Table>
                    <TableHead>
                        <TableRow>
                            <TableCell>Patient</TableCell>
                            <TableCell>Doctor</TableCell>
                            <TableCell>Department</TableCell>
                            <TableCell>Date</TableCell>
                            <TableCell>Time</TableCell>
                            <TableCell>Status</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {displayed.map((row) => (
                            <TableRow key={row.id}>
                                <TableCell>{row.patientName}</TableCell>
                                <TableCell>{row.doctorName}</TableCell>
                                <TableCell>{row.departmentName}</TableCell>
                                <TableCell>{row.appointmentDate}</TableCell>
                                <TableCell>{row.timeSlot}</TableCell>
                                <TableCell>
                                    <Chip label={row.status} color={statusColors[row.status] || 'default'} size="small" />
                                </TableCell>
                            </TableRow>
                        ))}
                        {displayed.length === 0 && (
                            <TableRow><TableCell colSpan={6} align="center">No appointments found</TableCell></TableRow>
                        )}
                    </TableBody>
                </Table>
            </TableContainer>
        </Box>
    );
};
export default ManageAppointments;
