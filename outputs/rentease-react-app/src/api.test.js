import {
  authLogin,
  authRegister,
  confirmRazorpayPayment,
  clearSession,
  createBooking,
  createPayment,
  createProperty,
  fetchAdminBookings,
  fetchAdminPayments,
  fetchAdminUsers,
  fetchBookingMessages,
  fetchMyBookings,
  fetchMyNotifications,
  fetchMyPayments,
  fetchMyProfile,
  fetchMyProperties,
  fetchOwnerBookings,
  fetchOwnerPayments,
  fetchProperties,
  getAvailability,
  loadSession,
  requestPasswordReset,
  resetPassword,
  saveSession,
  sendBookingMessage,
  updateBookingStatus,
  updateMyProfile,
  updatePaymentStatus,
  updateProperty,
  verifyResetCode
} from "./api.js";

const session = {
  token: "token-123",
  userId: 7,
  email: "tenant@example.com",
  role: "TENANT"
};

function mockFetch(payload = { ok: true }) {
  global.fetch = jest.fn().mockResolvedValue({
    ok: true,
    status: 200,
    text: jest.fn().mockResolvedValue(JSON.stringify(payload))
  });
}

function expectLastRequest(path, options = {}) {
  const [actualPath, init] = global.fetch.mock.calls.at(-1);
  expect(actualPath).toBe(path);
  expect(init.method).toBe(options.method ?? "GET");
  if (options.body !== undefined) {
    expect(JSON.parse(init.body)).toEqual(options.body);
  }
  if (options.authenticated) {
    expect(init.headers.Authorization).toBe(`Bearer ${session.token}`);
    expect(init.headers["X-Auth-User-Id"]).toBe(String(session.userId));
    expect(init.headers["X-Auth-User"]).toBe(session.email);
    expect(init.headers["X-Auth-Role"]).toBe(session.role);
  }
}

beforeEach(() => {
  localStorage.clear();
  mockFetch();
});

describe("session storage", () => {
  it("saves, loads, and clears the signed-in session", () => {
    saveSession(session);

    expect(loadSession()).toEqual(session);

    clearSession();
    expect(loadSession()).toBeNull();
  });

  it("returns raw stored data when old session data is not JSON", () => {
    localStorage.setItem("rentease-session", "legacy-token");

    expect(loadSession()).toBe("legacy-token");
  });
});

describe("auth API", () => {
  it("logs in with credentials", async () => {
    await authLogin({ email: "a@b.com", password: "secret" });

    expectLastRequest("/auth/login", {
      method: "POST",
      body: { email: "a@b.com", password: "secret" }
    });
  });

  it("registers a new user", async () => {
    const payload = { name: "Asha", email: "asha@example.com", password: "secret", role: "TENANT" };

    await authRegister(payload);

    expectLastRequest("/auth/register", { method: "POST", body: payload });
  });

  it("runs every password reset step", async () => {
    await requestPasswordReset("a@b.com");
    expectLastRequest("/auth/forgot-password", { method: "POST", body: { email: "a@b.com" } });

    await verifyResetCode("a@b.com", "123456");
    expectLastRequest("/auth/verify-reset-code", { method: "POST", body: { email: "a@b.com", code: "123456" } });

    await resetPassword("a@b.com", "123456", "new-secret");
    expectLastRequest("/auth/reset-password", {
      method: "POST",
      body: { email: "a@b.com", code: "123456", newPassword: "new-secret" }
    });
  });
});

describe("authenticated user and property API", () => {
  it("gets and updates the current profile", async () => {
    await fetchMyProfile(session);
    expectLastRequest("/users/me", { authenticated: true });

    await updateMyProfile(session, { name: "Asha" });
    expectLastRequest("/users/me", { method: "PUT", authenticated: true, body: { name: "Asha" } });
  });

  it("builds filtered property searches and property mutations", async () => {
    await fetchProperties({ query: "flat", location: "Pune", minPrice: "10000", maxPrice: "25000", booked: "false" }, session);
    expect(global.fetch).toHaveBeenCalledWith(
      "/properties?query=flat&location=Pune&minPrice=10000&maxPrice=25000&booked=false&page=0&size=100&sort=id%2Cdesc",
      expect.objectContaining({ method: "GET" })
    );
    expectLastRequest("/properties?query=flat&location=Pune&minPrice=10000&maxPrice=25000&booked=false&page=1&size=100&sort=id%2Cdesc", {
      authenticated: true
    });

    await fetchProperties({ query: "", location: "", minPrice: "", maxPrice: "", booked: "all" });
    expectLastRequest("/properties?page=1&size=100&sort=id%2Cdesc");

    await fetchMyProperties(session);
    expectLastRequest("/properties/my", { authenticated: true });

    await createProperty(session, { title: "Sea View" });
    expectLastRequest("/properties", { method: "POST", authenticated: true, body: { title: "Sea View" } });

    await updateProperty(session, 12, { price: 30000 });
    expectLastRequest("/properties/12", { method: "PUT", authenticated: true, body: { price: 30000 } });
  });
});

describe("booking and chat API", () => {
  it("covers booking availability, creation, listing, messages, and status changes", async () => {
    await getAvailability(5, "2026-05-10");
    expectLastRequest("/bookings/availability?propertyId=5&date=2026-05-10");

    await createBooking(session, { propertyId: 5, date: "2026-05-10" });
    expectLastRequest("/bookings", {
      method: "POST",
      authenticated: true,
      body: { propertyId: 5, date: "2026-05-10" }
    });

    await fetchMyBookings(session);
    expectLastRequest("/bookings/my", { authenticated: true });

    await fetchOwnerBookings(session);
    expectLastRequest("/bookings/owner/my", { authenticated: true });

    await fetchBookingMessages(session, 9);
    expectLastRequest("/bookings/9/messages", { authenticated: true });

    await sendBookingMessage(session, 9, "Hello");
    expectLastRequest("/bookings/9/messages", { method: "POST", authenticated: true, body: { message: "Hello" } });

    await updateBookingStatus(session, 9, "CONFIRMED");
    expectLastRequest("/bookings/9/status", { method: "PUT", authenticated: true, body: { status: "CONFIRMED" } });
  });
});

describe("payments, notifications, and admin API", () => {
  it("covers payment and notification functions", async () => {
    await createPayment(session, { bookingId: 9, amount: 25000 });
    expectLastRequest("/payments", { method: "POST", authenticated: true, body: { bookingId: 9, amount: 25000 } });

    await confirmRazorpayPayment(session, 4, {
      razorpayPaymentId: "pay_1",
      razorpayOrderId: "order_1",
      razorpaySignature: "sig_1"
    });
    expectLastRequest("/payments/4/razorpay/confirm", {
      method: "POST",
      authenticated: true,
      body: {
        razorpayPaymentId: "pay_1",
        razorpayOrderId: "order_1",
        razorpaySignature: "sig_1"
      }
    });

    await fetchMyPayments(session);
    expectLastRequest("/payments/my", { authenticated: true });

    await fetchOwnerPayments(session);
    expectLastRequest("/payments/owner/my", { authenticated: true });

    await updatePaymentStatus(session, 4, "SUCCESS", "PROV-1");
    expectLastRequest("/payments/4/success", { method: "PUT", authenticated: true, body: { providerReference: "PROV-1" } });

    await fetchMyNotifications(session);
    expectLastRequest("/notifications/my", { authenticated: true });
  });

  it("covers admin list functions", async () => {
    await fetchAdminUsers(session);
    expectLastRequest("/users", { authenticated: true });

    await fetchAdminBookings(session);
    expectLastRequest("/bookings", { authenticated: true });

    await fetchAdminPayments(session);
    expectLastRequest("/payments", { authenticated: true });
  });
});

describe("friendly errors", () => {
  it("uses a clear wrong-password-or-email message for login failures", async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: false,
      status: 401,
      text: jest.fn().mockResolvedValue(JSON.stringify({ message: "bad credentials" }))
    });

    await expect(authLogin({ email: "a@b.com", password: "bad" })).rejects.toThrow("Wrong Password or Email");
  });

  it("does not show raw failed-to-fetch text when a service is down", async () => {
    global.fetch = jest.fn().mockRejectedValue(new TypeError("Failed to fetch"));

    await expect(authLogin({ email: "a@b.com", password: "secret" })).rejects.toThrow(
      "Login service is not reachable. Please start auth-service and gateway-service, then try again."
    );
  });

  it("tells reset users to sign up when the email is not registered", async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: false,
      status: 404,
      text: jest.fn().mockResolvedValue(JSON.stringify({ message: "Email is not registered" }))
    });

    await expect(requestPasswordReset("missing@example.com")).rejects.toThrow(
      "You are not registered. Please sign up first."
    );
  });

  it("asks login users to sign up when the email is not registered", async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: false,
      status: 400,
      text: jest.fn().mockResolvedValue(JSON.stringify({ message: "Email is not registered" }))
    });

    await expect(authLogin({ email: "missing@example.com", password: "secret" })).rejects.toThrow(
      "Please sign up first."
    );
  });

  it("prioritizes unregistered email over wrong password for login errors", async () => {
    global.fetch = jest.fn().mockResolvedValue({
      ok: false,
      status: 401,
      text: jest.fn().mockResolvedValue(JSON.stringify({ message: "Email is not registered" }))
    });

    await expect(authLogin({ email: "missing@example.com", password: "secret" })).rejects.toThrow(
      "Please sign up first."
    );
  });
});
