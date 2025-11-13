import React, { useState } from 'react';
import AdminDevices from './AdminDevices';
import AdminClients from './AdminClients';
import ClientDevices from './ClientDevices';
import { useAuth } from '../context/AuthContext';

export default function Dashboard({ onLogout }) {
  const { user, token } = useAuth();
  const [activeTab, setActiveTab] = useState('devices');

  if (!user) return <p>Unable to load profile.</p>;

  return (
    <div className="dashboard-container">
      <div className="dashboard-header">
        <h2>Welcome, {user.username}</h2>
        <p>Role: <strong>{user.role}</strong></p>
        <button onClick={onLogout} className="logout-btn">Logout</button>
      </div>

      {user.role === 'ADMIN' && (
        <>
          <div className="tab-container">
            <button 
              className={activeTab === 'devices' ? 'active' : ''} 
              onClick={() => setActiveTab('devices')}
            >
              ⚙️ Devices
            </button>
            <button 
              className={activeTab === 'clients' ? 'active' : ''} 
              onClick={() => setActiveTab('clients')}
            >
              👥 Clients
            </button>
          </div>
          {activeTab === 'devices' && <AdminDevices token={token} />}
          {activeTab === 'clients' && <AdminClients token={token} />}
        </>
      )}

      {user.role === 'CLIENT' && (
        <ClientDevices token={token} user={user} />
      )}
    </div>
  );
}