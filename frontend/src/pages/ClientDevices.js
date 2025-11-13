import React, { useEffect, useState } from 'react';
import { getMyDevices } from '../api/devices';
import { getPeople } from '../api/people';

export default function ClientDevices({ token, user }) {
  const [devices, setDevices] = useState([]);
  const [person, setPerson] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let isMounted = true;

    const fetchData = async () => {
      try {
        // Fetch devices and person info
        const [devicesData, peopleData] = await Promise.all([
          getMyDevices(token),
          // Pentru profilul clientului este suficient /people/me, dar folosim lista admin doar în paginile admin
          fetch('http://localhost/api/people/me', { headers: { Authorization: `Bearer ${token}` } }).then(r => r.json())
        ]);
        if (isMounted) {
          setDevices(devicesData);
          setPerson(peopleData || null);
        }
      } catch (err) {
        if (isMounted) {
          setError('Failed to load data: ' + err.message);
          console.error(err);
        }
      } finally {
        if (isMounted) setLoading(false);
      }
    };

    fetchData();

    return () => { isMounted = false; };
  }, [token, user]);

  if (loading) {
    return (
      <div className="client-devices">
        <p>Loading your devices...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="client-devices">
        <p className="error">{error}</p>
      </div>
    );
  }

  return (
    <div className="client-devices">
      <h3>My Profile</h3>
      {person && (
        <div className="profile-card">
          <p><strong>Username:</strong> {person.username}</p>
          <p><strong>Name:</strong> {person.name}</p>
          <p><strong>Age:</strong> {person.age}</p>
        </div>
      )}

      <h3>My Devices</h3>

      {devices.length === 0 ? (
        <div className="empty-state">
          <p>No devices assigned to your account.</p>
          <p className="hint">Contact your administrator to assign devices.</p>
        </div>
      ) : (
        <div className="devices-grid">
          {devices.map((device) => (
            <div key={device.id} className="device-card">
              <div className="device-header">
                <h4>{device.name}</h4>
                <span className={`status-badge ${device.status.toLowerCase()}`}>
                  {device.status}
                </span>
              </div>
              <div className="device-body">
                <p><strong>Type:</strong> {device.type}</p>
                <p><strong>ID:</strong> {device.id}</p>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}