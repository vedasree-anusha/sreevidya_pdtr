const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

async function getErrorMessage(response, fallback) {
  const responseText = await response.text();

  if (!responseText) {
    return fallback;
  }

  try {
    const body = JSON.parse(responseText);
    return body.detail || body.message || body.error || fallback;
  } catch {
    return responseText;
  }
}

async function apiRequest(endpoint, options = {}, accessToken) {
  const headers = { ...options.headers };
  if (accessToken) headers.Authorization = "Bearer " + accessToken;
  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    throw new Error(
      await getErrorMessage(response, `Request failed for ${endpoint}`)
    );
  }

  if (response.status === 204) return null;
  return response.json();
}

export async function apiGet(endpoint, accessToken) {
  return apiRequest(endpoint, {}, accessToken);
}

export async function apiPost(endpoint, data, accessToken) {
  return apiRequest(endpoint, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  }, accessToken);
}

export async function apiPut(endpoint, data, accessToken) {
  return apiRequest(endpoint, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  }, accessToken);
}

export async function apiDelete(endpoint, accessToken) {
  return apiRequest(endpoint, { method: "DELETE" }, accessToken);
}
