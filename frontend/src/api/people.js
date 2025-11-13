const PEOPLE_API = "http://localhost/api/people";
const USERS_API = "http://localhost/api/auth/users";

// --- USERS ---
export async function createUser(user, token) {
  const res = await fetch(USERS_API, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify({
      username: user.username,
      password: user.password,
      role: "CLIENT",
    }),
  });

  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || "Failed to create user");
  }

  // Returnează ID-ul user creat
  const location = res.headers.get("Location"); // /auth/users/{id}
  const userId = location.split("/").pop();
  return userId;
}

export async function updateUser(userId, user, token) {
  const res = await fetch(`${USERS_API}/${userId}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify({
      username: user.username,
      password: user.password,
    }),
  });
  if (!res.ok) throw new Error(await res.text() || "Failed to update user");
}

export async function deleteUser(userId, token) {
  const res = await fetch(`${USERS_API}/${userId}`, {
    method: "DELETE",
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) throw new Error(await res.text() || "Failed to delete user");
}

// --- PEOPLE ---
export async function getPeople(token) {
  const res = await fetch(PEOPLE_API, {
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) throw new Error(await res.text() || "Failed to fetch people");
  return res.json();
}

export async function createPerson(person, token) {
  const res = await fetch(PEOPLE_API, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(person),
  });
  if (!res.ok) throw new Error(await res.text() || "Failed to create person");
}

export async function updatePerson(id, person, token) {
  const res = await fetch(`${PEOPLE_API}/${id}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(person),
  });
  if (!res.ok) throw new Error(await res.text() || "Failed to update person");
}

export async function deletePerson(id, token) {
  const res = await fetch(`${PEOPLE_API}/${id}`, {
    method: "DELETE",
    headers: { Authorization: `Bearer ${token}` },
  });
  if (!res.ok) throw new Error(await res.text() || "Failed to delete person");
}
