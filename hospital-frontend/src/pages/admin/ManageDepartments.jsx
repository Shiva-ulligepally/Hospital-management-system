import React, { useState, useEffect } from 'react';
import { Box, Typography, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, IconButton, Button, TextField, Dialog, DialogTitle, DialogContent, DialogActions } from '@mui/material';
import axiosInstance from '../../api/axiosInstance';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import AddIcon from '@mui/icons-material/Add';

const ManageDepartments = () => {
    const [departments, setDepartments] = useState([]);
    const [open, setOpen] = useState(false);
    const [editing, setEditing] = useState(null);
    const [form, setForm] = useState({ name: '', description: '' });

    const fetchDepartments = () => {
        axiosInstance.get('/admin/departments').then(res => {
            if (res.data.success) setDepartments(res.data.data);
        }).catch(err => console.error('Failed to load departments', err));
    };

    useEffect(() => { fetchDepartments(); }, []);

    const handleOpen = (dept = null) => {
        setEditing(dept);
        setForm(dept ? { name: dept.name, description: dept.description || '' } : { name: '', description: '' });
        setOpen(true);
    };

    const handleClose = () => { setOpen(false); setEditing(null); };

    const handleSave = async () => {
        try {
            if (editing) {
                await axiosInstance.put(`/admin/departments/${editing.id}`, form);
            } else {
                await axiosInstance.post('/admin/departments', form);
            }
            fetchDepartments();
            handleClose();
        } catch (err) {
            console.error('Failed to save department', err);
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm('Delete this department?')) return;
        try {
            await axiosInstance.delete(`/admin/departments/${id}`);
            setDepartments(departments.filter(d => d.id !== id));
        } catch (err) {
            console.error('Failed to delete', err);
        }
    };

    return (
        <Box>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 4 }}>
                <Typography variant="h4" sx={{ fontWeight: 'bold' }}>Manage Departments</Typography>
                <Button variant="contained" startIcon={<AddIcon />} onClick={() => handleOpen()}>Add Department</Button>
            </Box>
            <TableContainer component={Paper}>
                <Table>
                    <TableHead>
                        <TableRow>
                            <TableCell>Name</TableCell>
                            <TableCell>Description</TableCell>
                            <TableCell align="right">Actions</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {departments.map((row) => (
                            <TableRow key={row.id}>
                                <TableCell>{row.name}</TableCell>
                                <TableCell>{row.description || '—'}</TableCell>
                                <TableCell align="right">
                                    <IconButton color="primary" onClick={() => handleOpen(row)}><EditIcon /></IconButton>
                                    <IconButton color="error" onClick={() => handleDelete(row.id)}><DeleteIcon /></IconButton>
                                </TableCell>
                            </TableRow>
                        ))}
                        {departments.length === 0 && (
                            <TableRow><TableCell colSpan={3} align="center">No departments found</TableCell></TableRow>
                        )}
                    </TableBody>
                </Table>
            </TableContainer>

            <Dialog open={open} onClose={handleClose} maxWidth="sm" fullWidth>
                <DialogTitle>{editing ? 'Edit Department' : 'Add Department'}</DialogTitle>
                <DialogContent>
                    <TextField autoFocus margin="dense" label="Name" fullWidth value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} />
                    <TextField margin="dense" label="Description" fullWidth multiline rows={3} value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} />
                </DialogContent>
                <DialogActions>
                    <Button onClick={handleClose}>Cancel</Button>
                    <Button variant="contained" onClick={handleSave}>Save</Button>
                </DialogActions>
            </Dialog>
        </Box>
    );
};
export default ManageDepartments;
