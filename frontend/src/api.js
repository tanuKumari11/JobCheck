export const API_URL = (import.meta.env.VITE_API_URL || '').replace(/\/+$/, '');

/** Calls the backend. On failure it throws an Error whose message can be shown to the user. */
export async function api(path, { method = 'GET', json, form, token } = {}) {
  const headers = {};
  if (json) headers['Content-Type'] = 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;

  let response;
  try {
    response = await fetch(API_URL + path, { method, headers, body: json ? JSON.stringify(json) : form });
  } catch {
    throw new Error('Could not reach the server. It may be starting up; try again in a minute.');
  }
  const body = await response.json().catch(() => null); // some answers have no body
  if (!response.ok) {
    if (response.status === 401 && token) throw new Error('Your session has ended. Please log in again.');
    throw new Error(body?.detail || `The server returned an error (${response.status}).`);
  }
  return body;
}

export const wait = (ms) => new Promise((resolve) => setTimeout(resolve, ms));
