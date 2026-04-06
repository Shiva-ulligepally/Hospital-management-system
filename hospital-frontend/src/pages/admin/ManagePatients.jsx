import React, { useState, useEffect } from 'react';
import { Box, Typography, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Chip, IconButton } from '@mui/material';
import axiosInstance from '../../api/axiosInstance';
import BlockIcon from '@mui/icons-material/Block';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';

const ManagePatients = () => {
    const [users, setUsers] = useState([]);

    useEffect(() => {
        axiosInstance.get('/admin/users').then(res => {
            if (res.data.success) {
                setUsers(res.data.data.filter(u => u.roles?.includes('PATIENT')));
            }
        }).catch(err => console.error('Failed to load users', err));
    }, []);

    const handleToggle = async (id) => {
        try {
            const res = await axiosInstance.put(`/admin/users/${id}/toggle`);
            if (res.data.success) {
                setUsers(users.map(u => u.id === id ? { ...u, enabled: res.data.data.enabled } : u));
            }
        } catch (err) {
            console.error('Failed to toggle user status', err);
        }
    };

    return (
        <Box>
            <Typography variant="h4" sx={{ mb: 4, fontWeight: 'bold' }}>Manage Patients</Typography>
            <TableContainer component={Paper}>
                <Table>
                    <TableHead>
                        <TableRow>
                            <TableCell>Name</TableCell>
                            <TableCell>Email</TableCell>
                            <TableCell>Phone</TableCell>
                            <TableCell>Status</TableCell>
                            <TableCell align="right">Actions</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {users.map((row) => (
                            <TableRow key={row.id}>
                                <TableCell>{row.fullName}</TableCell>
                                <TableCell>{row.email}</TableCell>
                                <TableCell>{row.phone || '—'}</TableCell>
                                <TableCell>
                                    <Chip label={row.enabled ? 'Active' : 'Disabled'} color={row.enabled ? 'success' : 'default'} size="small" />
                                </TableCell>
                                <TableCell align="right">
                                    <IconButton color={row.enabled ? 'error' : 'success'} onClick={() => handleToggle(row.id)} title={row.enabled ? 'Disable' : 'Enable'}>
                                        {row.enabled ? <BlockIcon /> : <CheckCircleIcon />}
                                    </IconButton>
                                </TableCell>
                            </TableRow>
                        ))}
                        {users.length === 0 && (
                            <TableRow><TableCell colSpan={5} align="center">No patients found</TableCell></TableRow>
                        )}
                    </TableBody>
                </Table>
            </TableContainer>
        </Box>
    );
};
export default ManagePatients;
