import React, { useEffect, useState } from 'react';
import { getDevicesAdmin, createDevice, deleteDevice, getDeviceById, updateDevice, assignDevice, unassignDevice } from '../api/devices';
import { getPeople, deletePerson } from '../api/people';

export default function AdminDevices({ token }) {
    const [devices, setDevices] = useState([]);
    const [clients, setClients] = useState([]);
    const [newDevice, setNewDevice] = useState({
        name: '',
        maximumConsumption: 0,
        type: 'SENSOR',
        status: 'ACTIVE',
        userId: ''
    });
    const [editingDevice, setEditingDevice] = useState(null);
    const [loading, setLoading] = useState(true);
    const [message, setMessage] = useState('');

    useEffect(() => {
        let isMounted = true;
        const fetchData = async () => {
            try {
                const [devicesData, clientsData] = await Promise.all([
                    getDevicesAdmin(token),
                    getPeople(token)
                ]);
                if (isMounted) {
                    setDevices(devicesData);
                    setClients(clientsData);
                }
            } catch (err) {
                if (isMounted) setMessage('✗ Failed to load data: ' + err.message);
            } finally {
                if (isMounted) setLoading(false);
            }
        };
        fetchData();
        return () => { isMounted = false; };
    }, [token]);

    const validateUserId = (userId) => {
        if (!userId) return true;
        return clients.some(client => client.userId === userId);
    };

    const handleAdd = async () => {
        if (!newDevice.name) {
            setMessage('✗ Please enter device name');
            return;
        }
        if (newDevice.userId && !validateUserId(newDevice.userId)) {
            setMessage('✗ Invalid Client ID');
            return;
        }
        try {
            const payload = {
                ...newDevice,
                maximumConsumption: parseFloat(newDevice.maximumConsumption) || 0,
                userId: newDevice.userId || null
            };
            const newId = await createDevice(payload, token);
            const createdDevice = await getDeviceById(newId, token);
            setDevices([...devices, createdDevice]);
            setNewDevice({ name: '', maximumConsumption: 0, type: 'SENSOR', status: 'ACTIVE', userId: '' });
            setMessage('✓ Device added successfully!');
        } catch (err) {
            setMessage('✗ ' + err.message);
        }
    };

    const handleUpdate = async () => {
        if (!editingDevice.name) {
            setMessage('✗ Please enter device name');
            return;
        }
        if (editingDevice.userId && !validateUserId(editingDevice.userId)) {
            setMessage('✗ Invalid Client ID');
            return;
        }
        try {
            await updateDevice(editingDevice.id, { ...editingDevice, maximumConsumption: parseFloat(editingDevice.maximumConsumption) || 0, userId: editingDevice.userId || null }, token);
            setEditingDevice(null);
            setMessage('✓ Device updated successfully!');
            const data = await getDevicesAdmin(token);
            setDevices(data);
        } catch (err) {
            setMessage('✗ ' + err.message);
        }
    };

    const handleDelete = async (id) => {
        if (!window.confirm('Delete this device?')) return;
        try {
            await deleteDevice(id, token);
            setDevices(prev => prev.filter(d => d.id !== id));
            setMessage('✓ Device deleted successfully!');
        } catch (err) {
            setMessage('✗ ' + err.message);
        }
    };

    const handleDeleteClient = async (id) => {
        if (!window.confirm('Delete this client? This will delete associated devices.')) return;
        try {
            await deletePerson(id, token);
            const updatedClients = await getPeople(token);
            setClients(updatedClients);
            const updatedDevices = await getDevicesAdmin(token);
            setDevices(updatedDevices);
            setMessage('✓ Client deleted successfully!');
        } catch (err) {
            setMessage('✗ Failed to delete client: ' + err.message);
        }
    };

    if (loading) return <p>Loading data...</p>;

    return (
        <div style={{ padding: '20px' }}>
            <h3>Manage Devices</h3>

            {/* Add Device */}
            <div style={{ marginBottom: '20px', padding: '15px', background: '#f9f9f9', borderRadius: '8px' }}>
                <h4>Add New Device</h4>
                <input placeholder="Device name" value={newDevice.name} onChange={e => setNewDevice({ ...newDevice, name: e.target.value })} />
                <input type="number" placeholder="Max consumption" value={newDevice.maximumConsumption} onChange={e => setNewDevice({ ...newDevice, maximumConsumption: e.target.value })} />
                <select value={newDevice.type} onChange={e => setNewDevice({ ...newDevice, type: e.target.value })}>
                    <option value="SENSOR">SENSOR</option>
                    <option value="ACTUATOR">ACTUATOR</option>
                </select>
                <select value={newDevice.status} onChange={e => setNewDevice({ ...newDevice, status: e.target.value })}>
                    <option value="ACTIVE">ACTIVE</option>
                    <option value="INACTIVE">INACTIVE</option>
                </select>
                <select value={newDevice.userId} onChange={e => setNewDevice({ ...newDevice, userId: e.target.value })}>
                    <option value="">No Assignment</option>
                    {clients.map(c => <option key={c.id} value={c.userId}>{c.username} ({c.id.substring(0, 8)}...)</option>)}
                </select>
                <button onClick={handleAdd}>Add Device</button>
            </div>

            {/* Edit Device */}
            {editingDevice && (
                <div style={{ marginBottom: '20px', padding: '15px', background: '#fff3cd', borderRadius: '8px', border: '2px solid #ffc107' }}>
                    <h4>Edit Device</h4>
                    <input placeholder="Device name" value={editingDevice.name} onChange={e => setEditingDevice({ ...editingDevice, name: e.target.value })} />
                    <input type="number" placeholder="Max consumption" value={editingDevice.maximumConsumption} onChange={e => setEditingDevice({ ...editingDevice, maximumConsumption: e.target.value })} />
                    <select value={editingDevice.type} onChange={e => setEditingDevice({ ...editingDevice, type: e.target.value })}>
                        <option value="SENSOR">SENSOR</option>
                        <option value="ACTUATOR">ACTUATOR</option>
                    </select>
                    <select value={editingDevice.status} onChange={e => setEditingDevice({ ...editingDevice, status: e.target.value })}>
                        <option value="ACTIVE">ACTIVE</option>
                        <option value="INACTIVE">INACTIVE</option>
                    </select>
                    <select value={editingDevice.userId || ''} onChange={e => setEditingDevice({ ...editingDevice, userId: e.target.value })}>
                        <option value="">No Assignment</option>
                        {clients.map(c => <option key={c.id} value={c.userId}>{c.username} ({c.id.substring(0, 8)}...)</option>)}
                    </select>
                    <button onClick={handleUpdate} style={{ background: '#28a745' }}>Save</button>
                    <button onClick={() => setEditingDevice(null)} style={{ background: '#6c757d' }}>Cancel</button>
                </div>
            )}

            {/* Devices Table */}
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                <thead>
                    <tr style={{ background: '#f0f0f0' }}>
                        <th>Name</th>
                        <th>Max Consumption</th>
                        <th>Type</th>
                        <th>Status</th>
                        <th>Assigned Client</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {devices.map(d => {
                        const assignedClient = clients.find(c => c.userId === d.userId);
                        return (
                            <tr key={d.id} style={{ borderBottom: '1px solid #ddd' }}>
                                <td>{d.name}</td>
                                <td>{d.maximumConsumption}</td>
                                <td>{d.type}</td>
                                <td>{d.status}</td>
                                <td>{assignedClient ? assignedClient.username : <i>Unassigned</i>}</td>
                                <td>
                                    <button onClick={() => setEditingDevice({ ...d })}>✏️ Edit</button>
                                    {d.userId ? (
                                      <button onClick={async () => { await unassignDevice(d.id, token); const data = await getDevicesAdmin(token); setDevices(data); }}>
                                        🔓 Unassign
                                      </button>
                                    ) : (
                                      <button onClick={async () => { const uid = prompt('Assign to userId:'); if (uid) { await assignDevice(d.id, uid, token); const data = await getDevicesAdmin(token); setDevices(data); } }}>
                                        🔒 Assign
                                      </button>
                                    )}
                                    <button onClick={() => handleDelete(d.id)} style={{ background: '#dc3545' }}>🗑️ Delete</button>
                                </td>
                            </tr>
                        );
                    })}
                </tbody>
            </table>

            {/* Clients Table */}
            <h4 style={{ marginTop: '40px' }}>Registered Clients</h4>
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                <thead>
                    <tr style={{ background: '#f0f0f0' }}>
                        <th>Username</th>
                        <th>Client ID</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {clients.map(c => (
                        <tr key={c.id} style={{ borderBottom: '1px solid #ddd' }}>
                            <td>{c.username}</td>
                            <td>{c.id.substring(0, 8)}...</td>
                            <td><button onClick={() => handleDeleteClient(c.id)} style={{ background: '#dc3545' }}>🗑️ Delete Client</button></td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}
