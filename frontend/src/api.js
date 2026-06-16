const DEFAULT_BASE_URL = "http://localhost:8090";

function getBaseUrl() {
  return (window.__PROMO_API_BASE__ || DEFAULT_BASE_URL).replace(/\/$/, "");
}

async function request(path, options = {}) {
  const response = await fetch(`${getBaseUrl()}${path}`, {
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {})
    },
    ...options
  });

  if (!response.ok) {
    const text = await response.text();
    throw new Error(text || `Request failed: ${response.status}`);
  }

  if (response.status === 204) {
    return null;
  }
  return response.json();
}

export const api = {
  createActivity(payload) {
    return request("/admin/activities", {
      method: "POST",
      body: JSON.stringify(payload)
    });
  },
  createPage(payload) {
    return request("/admin/pages", {
      method: "POST",
      body: JSON.stringify(payload)
    });
  },
  saveDraft(pageId, payload) {
    return request(`/admin/pages/${pageId}/draft`, {
      method: "POST",
      body: JSON.stringify(payload)
    });
  },
  submitPublish(pageId, payload) {
    return request(`/admin/pages/${pageId}/publish`, {
      method: "POST",
      body: JSON.stringify(payload)
    });
  },
  approvePublish(pageId, approvalId, payload) {
    return request(`/admin/pages/${pageId}/publish/${approvalId}/decision`, {
      method: "POST",
      body: JSON.stringify(payload)
    });
  },
  saveGrayRule(pageId, payload) {
    return request(`/admin/pages/${pageId}/gray-rules`, {
      method: "POST",
      body: JSON.stringify(payload)
    });
  },
  smartBuild(pageId, payload) {
    return request(`/admin/pages/${pageId}/ai-build`, {
      method: "POST",
      body: JSON.stringify(payload)
    });
  },
  tuneFloor(pageId, payload) {
    return request(`/admin/pages/${pageId}/ai-build/floor-tune`, {
      method: "POST",
      body: JSON.stringify(payload)
    });
  },
  reportAb(pageId, startDate, endDate) {
    const query = new URLSearchParams({
      pageId,
      startDate,
      endDate
    });
    return request(`/admin/reports/ab?${query.toString()}`);
  }
};
