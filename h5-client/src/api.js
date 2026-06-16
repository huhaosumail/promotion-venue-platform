const API_BASE = "http://localhost:8090";

function buildApiBase() {
  return (window.__PROMO_API_BASE__ || API_BASE).replace(/\/$/, "");
}

async function request(path, options = {}) {
  const response = await fetch(`${buildApiBase()}${path}`, {
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {})
    },
    ...options
  });
  if (!response.ok) {
    const text = await response.text();
    throw new Error(text || `HTTP ${response.status}`);
  }
  if (response.status === 204) {
    return null;
  }
  return response.json();
}

export function renderPage(pageId, userId, channel, appVersion) {
  const query = new URLSearchParams({
    userId,
    channel,
    appVersion
  });
  return request(`/render/pages/${pageId}?${query.toString()}`);
}

export function trackEvent(pageId, payload) {
  return request(`/render/pages/${pageId}/events`, {
    method: "POST",
    body: JSON.stringify(payload)
  });
}
