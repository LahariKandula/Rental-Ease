const SESSION_KEY = "rentease-session";

function safeJson(raw) {
  try {
    return JSON.parse(raw);
  } catch {
    return raw;
  }
}

function errorMessage(payload, fallback) {
  if (!payload) {
    return fallback;
  }
  if (typeof payload === "string") {
    return payload;
  }
  return payload.message || payload.error || payload.details || fallback;
}

function friendlyErrorMessage(path, method, status, payload) {
  const serverMessage = errorMessage(payload, "");
  const normalizedMessage = serverMessage.toLowerCase();

  if (path === "/auth/login") {
    if (normalizedMessage.includes("not registered")) {
      return "Please sign up first.";
    }
    if (status === 404) {
      return "Please sign up first.";
    }
    if (status === 401 || normalizedMessage.includes("wrong password")) {
      return "Wrong Password or Email";
    }
    if (status === 400) {
      return "Please check the email and password details, then try again.";
    }
  }

  if (path === "/auth/register" && status === 400) {
    if (normalizedMessage.includes("email already")) {
      return "This email is already registered. Please sign in or use another email address.";
    }
    if (status === 403 || normalizedMessage.includes("admin")) {
      return "You cannot create an admin account from signup. Please use tenant or owner.";
    }
    return "Please check the signup details and try again.";
  }

  if (path === "/auth/register" && status === 403) {
    return "You cannot create an admin account from signup. Please use tenant or owner.";
  }

  if (path.startsWith("/auth/forgot-password")) {
    if (status === 400 || status === 404 || normalizedMessage.includes("not registered")) {
      return "You are not registered. Please sign up first.";
    }
    if (status === 401 || status === 403) {
      return "You are not registered. Please sign up first.";
    }
  }

  if (path.startsWith("/auth/verify-reset-code") || path.startsWith("/auth/reset-password")) {
    if (status === 404 || normalizedMessage.includes("not registered")) {
      return "You are not registered. Please sign up first.";
    }
    if (status === 400 && serverMessage) {
      return serverMessage;
    }
    if (status === 401 || status === 403) {
      return "Password reset could not continue. Please request a fresh code and try again.";
    }
  }

  if (status === 401) {
    if (path.startsWith("/auth/")) {
      return "Please check the email and password details, then try again.";
    }
    return "Some account details could not load yet. You can continue, or refresh after the services are fully running.";
  }

  if (status === 403) {
    if (path === "/auth/login") {
      return "Wrong Password or Email";
    }
    return "You do not have access to this action from this account.";
  }

  if (path === "/payments" && status === 400 && serverMessage) {
    return serverMessage;
  }

  if (path.startsWith("/bookings") && status === 409) {
    return "This property already has an accepted booking for those dates. Please choose another open rental.";
  }

  if (status === 404) {
    return "We could not find that record. It may have been changed or removed.";
  }

  if (status >= 500) {
    return "The service is having trouble right now. Please try again in a moment.";
  }

  if (serverMessage) {
    return serverMessage;
  }

  return "Something did not go through. Please check the details and try again.";
}

function friendlyNetworkError(path) {
  if (path === "/auth/login") {
    return "Login service is not reachable. Please start auth-service and gateway-service, then try again.";
  }
  if (path === "/auth/register") {
    return "Signup service is not reachable. Please start auth-service and gateway-service, then try again.";
  }
  if (path.startsWith("/auth/forgot-password") || path.startsWith("/auth/verify-reset-code") || path.startsWith("/auth/reset-password")) {
    return "Password reset service is not reachable. Please try again after starting auth-service.";
  }
  if (path.startsWith("/properties")) {
    return "Property service is not reachable. Please try again after the services are running.";
  }
  if (path.startsWith("/bookings")) {
    return "Booking service is not reachable. Please try again after the services are running.";
  }
  if (path.startsWith("/payments")) {
    return "Payment service is not reachable. Please try again after the services are running.";
  }
  if (path.startsWith("/notifications")) {
    return "Notification service is not reachable. Please try again after the services are running.";
  }
  if (path.startsWith("/users")) {
    return "User service is not reachable. Please try again after the services are running.";
  }
  return "Service is not reachable. Please check that the backend is running.";
}

function canRetry(method, status) {
  return method === "GET" && (status === 408 || status === 429 || status >= 500);
}

function delay(ms) {
  return new Promise((resolve) => window.setTimeout(resolve, ms));
}

async function request(path, { method = "GET", body, session, authenticated = false, retries = 1 } = {}) {
  const headers = {};

  if (body !== undefined) {
    headers["Content-Type"] = "application/json";
  }

  if (authenticated && session?.token) {
    headers.Authorization = `Bearer ${session.token}`;
  }

  if (authenticated && session?.userId != null) {
    headers["X-Auth-User-Id"] = String(session.userId);
  }

  if (authenticated && session?.email) {
    headers["X-Auth-User"] = session.email;
  }

  if (authenticated && session?.role) {
    headers["X-Auth-Role"] = session.role;
  }

  let response;
  for (let attempt = 0; attempt <= retries; attempt += 1) {
    try {
      response = await fetch(path, {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined
      });
    } catch {
      throw new Error(friendlyNetworkError(path));
    }

    if (response.ok || !canRetry(method, response.status) || attempt === retries) {
      break;
    }
    await delay(250 * (attempt + 1));
  }

  const raw = await response.text();
  const payload = raw ? safeJson(raw) : null;

  if (!response.ok) {
    throw new Error(friendlyErrorMessage(path, method, response.status, payload));
  }

  return payload;
}

function propertyQuery(filters, overrides = {}) {
  const params = new URLSearchParams();
  if (filters.query) params.set("query", filters.query);
  if (filters.location) params.set("location", filters.location);
  if (filters.minPrice) params.set("minPrice", filters.minPrice);
  if (filters.maxPrice) params.set("maxPrice", filters.maxPrice);
  if (filters.booked !== "all") params.set("booked", filters.booked);
  params.set("page", overrides.page ?? filters.page ?? "0");
  params.set("size", overrides.size ?? filters.size ?? "200");
  params.set("sort", filters.sort ?? "id,desc");
  const query = params.toString();
  return query ? `/properties?${query}` : "/properties";
}

export function saveSession(session) {
  localStorage.setItem(SESSION_KEY, JSON.stringify(session));
}

export function loadSession() {
  const raw = localStorage.getItem(SESSION_KEY);
  return raw ? safeJson(raw) : null;
}

export function clearSession() {
  localStorage.removeItem(SESSION_KEY);
}

export function authLogin(credentials) {
  return request("/auth/login", { method: "POST", body: credentials });
}

export function authRegister(payload) {
  return request("/auth/register", { method: "POST", body: payload });
}

export function requestPasswordReset(email) {
  return request("/auth/forgot-password", { method: "POST", body: { email } });
}

export function verifyResetCode(email, code) {
  return request("/auth/verify-reset-code", { method: "POST", body: { email, code } });
}

export function resetPassword(email, code, newPassword) {
  return request("/auth/reset-password", { method: "POST", body: { email, code, newPassword } });
}

export function fetchMyProfile(session) {
  return request("/users/me", { session, authenticated: true });
}

export function updateMyProfile(session, payload) {
  return request("/users/me", { method: "PUT", session, authenticated: true, body: payload });
}

export async function fetchProperties(filters, session) {
  const requestedSize = Number(filters?.size ?? 200);
  if (requestedSize > 100 && !filters?.page) {
    const firstPage = await request(propertyQuery(filters, { page: 0, size: 100 }), {
      session,
      authenticated: !!session
    });
    const secondPage = await request(propertyQuery(filters, { page: 1, size: 100 }), {
      session,
      authenticated: !!session
    });
    const firstItems = Array.isArray(firstPage) ? firstPage : [];
    const secondItems = Array.isArray(secondPage) ? secondPage : [];
    const byId = new Map();
    for (const property of [...firstItems, ...secondItems]) {
      byId.set(property.id, property);
    }
    return Array.from(byId.values());
  }

  return request(propertyQuery(filters), {
    session,
    authenticated: !!session
  });
}

export function fetchMyProperties(session) {
  return request("/properties/my", { session, authenticated: true });
}

export function createProperty(session, payload) {
  return request("/properties", { method: "POST", session, authenticated: true, body: payload });
}

export function updateProperty(session, propertyId, payload) {
  return request(`/properties/${propertyId}`, {
    method: "PUT",
    session,
    authenticated: true,
    body: payload
  });
}

export function getAvailability(propertyId, startDate, endDate) {
  const params = new URLSearchParams({ propertyId, date: startDate });
  if (endDate) params.set("endDate", endDate);
  return request(`/bookings/availability?${params.toString()}`);
}

export function createBooking(session, payload) {
  return request("/bookings", { method: "POST", session, authenticated: true, body: payload });
}

export function fetchMyBookings(session) {
  return request("/bookings/my", { session, authenticated: true });
}

export function fetchOwnerBookings(session) {
  return request("/bookings/owner/my", { session, authenticated: true });
}

export function fetchBookingMessages(session, bookingId) {
  return request(`/bookings/${bookingId}/messages`, {
    session,
    authenticated: true
  });
}

export function sendBookingMessage(session, bookingId, message) {
  return request(`/bookings/${bookingId}/messages`, {
    method: "POST",
    session,
    authenticated: true,
    body: { message }
  });
}

export function updateBookingStatus(session, bookingId, status) {
  return request(`/bookings/${bookingId}/status`, {
    method: "PUT",
    session,
    authenticated: true,
    body: { status }
  });
}

export function createPayment(session, payload) {
  return request("/payments", { method: "POST", session, authenticated: true, body: payload });
}

export function confirmRazorpayPayment(session, paymentId, payload) {
  return request(`/payments/${paymentId}/razorpay/confirm`, {
    method: "POST",
    session,
    authenticated: true,
    body: payload
  });
}

export function fetchMyPayments(session) {
  return request("/payments/my", { session, authenticated: true });
}

export function fetchOwnerPayments(session) {
  return request("/payments/owner/my", { session, authenticated: true });
}

export function fetchMyNotifications(session) {
  return request("/notifications/my", { session, authenticated: true });
}

export function askChatbot(session, message, context) {
  return request("/notifications/chatbot", {
    method: "POST",
    session,
    authenticated: true,
    body: { message, context }
  });
}

export function fetchAdminUsers(session) {
  return request("/users", { session, authenticated: true });
}

export function fetchAdminBookings(session) {
  return request("/bookings", { session, authenticated: true });
}

export function fetchAdminPayments(session) {
  return request("/payments", { session, authenticated: true });
}

export function updatePaymentStatus(session, paymentId, status, providerReference) {
  return request(`/payments/${paymentId}/${status.toLowerCase()}`, {
    method: "PUT",
    session,
    authenticated: true,
    body: { providerReference }
  });
}
