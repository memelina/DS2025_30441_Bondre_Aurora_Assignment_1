const API_BASE = 'http://localhost/api/auth';

export const login = async ({ username, password }) => {
  const res = await fetch(`${API_BASE}/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password })
  });
  if (!res.ok) throw new Error(await res.text());
  return res.json();
};

export const register = async ({ username, password, role }) => {
  const res = await fetch(`${API_BASE}/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password, role })
  });
  if (!res.ok) throw new Error(await res.text());
  return res.text();
};

export const getProfile = async (token) => {
  const res = await fetch(`${API_BASE}/me`, {
    method: 'GET',
    headers: { Authorization: `Bearer ${token}` }
  });
  if (!res.ok) throw new Error(await res.text());
  return res.json();
};

export const getUserByUsername = async (token, username) => {
  const res = await fetch(`${API_BASE}/users/by-username/${encodeURIComponent(username)}`, {
    method: 'GET',
    headers: { Authorization: `Bearer ${token}` }
  });
  if (!res.ok) throw new Error(await res.text());
  return res.json();
};