import React, { useEffect, useState } from "react";
import {
  getPeople,
  createPerson,
  updatePerson,
  deletePerson,
  createUser,
  deleteUser,
  updateUser,
} from "../api/people";

export default function AdminClients({ token }) {
  const [clients, setClients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState("");
  const [newClient, setNewClient] = useState({
    username: "",
    password: "",
    name: "",
    age: "",
    address: "", // still sent to backend
  });
  const [editingClient, setEditingClient] = useState(null);

  useEffect(() => {
    let isMounted = true;
    const fetchClients = async () => {
      try {
        const data = await getPeople(token);
        if (isMounted) setClients(data);
      } catch (err) {
        if (isMounted) setMessage("✗ " + err.message);
      } finally {
        if (isMounted) setLoading(false);
      }
    };
    fetchClients();
    return () => (isMounted = false);
  }, [token]);

  const handleAdd = async () => {
    if (!newClient.username || !newClient.password || !newClient.name) {
      setMessage("✗ Complete all required fields");
      return;
    }
    try {
      const userId = await createUser(
        { username: newClient.username, password: newClient.password },
        token
      );

      await createPerson(
        {
          name: newClient.name,
          age: parseInt(newClient.age || "0"),
          address: newClient.address || "Default Address",
          userId,
          username: newClient.username,
        },
        token
      );

      setNewClient({ username: "", password: "", name: "", age: "", address: "" });
      setMessage("✓ Client created!");
      const data = await getPeople(token);
      setClients(data);
    } catch (err) {
      setMessage("✗ " + err.message);
    }
  };

  const handleUpdate = async () => {
    if (!editingClient.name) {
      setMessage("✗ Name is required");
      return;
    }
    try {
      if (editingClient.username && editingClient.password) {
        await updateUser(
          editingClient.userId,
          { username: editingClient.username, password: editingClient.password },
          token
        );
      }

      await updatePerson(editingClient.id, {
        name: editingClient.name,
        age: parseInt(editingClient.age || "0"),
        address: editingClient.address || "Default Address", // still sent
        userId: editingClient.userId,
        username: editingClient.username,
      }, token);

      setEditingClient(null);
      setMessage("✓ Client updated!");
      const data = await getPeople(token);
      setClients(data);
    } catch (err) {
      setMessage("✗ " + err.message);
    }
  };

  const handleDelete = async (client) => {
    if (!window.confirm("Delete this client?")) return;
    try {
      await deletePerson(client.id, token);
      await deleteUser(client.userId, token);
      setClients(prev => prev.filter(c => c.id !== client.id));
      setMessage("✓ Client deleted!");
    } catch (err) {
      setMessage("✗ " + err.message);
    }
  };

  if (loading) return <p>Loading clients...</p>;

  return (
    <div style={{ padding: "20px" }}>
      <h3>Manage Clients</h3>

      {/* Add Client */}
      <div style={{ marginBottom: "20px", padding: "15px", background: "#f9f9f9", borderRadius: "8px" }}>
        <h4>Add New Client</h4>
        <input placeholder="Username" value={newClient.username} onChange={(e) => setNewClient({ ...newClient, username: e.target.value })} />
        <input placeholder="Password" value={newClient.password} onChange={(e) => setNewClient({ ...newClient, password: e.target.value })} />
        <input placeholder="Name" value={newClient.name} onChange={(e) => setNewClient({ ...newClient, name: e.target.value })} />
        <input placeholder="Age" type="number" value={newClient.age} onChange={(e) => setNewClient({ ...newClient, age: e.target.value })} />
        <button onClick={handleAdd}>Add Client</button>
      </div>

      {/* Edit Client */}
      {editingClient && (
        <div style={{ marginBottom: "20px", padding: "15px", background: "#fff3cd", borderRadius: "8px", border: "2px solid #ffc107" }}>
          <h4>Edit Client</h4>
          <input placeholder="Username" value={editingClient.username || ""} onChange={(e) => setEditingClient({ ...editingClient, username: e.target.value })} />
          <input placeholder="Password" value={editingClient.password || ""} onChange={(e) => setEditingClient({ ...editingClient, password: e.target.value })} />
          <input placeholder="Name" value={editingClient.name} onChange={(e) => setEditingClient({ ...editingClient, name: e.target.value })} />
          <input placeholder="Age" type="number" value={editingClient.age} onChange={(e) => setEditingClient({ ...editingClient, age: e.target.value })} />
          <button onClick={handleUpdate} style={{ background: "#28a745" }}>Save</button>
          <button onClick={() => setEditingClient(null)} style={{ background: "#6c757d" }}>Cancel</button>
        </div>
      )}

      {message && <p style={{ color: message.includes("✗") ? "red" : "green" }}>{message}</p>}

      {/* Clients Table */}
      <table style={{ width: "100%", borderCollapse: "collapse", marginTop: "20px" }}>
        <thead>
          <tr style={{ background: "#f0f0f0" }}>
            <th>ID</th>
            <th>Username</th>
            <th>Name</th>
            <th>Age</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {clients.map(c => (
            <tr key={c.id} style={{ borderBottom: "1px solid #ddd" }}>
              <td>{c.id}</td>
              <td>{c.username}</td>
              <td>{c.name}</td>
              <td>{c.age}</td>
              <td>
                <button onClick={() => setEditingClient(c)}>✏️ Edit</button>
                <button onClick={() => handleDelete(c)} style={{ background: "#dc3545" }}>🗑️ Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
