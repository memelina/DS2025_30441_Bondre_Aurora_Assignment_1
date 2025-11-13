const API_URL = "http://localhost/api/devices";

export async function getDevices(token) {
  const res = await fetch(API_URL, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) throw new Error("Failed to fetch devices");
  return res.json();
}

export async function createDevice(device, token) {
  const res = await fetch(API_URL, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(device),
  });
  if (!res.ok) throw new Error("Failed to create device");

  const location = res.headers.get("Location");
  const id = location.split("/").pop();
  return id;
}

export async function updateDevice(id, device, token) {
  const res = await fetch(`${API_URL}/${id}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(device),
  });
  if (!res.ok) {
    const errorText = await res.text();
    throw new Error(errorText || "Failed to update device");
  }
  return;
}

export async function deleteDevice(id, token) {
  const res = await fetch(`${API_URL}/${id}`, {
    method: "DELETE",
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) {
    const errorText = await res.text();
    throw new Error(errorText || "Failed to delete device");
  }
  return;
}

export async function getDeviceById(id, token) {
  const res = await fetch(`${API_URL}/${id}`, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) throw new Error("Failed to fetch device");
  return res.json();
}

export async function getDevicesAdmin(token) {
  return getDevices(token);
}

export async function getMyDevices(token) {
  return getDevices(token);
}

export async function assignDevice(id, userId, token) {
  const device = await getDeviceById(id, token);
  return updateDevice(id, { ...device, userId }, token);
}

export async function unassignDevice(id, token) {
  const device = await getDeviceById(id, token);
  return updateDevice(id, { ...device, userId: null }, token);
}