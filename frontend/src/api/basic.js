// Username & parola folosite in Traefik basicAuth
const BASIC_AUTH = 'Basic ' + btoa('user:test');

export const fetchWithBasicAuth = async (url, options = {}) => {
  const res = await fetch(url, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      'Authorization': BASIC_AUTH,
      ...(options.headers || {}),
    },
  });

  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `HTTP ${res.status} - ${res.statusText}`);
  }

  return res.json();
};
