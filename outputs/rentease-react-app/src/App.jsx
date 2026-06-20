import React, { useEffect, useMemo, useRef, useState } from "react";
import {
  askChatbot,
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

const emptyLogin = { email: "", password: "" };
const emptyRegister = { name: "", email: "", password: "", role: "TENANT" };
const emptyReset = { email: "", code: "", newPassword: "", confirmPassword: "" };
const emptyFilters = { query: "", location: "", minPrice: "", maxPrice: "", booked: "false" };
const emptyProperty = { title: "", location: "", price: "", imageUrl: "" };
const emptyPaymentEntry = {
  upiApp: "Google Pay",
  upiId: "",
  cardNumber: "",
  cardName: "",
  cardExpiry: "",
  cardCvv: "",
  emiMonths: "6",
  interestRate: "14"
};

const propertyPhotos = [
  "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1200&q=80",
  "https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?auto=format&fit=crop&w=1200&q=80",
  "https://images.unsplash.com/photo-1600566753190-17f0baa2a6c3?auto=format&fit=crop&w=1200&q=80",
  "https://images.unsplash.com/photo-1600210492486-724fe5c67fb0?auto=format&fit=crop&w=1200&q=80",
  "https://images.unsplash.com/photo-1600607687644-c7171b42498f?auto=format&fit=crop&w=1200&q=80",
  "https://images.unsplash.com/photo-1600047509807-ba8f99d2cdde?auto=format&fit=crop&w=1200&q=80"
];

const roleOptions = [
  {
    value: "TENANT",
    title: "Tenant",
    summary: "Explore rentals, reserve dates, pay securely, and track alerts."
  },
  {
    value: "OWNER",
    title: "Owner",
    summary: "Publish properties, review booking requests, and manage payout visibility."
  },
  {
    value: "ADMIN",
    title: "Admin",
    summary: "Oversee users, bookings, payments, and platform-wide activity."
  }
];

function propertyImage(property) {
  if (property?.imageUrl) {
    return property.imageUrl;
  }

  const source = `${property?.title ?? ""}${property?.location ?? ""}${property?.id ?? ""}`;
  const index = Array.from(source).reduce((sum, char) => sum + char.charCodeAt(0), 0) % propertyPhotos.length;
  return propertyPhotos[index];
}

function mapSearchUrl(location) {
  if (!location) {
    return "#";
  }
  return `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(location)}`;
}

function addOneMonth(value) {
  const date = new Date(value);
  date.setMonth(date.getMonth() + 1);
  return date;
}

function formatDateTime(value) {
  if (!value) {
    return "";
  }
  return new Date(value).toLocaleDateString(undefined, {
    year: "numeric",
    month: "short",
    day: "numeric"
  });
}

function todayIso() {
  const date = new Date();
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().slice(0, 10);
}

const durationOptions = [
  { months: 1, label: "1 month" },
  { months: 2, label: "2 months" },
  { months: 3, label: "3 months" },
  { months: 6, label: "6 months" },
  { months: 12, label: "1 year" },
  { months: 17, label: "1 year 5 months" },
  { months: 24, label: "2 years" },
  { months: 36, label: "3 years" }
];

function durationLabel(months) {
  const numericMonths = Number(months || 1);
  const years = Math.floor(numericMonths / 12);
  const remainingMonths = numericMonths % 12;
  if (years && remainingMonths) {
    return `${years} ${years === 1 ? "year" : "years"} ${remainingMonths} ${remainingMonths === 1 ? "month" : "months"}`;
  }
  if (years) {
    return `${years} ${years === 1 ? "year" : "years"}`;
  }
  return `${numericMonths} ${numericMonths === 1 ? "month" : "months"}`;
}

function addMonthsToIsoDate(startDate, months) {
  if (!startDate) {
    return "";
  }
  const date = new Date(`${startDate}T00:00:00`);
  date.setMonth(date.getMonth() + Number(months || 1));
  date.setDate(date.getDate() - 1);
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().slice(0, 10);
}

function addDaysToIsoDate(value, days) {
  if (!value) {
    return "";
  }
  const date = new Date(`${value}T00:00:00`);
  date.setDate(date.getDate() + days);
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().slice(0, 10);
}

function checkoutDateForDuration(startDate, months) {
  if (!startDate) {
    return "";
  }
  const date = new Date(`${startDate}T00:00:00`);
  date.setMonth(date.getMonth() + Number(months || 1));
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().slice(0, 10);
}

function monthsFromStayDates(startDate, endDate) {
  if (!startDate || !endDate) {
    return 1;
  }
  const checkoutDate = addDaysToIsoDate(endDate, 1);
  const start = new Date(`${startDate}T00:00:00`);
  const checkout = new Date(`${checkoutDate}T00:00:00`);
  const calendarMonths = (checkout.getFullYear() - start.getFullYear()) * 12
    + checkout.getMonth()
    - start.getMonth();

  if (calendarMonths > 0 && checkout.getDate() === start.getDate()) {
    return calendarMonths;
  }

  const days = Math.max(1, Math.ceil((checkout - start) / 86400000));
  return Math.max(1, Math.ceil(days / 30));
}

function bookingDurationMonths(booking) {
  const savedDuration = Number(booking.durationMonths);
  if (savedDuration > 0) {
    return savedDuration;
  }
  return monthsFromStayDates(bookingStartDate(booking), bookingEndDate(booking));
}

function bookingTotalAmount(booking, fallbackPrice = 0) {
  const total = Number(booking.totalAmount);
  if (total > 0) {
    return total;
  }
  return Number(booking.monthlyRent || fallbackPrice || 0) * bookingDurationMonths(booking);
}

function moneyLabel(amount) {
  const numericAmount = Number(amount);
  return numericAmount > 0 ? `INR ${numericAmount.toLocaleString("en-IN")}` : "Amount pending";
}

function paymentAmountForBooking(booking, fallbackPrice = 0) {
  return bookingTotalAmount(booking, fallbackPrice);
}

function loadRazorpayCheckout() {
  if (window.Razorpay) {
    return Promise.resolve();
  }

  return new Promise((resolve, reject) => {
    const existingScript = document.querySelector('script[src="https://checkout.razorpay.com/v1/checkout.js"]');
    if (existingScript) {
      existingScript.addEventListener("load", resolve, { once: true });
      existingScript.addEventListener("error", reject, { once: true });
      return;
    }

    const script = document.createElement("script");
    script.src = "https://checkout.razorpay.com/v1/checkout.js";
    script.onload = resolve;
    script.onerror = () => reject(new Error("Razorpay checkout could not load. Check internet connection and Razorpay keys."));
    document.body.appendChild(script);
  });
}

function isRealRazorpayOrder(payment) {
  return payment?.gatewayProvider === "RAZORPAY"
    && payment?.clientSecret
    && typeof payment.providerReference === "string"
    && payment.providerReference.startsWith("order_");
}

function razorpayMethodOptions(paymentMethod) {
  const method = String(paymentMethod || "UPI").toUpperCase();
  return {
    upi: method === "UPI",
    card: method === "CARD" || method === "EMI",
    emi: method === "EMI",
    netbanking: false,
    wallet: false,
    paylater: false
  };
}

function formatCardNumber(value) {
  return value.replace(/\D/g, "").slice(0, 16).replace(/(.{4})/g, "$1 ").trim();
}

function formatCardExpiry(value) {
  const digits = value.replace(/\D/g, "").slice(0, 4);
  if (digits.length <= 2) {
    return digits;
  }
  return `${digits.slice(0, 2)}/${digits.slice(2)}`;
}

function bookingStartDate(booking) {
  return booking.startDate ?? booking.date ?? "";
}

function bookingEndDate(booking) {
  return booking.endDate ?? booking.date ?? "";
}

function bookingDateLabel(booking) {
  const startDate = bookingStartDate(booking);
  const endDate = bookingEndDate(booking);
  const durationMonths = bookingDurationMonths(booking);
  const checkoutDate = booking.durationMonths
    ? checkoutDateForDuration(startDate, booking.durationMonths)
    : addDaysToIsoDate(endDate, 1);
  const dateText = startDate && checkoutDate && startDate !== checkoutDate ? `${startDate} to ${checkoutDate}` : startDate;
  return durationMonths ? `${dateText} checkout (${durationLabel(durationMonths)})` : dateText;
}

function latestPaymentForBooking(payments, bookingId, status) {
  return payments
    .filter((payment) => String(payment.bookingId) === String(bookingId))
    .filter((payment) => !status || payment.status === status)
    .sort((left, right) => new Date(right.updatedAt || right.createdAt) - new Date(left.updatedAt || left.createdAt))[0];
}

function visiblePayments(payments) {
  return payments ?? [];
}

function dashboardSubtitle(role, activeView) {
  if (role === "TENANT") {
    return {
      overview: "Search verified homes, compare rates, and place bookings without leaving the app.",
      bookings: "Stay on top of booking dates, payment steps, and owner responses.",
      payments: "Track every rental payment and provider reference from one place.",
      chat: "Coordinate with owners directly inside each booking conversation.",
      profile: "Keep your identity, notifications, and account details current."
    }[activeView];
  }

  if (role === "OWNER") {
    return {
      overview: "Run your rental portfolio with listing, booking, payment, and conversation visibility.",
      properties: "Create polished listings and keep inventory details current for tenants.",
      requests: "Review booking demand and respond quickly to tenant activity.",
      payments: "Monitor the income trail connected to your property bookings.",
      chat: "Reply to tenant questions in dedicated booking threads.",
      profile: "Maintain account details and stay updated on platform activity."
    }[activeView];
  }

  return {
    overview: "See operational health across users, inventory, bookings, payments, and conversations.",
    users: "Review who is using the platform and how accounts are distributed.",
    requests: "Monitor all booking activity and spot issues quickly.",
    payments: "Manage payment outcomes and operational reconciliation.",
    chat: "Inspect booking conversations across the entire platform.",
    profile: "Keep admin account details and notification visibility in sync."
  }[activeView];
}

function App() {
  const [session, setSession] = useState(() => loadSession());
  const [authMode, setAuthMode] = useState("login");
  const [activeView, setActiveView] = useState("overview");
  const [loginForm, setLoginForm] = useState(emptyLogin);
  const [registerForm, setRegisterForm] = useState(emptyRegister);
  const [resetForm, setResetForm] = useState(emptyReset);
  const [passwordVisibility, setPasswordVisibility] = useState({
    login: false,
    signup: false,
    resetNew: false,
    resetConfirm: false
  });
  const [resetStep, setResetStep] = useState("request");
  const [filters, setFilters] = useState(emptyFilters);
  const [propertyForm, setPropertyForm] = useState(emptyProperty);
  const [profileForm, setProfileForm] = useState({ name: "" });
  const [profile, setProfile] = useState(null);
  const [properties, setProperties] = useState([]);
  const [propertyCatalog, setPropertyCatalog] = useState([]);
  const [myProperties, setMyProperties] = useState([]);
  const [myBookings, setMyBookings] = useState([]);
  const [ownerBookings, setOwnerBookings] = useState([]);
  const [myPayments, setMyPayments] = useState([]);
  const [ownerPayments, setOwnerPayments] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [adminUsers, setAdminUsers] = useState([]);
  const [adminBookings, setAdminBookings] = useState([]);
  const [adminPayments, setAdminPayments] = useState([]);
  const [bookingDrafts, setBookingDrafts] = useState({});
  const [availabilityMap, setAvailabilityMap] = useState({});
  const [paymentDrafts, setPaymentDrafts] = useState({});
  const [paymentCheckout, setPaymentCheckout] = useState(null);
  const [paymentEntry, setPaymentEntry] = useState(emptyPaymentEntry);
  const [paymentReviewDrafts, setPaymentReviewDrafts] = useState({});
  const [chatMessagesByBooking, setChatMessagesByBooking] = useState({});
  const [chatDrafts, setChatDrafts] = useState({});
  const [assistantMessages, setAssistantMessages] = useState([
    { sender: "assistant", text: "Hi. Ask me about bookings, payments, login, or owner actions." }
  ]);
  const [assistantDraft, setAssistantDraft] = useState("");
  const [assistantOpen, setAssistantOpen] = useState(false);
  const [openChatBookingId, setOpenChatBookingId] = useState(null);
  const [editingPropertyId, setEditingPropertyId] = useState(null);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [toasts, setToasts] = useState([]);
  const notificationCountRef = useRef(0);

  const role = session?.role ?? "";
  const isTenant = role === "TENANT";
  const isOwner = role === "OWNER";
  const isAdmin = role === "ADMIN";
  const minBookingDate = todayIso();

  useEffect(() => {
    if (!session) {
      return;
    }
    void hydrateApp(session);
  }, [session]);

  useEffect(() => {
    if (!message) {
      return;
    }
    pushToast(message, "success");
  }, [message]);

  useEffect(() => {
    if (!error) {
      return;
    }
    pushToast(error, "error");
  }, [error]);

  useEffect(() => {
    if (!session) {
      notificationCountRef.current = 0;
      return;
    }

    if (notifications.length > notificationCountRef.current && notifications.length > 0) {
      const latest = notifications[0];
      pushToast(latest.message, "info");
    }

    notificationCountRef.current = notifications.length;
  }, [notifications, session]);

  const statCards = useMemo(() => {
    if (!session) {
      return [
        { label: "Protected APIs", value: "6" },
        { label: "Role journeys", value: "3" },
        { label: "Gateway entry", value: "8080" }
      ];
    }

    if (isTenant) {
      return [
        { label: "Open rentals", value: String(properties.length) },
        { label: "My bookings", value: String(myBookings.length) },
        { label: "My payments", value: String(myPayments.length) }
      ];
    }

    if (isOwner) {
      return [
        { label: "My properties", value: String(myProperties.length) },
        { label: "Booking requests", value: String(ownerBookings.length) },
        { label: "Property payments", value: String(ownerPayments.length) }
      ];
    }

    return [
      { label: "Users", value: String(adminUsers.length) },
      { label: "Bookings", value: String(adminBookings.length) },
      { label: "Payments", value: String(adminPayments.length) }
    ];
  }, [adminBookings.length, adminPayments.length, adminUsers.length, isOwner, isTenant, myBookings.length, myPayments.length, myProperties.length, ownerBookings.length, ownerPayments.length, properties.length, session]);

  const navItems = useMemo(() => {
    if (!session) {
      return [];
    }

    if (isTenant) {
      return [
        { id: "overview", label: "Discover" },
        { id: "bookings", label: "My Bookings" },
        { id: "payments", label: "Payments" },
        { id: "chat", label: "Messages" },
        { id: "profile", label: "Profile & Alerts" }
      ];
    }

    if (isOwner) {
      return [
        { id: "overview", label: "Owner Overview" },
        { id: "properties", label: "Manage Properties" },
        { id: "requests", label: "Booking Requests" },
        { id: "payments", label: "Property Payments" },
        { id: "chat", label: "Messages" },
        { id: "profile", label: "Profile & Alerts" }
      ];
    }

    return [
      { id: "overview", label: "Admin Overview" },
      { id: "users", label: "Users" },
      { id: "requests", label: "Bookings" },
      { id: "payments", label: "Payments" },
      { id: "chat", label: "Messages" },
      { id: "profile", label: "Profile & Alerts" }
    ];
  }, [isOwner, isTenant, session]);

  async function execute(action, successText = "") {
    setLoading(true);
    setError("");
    if (successText) {
      setMessage("");
    }

    try {
      const result = await action();
      if (successText) {
        setMessage(successText);
      }
      return result;
    } catch (caught) {
      setError(caught?.message ?? "Something went wrong.");
      return null;
    } finally {
      setLoading(false);
    }
  }

  function pushToast(text, tone = "info") {
    const id = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
    setToasts((current) => [...current, { id, text, tone }].slice(-4));
    window.setTimeout(() => {
      setToasts((current) => current.filter((item) => item.id !== id));
    }, 3600);
  }

  function paymentDraftFor(booking) {
    const amount = paymentAmountForBooking(booking, propertyPriceForBooking(booking));
    return paymentDrafts[booking.id] ?? {
      amount: amount || "",
      currency: "INR",
      paymentMethod: "UPI"
    };
  }

  function paymentStateForBooking(booking) {
    if (booking.status === "CANCELLED") {
      return {
        canPay: false,
        title: "Booking cancelled",
        note: "The owner cancelled this booking, so the payment option is removed."
      };
    }

    if (booking.status !== "CONFIRMED") {
      return {
        canPay: false,
        title: "Owner review pending",
        note: "Your request is sent. Once the owner accepts it, direct payment and EMI options open here."
      };
    }

    const successfulPayment = latestPaymentForBooking(myPayments, booking.id, "SUCCESS");
    if (successfulPayment) {
      const dueAt = successfulPayment.nextPaymentDueAt
        ? new Date(successfulPayment.nextPaymentDueAt)
        : addOneMonth(successfulPayment.updatedAt || successfulPayment.createdAt);

      if (dueAt > new Date()) {
        return {
          canPay: false,
          title: "Payment completed",
          note: `Next rent payment will appear on ${formatDateTime(dueAt)}.`
        };
      }

      return {
        canPay: true,
        title: "Monthly payment due",
        note: `${booking.propertyTitle} payment needs to be done.`
      };
    }

    const openPayment = latestPaymentForBooking(myPayments, booking.id);
    if (openPayment && ["INITIATED", "PROCESSING"].includes(openPayment.status)) {
      return {
        canPay: false,
        title: "Payment in progress",
        note: "This payment is already created. Wait for it to complete or contact admin."
      };
    }

    return {
      canPay: true,
      title: "Payment pending",
      note: "Complete the first rent payment for this booking."
    };
  }

  function updatePaymentDraft(bookingId, updates) {
    setPaymentDrafts((current) => ({
      ...current,
      [bookingId]: {
        ...(current[bookingId] ?? {}),
        ...updates
      }
    }));
  }

  function updateBookingDraft(propertyId, currentDraft, updates) {
    setBookingDrafts((current) => ({
      ...current,
      [propertyId]: {
        ...currentDraft,
        ...updates
      }
    }));
    setAvailabilityMap((current) => {
      const next = { ...current };
      delete next[propertyId];
      return next;
    });
  }

  function propertyPriceForBooking(booking) {
    return [...propertyCatalog, ...properties].find((item) => String(item.id) === String(booking.propertyId))?.price ?? 0;
  }

  async function refreshPublicProperties(currentFilters) {
    if (!session) {
      setProperties([]);
      setPropertyCatalog([]);
      return;
    }

    const result = await execute(() => fetchProperties(currentFilters, session));
    if (result) {
      setProperties(result);
    }
  }

  async function hydrateApp(currentSession) {
    setLoading(true);
    setError("");

    try {
      const tasks = [
        fetchProperties(filters, currentSession),
        fetchProperties({ ...emptyFilters, booked: "all", size: 200 }, currentSession),
        fetchMyProfile(currentSession),
        fetchMyNotifications(currentSession),
        isTenant ? fetchMyBookings(currentSession) : Promise.resolve([]),
        isTenant ? fetchMyPayments(currentSession) : Promise.resolve([]),
        isOwner ? fetchMyProperties(currentSession) : Promise.resolve([]),
        isOwner ? fetchOwnerBookings(currentSession) : Promise.resolve([]),
        isOwner ? fetchOwnerPayments(currentSession) : Promise.resolve([]),
        isAdmin ? fetchAdminUsers(currentSession) : Promise.resolve([]),
        isAdmin ? fetchAdminBookings(currentSession) : Promise.resolve([]),
        isAdmin ? fetchAdminPayments(currentSession) : Promise.resolve([])
      ];

      const results = await Promise.allSettled(tasks);
      const [
        publicProperties,
        allProperties,
        nextProfile,
        nextNotifications,
        tenantBookings,
        tenantPayments,
        ownerPropertyList,
        ownerBookingList,
        ownerPaymentList,
        users,
        bookings,
        payments
      ] = results.map((result) => (result.status === "fulfilled" ? result.value : null));

      if (publicProperties) setProperties(publicProperties);
      if (allProperties) setPropertyCatalog(allProperties);
      if (nextProfile) {
        setProfile(nextProfile);
        setProfileForm({ name: nextProfile?.name ?? "" });
      }
      if (nextNotifications) setNotifications(nextNotifications);
      if (tenantBookings) setMyBookings(tenantBookings);
      if (tenantPayments) setMyPayments(visiblePayments(tenantPayments));
      if (ownerPropertyList) setMyProperties(ownerPropertyList);
      if (ownerBookingList) setOwnerBookings(ownerBookingList);
      if (ownerPaymentList) setOwnerPayments(visiblePayments(ownerPaymentList));
      if (users) setAdminUsers(users);
      if (bookings) setAdminBookings(bookings);
      if (payments) setAdminPayments(visiblePayments(payments));

      const firstFailure = results.find((result) => result.status === "rejected");
      if (firstFailure) {
        setError(firstFailure.reason?.message ?? "Some dashboard details could not load. You can still continue and refresh in a moment.");
      }
    } finally {
      setLoading(false);
    }
  }

  async function onLoginSubmit(event) {
    event.preventDefault();
    const nextSession = await execute(() => authLogin(loginForm), "Welcome back. Your workspace is ready.");
    if (!nextSession) {
      return;
    }
    saveSession(nextSession);
    setSession(nextSession);
    setActiveView("overview");
    setLoginForm(emptyLogin);
  }

  async function onRegisterSubmit(event) {
    event.preventDefault();
    const signupRole = ["TENANT", "OWNER"].includes(registerForm.role) ? registerForm.role : "TENANT";
    const registration = await execute(
      () => authRegister({ ...registerForm, role: signupRole }),
      "Account created. Please sign in with your new details."
    );
    if (!registration) {
      return;
    }
    setAuthMode("login");
    setLoginForm({ email: registerForm.email, password: "" });
    setRegisterForm(emptyRegister);
  }

  async function onForgotPasswordSubmit(event) {
    event.preventDefault();
    const result = await execute(
      () => requestPasswordReset(resetForm.email),
      "Reset code sent. Check your email, then enter the code here."
    );
    if (result) {
      setResetStep("verify");
    }
  }

  async function onVerifyResetCodeSubmit(event) {
    event.preventDefault();
    const result = await execute(
      () => verifyResetCode(resetForm.email, resetForm.code),
      "Code verified. Add your new password now."
    );
    if (result) {
      setResetStep("reset");
    }
  }

  async function onResetPasswordSubmit(event) {
    event.preventDefault();
    if (resetForm.newPassword !== resetForm.confirmPassword) {
      setError("New password and confirm password must match.");
      return;
    }
    const result = await execute(
      () => resetPassword(resetForm.email, resetForm.code, resetForm.newPassword),
      "Password changed. Please sign in with the new password."
    );
    if (result) {
      setAuthMode("login");
      setLoginForm({ email: resetForm.email, password: "" });
      setResetForm(emptyReset);
      setResetStep("request");
    }
  }

  function togglePasswordVisibility(field) {
    setPasswordVisibility((current) => ({
      ...current,
      [field]: !current[field]
    }));
  }

  function onPropertyImageFile(event) {
    const file = event.target.files?.[0];
    if (!file) {
      return;
    }
    if (!file.type.startsWith("image/")) {
      setError("Choose an image file for the property photo.");
      return;
    }
    const reader = new FileReader();
    reader.onload = () => {
      setPropertyForm((current) => ({ ...current, imageUrl: String(reader.result) }));
      setMessage("Photo added from your computer.");
    };
    reader.readAsDataURL(file);
  }

  function onLogout() {
    clearSession();
    setSession(null);
    setProfile(null);
    setProperties([]);
    setPropertyCatalog([]);
    setMyProperties([]);
    setMyBookings([]);
    setOwnerBookings([]);
    setMyPayments([]);
    setOwnerPayments([]);
    setPaymentCheckout(null);
    setNotifications([]);
    setAdminUsers([]);
    setAdminBookings([]);
    setAdminPayments([]);
    setMessage("You are signed out. Come back anytime.");
    setError("");
  }

  async function onSearchSubmit(event) {
    event.preventDefault();
    await refreshPublicProperties(filters);
  }

  function removeUnavailableProperty(propertyId) {
    setProperties((current) =>
      current.map((property) =>
        String(property.id) === String(propertyId) ? { ...property, booked: true } : property
      )
    );
  }

  async function onCheckAvailability(propertyId) {
    const draft = bookingDrafts[propertyId] ?? {};
    if (!draft.startDate) {
      setError("Pick a start date first, then I can check availability for you.");
      return;
    }
    if (draft.startDate < minBookingDate) {
      setError("Please choose today or a future date.");
      return;
    }
    const durationMonths = Number(draft.durationMonths || 1);
    const endDate = addMonthsToIsoDate(draft.startDate, durationMonths);
    const result = await execute(
      () => getAvailability(propertyId, draft.startDate, endDate),
      "Availability checked. You can book this stay if it works for you."
    );
    if (result) {
      setAvailabilityMap((current) => ({ ...current, [propertyId]: result }));
      if (!result.available) {
        removeUnavailableProperty(propertyId);
        setError("This property already has an accepted booking for those dates. I removed it from open rentals; choose another open rental.");
      }
    }
  }

  async function onCreateBooking(property) {
    const draft = bookingDrafts[property.id] ?? {};
    if (!draft.startDate) {
      setError("Choose your start date first so the owner knows exactly when you want the property.");
      return;
    }
    if (draft.startDate < minBookingDate) {
      setError("Please choose today or a future date.");
      return;
    }

    const durationMonths = Number(draft.durationMonths || 1);
    const endDate = addMonthsToIsoDate(draft.startDate, durationMonths);
    const created = await execute(
      () =>
        createBooking(session, {
          propertyId: property.id,
          propertyName: property.title,
          date: draft.startDate,
          startDate: draft.startDate,
          endDate,
          durationMonths
        }),
      "Booking request sent. You can track the owner response in My Bookings."
    );

    if (!created) {
      return;
    }

    setMyBookings((current) => [created, ...current]);

    setBookingDrafts((current) => ({
      ...current,
      [property.id]: { startDate: "", durationMonths: 1 }
    }));
    await hydrateApp(session);
  }

  async function onCreatePayment(booking) {
    const draft = paymentDraftFor(booking);
    const amount = paymentAmountForBooking(booking, propertyPriceForBooking(booking));

    const created = await execute(
      () =>
        createPayment(session, {
          bookingId: booking.id,
          amount: draft.amount || amount || 1,
          currency: draft.currency || "INR",
          paymentMethod: draft.paymentMethod || "UPI"
        }),
      "Payment request created. Track the payment status from your Payments page."
    );

    if (!created) {
      return;
    }

    setPaymentEntry(emptyPaymentEntry);
    setPaymentCheckout({
      booking,
      payment: created,
      method: draft.paymentMethod || created.paymentMethod || "UPI",
      amount: created.amount || draft.amount || amount || 1,
      currency: created.currency || draft.currency || "INR"
    });

    setPaymentDrafts((current) => ({
      ...current,
      [booking.id]: {
        amount: "",
        currency: "INR",
        paymentMethod: "UPI"
      }
    }));
    await hydrateApp(session);
  }

  function validatePaymentEntry() {
    const method = String(paymentCheckout?.method || "UPI").toUpperCase();
    if (method === "UPI") {
      if (!paymentEntry.upiApp) {
        return "Select a UPI app first.";
      }
      const upiId = paymentEntry.upiId.trim();
      if (!/^[a-zA-Z0-9][\w.-]{1,}@[a-zA-Z][\w.-]{1,}$/.test(upiId)) {
        return "Enter a valid UPI ID like name@bank.";
      }
    }
    if (method === "CARD" || method === "EMI") {
      const cardNumber = paymentEntry.cardNumber.replace(/\D/g, "");
      if (cardNumber.length !== 16) {
        return "Enter a valid 16 digit card number.";
      }
      if (paymentEntry.cardName.trim().length < 3) {
        return "Enter the card holder name.";
      }
      if (!/^\d{2}\/\d{2}$/.test(paymentEntry.cardExpiry)) {
        return "Enter card expiry as MM/YY.";
      }
      const expiryMonth = Number(paymentEntry.cardExpiry.slice(0, 2));
      if (expiryMonth < 1 || expiryMonth > 12) {
        return "Enter a valid expiry month.";
      }
      if (!/^\d{3}$/.test(paymentEntry.cardCvv)) {
        return "Enter a valid 3 digit CVV.";
      }
    }
    if (method === "EMI") {
      if (!paymentEntry.emiMonths || !paymentEntry.interestRate) {
        return "Select EMI months and interest rate.";
      }
      if (Number(paymentEntry.emiMonths) < 3 || Number(paymentEntry.interestRate) <= 0) {
        return "Select valid EMI months and interest rate.";
      }
    }
    return "";
  }

  async function openRazorpayCheckout() {
    const { booking, payment, method, amount, currency } = paymentCheckout;
    await loadRazorpayCheckout();
    const checkout = new window.Razorpay({
      key: payment.clientSecret,
      amount: Math.round(Number(amount || 1) * 100),
      currency,
      name: "Rent Ease",
      description: booking.propertyTitle || "Rental payment",
      order_id: payment.providerReference,
      prefill: {
        email: session.email,
        method: String(method).toLowerCase()
      },
      method: razorpayMethodOptions(method),
      retry: {
        enabled: true,
        max_count: 2
      },
      theme: {
        color: "#0f6d68"
      },
      handler: async (response) => {
        const confirmed = await execute(
          () =>
            confirmRazorpayPayment(session, payment.id, {
              razorpayPaymentId: response.razorpay_payment_id,
              razorpayOrderId: response.razorpay_order_id,
              razorpaySignature: response.razorpay_signature
            }),
          "Payment completed. Your next rent payment will appear when it is due."
        );
        if (confirmed) {
          setPaymentCheckout(null);
          await hydrateApp(session);
        }
      },
      modal: {
        ondismiss: () => {
          setMessage("Razorpay checkout closed. You can try payment again from this booking.");
        }
      }
    });
    checkout.on("payment.failed", (response) => {
      setError(response?.error?.description || "Payment failed. Please check the details and try again.");
    });
    checkout.open();
  }

  async function completePaymentCheckout() {
    const validationMessage = validatePaymentEntry();
    if (validationMessage) {
      setError(validationMessage);
      return;
    }
    setError("");
    if (isRealRazorpayOrder(paymentCheckout.payment)) {
      await openRazorpayCheckout();
      return;
    }
    setPaymentCheckout(null);
    setMessage("Payment completed. Your next rent payment will appear when it is due.");
  }

  async function openBookingChat(bookingId) {
    const messages = await execute(() => fetchBookingMessages(session, bookingId));
    if (!messages) {
      return;
    }

    setChatMessagesByBooking((current) => ({
      ...current,
      [bookingId]: messages
    }));
    setOpenChatBookingId(bookingId);
    setActiveView("chat");
  }

  async function onSendChatMessage(bookingId) {
    const text = (chatDrafts[bookingId] ?? "").trim();
    if (!text) {
      setError("Type a short message first, then send it to the conversation.");
      return;
    }

    const sent = await execute(() => sendBookingMessage(session, bookingId, text), "Message sent. The conversation is up to date.");
    if (!sent) {
      return;
    }

    setChatMessagesByBooking((current) => ({
      ...current,
      [bookingId]: [...(current[bookingId] ?? []), sent]
    }));
    setChatDrafts((current) => ({
      ...current,
      [bookingId]: ""
    }));
  }

  async function onAskAssistant(event) {
    event.preventDefault();
    const text = assistantDraft.trim();
    if (!text) {
      return;
    }

    setAssistantMessages((current) => [...current, { sender: "user", text }]);
    setAssistantDraft("");

    const response = await execute(() => askChatbot(session, text, `${role}:${activeView}`));
    setAssistantMessages((current) => [
      ...current,
      { sender: "assistant", text: response?.answer ?? "I could not reach the assistant service right now." }
    ]);
  }

  async function onSaveProperty(event) {
    event.preventDefault();
    const action = editingPropertyId
      ? () => updateProperty(session, editingPropertyId, propertyForm)
      : () => createProperty(session, propertyForm);

    const saved = await execute(
      action,
      editingPropertyId
        ? "Property updated. Tenants will see the latest details."
        : "Property added. Tenants can now discover this listing."
    );
    if (!saved) {
      return;
    }

    setPropertyForm(emptyProperty);
    setEditingPropertyId(null);
    await hydrateApp(session);
  }

  async function onOwnerBookingStatus(bookingId, status) {
    const updated = await execute(() => updateBookingStatus(session, bookingId, status), `Booking moved to ${status}.`);
    if (updated) {
      await hydrateApp(session);
    }
  }

  async function onAdminPaymentStatus(paymentId) {
    const draft = paymentReviewDrafts[paymentId];
    if (!draft?.status || !draft?.providerReference) {
      setError("Choose a payment status and enter the provider reference before updating this payment.");
      return;
    }

    const updated = await execute(
      () => updatePaymentStatus(session, paymentId, draft.status, draft.providerReference),
      "Payment updated. The user will now see the latest status."
    );
    if (updated) {
      await hydrateApp(session);
    }
  }

  async function onProfileSave(event) {
    event.preventDefault();
    const updated = await execute(() => updateMyProfile(session, profileForm), "Profile saved. Your account details are current.");
    if (updated) {
      setProfile(updated);
    }
  }

  function beginPropertyEdit(property) {
    setEditingPropertyId(property.id);
    setPropertyForm({
      title: property.title ?? "",
      location: property.location ?? "",
      price: String(property.price ?? ""),
      imageUrl: property.imageUrl ?? ""
    });
    setActiveView("properties");
  }

  function availableChatBookings() {
    if (isTenant) {
      return myBookings;
    }
    if (isOwner) {
      return ownerBookings;
    }
    return adminBookings;
  }

  if (!session) {
    return (
      <div className="auth-page">
        <section className="auth-hero">
          <div className="auth-card">
            <div className="auth-card-header">
              <p className="eyebrow">Rent Ease</p>
              <h2>{authMode === "signup" ? "Create account" : authMode === "forgot" ? "Reset password" : "Login"}</h2>
            </div>

            <div className="auth-tabs">
              <button
                type="button"
                className={authMode === "login" ? "is-active" : ""}
                onClick={() => setAuthMode("login")}
              >
                Login
              </button>
              <button
                type="button"
                className={authMode === "signup" ? "is-active" : ""}
                onClick={() => setAuthMode("signup")}
              >
                Sign Up
              </button>
            </div>

            {message ? <p className="feedback success">{message}</p> : null}
            {error ? <p className="feedback error">{error}</p> : null}

            {authMode === "login" ? (
              <form className="auth-form" onSubmit={onLoginSubmit}>
                <label>
                  <span>Email address</span>
                  <input
                    type="email"
                    value={loginForm.email}
                    onChange={(event) => setLoginForm({ ...loginForm, email: event.target.value })}
                    required
                  />
                </label>
                <label>
                  <span>Password</span>
                  <div className="password-field">
                    <input
                      type={passwordVisibility.login ? "text" : "password"}
                      value={loginForm.password}
                      onChange={(event) => {
                        setError("");
                        setLoginForm({ ...loginForm, password: event.target.value });
                      }}
                      required
                    />
                    <button type="button" onClick={() => togglePasswordVisibility("login")}>
                      {passwordVisibility.login ? "Hide" : "Show"}
                    </button>
                  </div>
                </label>
                <button className="primary-button" type="submit" disabled={loading}>
                  Enter workspace
                </button>
                <button className="ghost-button" type="button" onClick={() => {
                  setAuthMode("forgot");
                  setResetForm({ ...emptyReset, email: loginForm.email });
                }}>
                  Forgot password?
                </button>
              </form>
            ) : authMode === "forgot" ? (
              <>
                {resetStep === "request" ? (
                  <form className="auth-form" onSubmit={onForgotPasswordSubmit}>
                    <label>
                      <span>Email address</span>
                      <input
                        type="email"
                        value={resetForm.email}
                        onChange={(event) => setResetForm({ ...resetForm, email: event.target.value })}
                        required
                      />
                    </label>
                    <button className="primary-button" type="submit" disabled={loading}>
                      Send reset code
                    </button>
                  </form>
                ) : null}
                {resetStep === "verify" ? (
                  <form className="auth-form" onSubmit={onVerifyResetCodeSubmit}>
                    <label>
                      <span>Reset code</span>
                      <input
                        value={resetForm.code}
                        onChange={(event) => setResetForm({ ...resetForm, code: event.target.value })}
                        required
                      />
                    </label>
                    <button className="primary-button" type="submit" disabled={loading}>
                      Verify code
                    </button>
                  </form>
                ) : null}
                {resetStep === "reset" ? (
                  <form className="auth-form" onSubmit={onResetPasswordSubmit}>
                    <label>
                      <span>New password</span>
                      <div className="password-field">
                        <input
                          type={passwordVisibility.resetNew ? "text" : "password"}
                          value={resetForm.newPassword}
                          onChange={(event) => {
                            setError("");
                            setResetForm({ ...resetForm, newPassword: event.target.value });
                          }}
                          required
                        />
                        <button type="button" onClick={() => togglePasswordVisibility("resetNew")}>
                          {passwordVisibility.resetNew ? "Hide" : "Show"}
                        </button>
                      </div>
                    </label>
                    <label>
                      <span>Confirm password</span>
                      <div className="password-field">
                        <input
                          type={passwordVisibility.resetConfirm ? "text" : "password"}
                          value={resetForm.confirmPassword}
                          onChange={(event) => {
                            setError("");
                            setResetForm({ ...resetForm, confirmPassword: event.target.value });
                          }}
                          required
                        />
                        <button type="button" onClick={() => togglePasswordVisibility("resetConfirm")}>
                          {passwordVisibility.resetConfirm ? "Hide" : "Show"}
                        </button>
                      </div>
                    </label>
                    <button className="primary-button" type="submit" disabled={loading}>
                      Reset password
                    </button>
                  </form>
                ) : null}
              </>
            ) : (
              <form className="auth-form" onSubmit={onRegisterSubmit}>
                <label>
                  <span>Full name</span>
                  <input
                    value={registerForm.name}
                    onChange={(event) => {
                      setError("");
                      setRegisterForm({ ...registerForm, name: event.target.value });
                    }}
                    required
                  />
                </label>
                <label>
                  <span>Email address</span>
                  <input
                    type="email"
                    value={registerForm.email}
                    onChange={(event) => {
                      setError("");
                      setRegisterForm({ ...registerForm, email: event.target.value });
                    }}
                    required
                  />
                </label>
                <label>
                  <span>Password</span>
                  <div className="password-field">
                    <input
                      type={passwordVisibility.signup ? "text" : "password"}
                      value={registerForm.password}
                      onChange={(event) => {
                        setError("");
                        setRegisterForm({ ...registerForm, password: event.target.value });
                      }}
                      required
                    />
                    <button type="button" onClick={() => togglePasswordVisibility("signup")}>
                      {passwordVisibility.signup ? "Hide" : "Show"}
                    </button>
                  </div>
                </label>
                <div className="auth-divider" />
                <div className="auth-role-picker">
                  {roleOptions.map((item) => (
                    <button
                      key={item.value}
                      type="button"
                      className={`auth-role-button ${registerForm.role === item.value ? "is-active" : ""}`}
                      disabled={item.value === "ADMIN"}
                      onClick={() => {
                        if (item.value === "ADMIN") {
                          setError("You cannot create an admin account from signup. Please use tenant or owner.");
                          return;
                        }
                        setError("");
                        setRegisterForm({ ...registerForm, role: item.value });
                      }}
                    >
                      <strong>{item.title}</strong>
                      <span>{item.value === "ADMIN" ? "Admin access is created only by the platform." : item.summary}</span>
                    </button>
                  ))}
                </div>
                <button className="primary-button" type="submit" disabled={loading}>
                  Create account
                </button>
              </form>
            )}
          </div>
        </section>
      </div>
    );
  }

  return (
    <div className="app-shell">
      <div className="toast-stack">
        {toasts.map((toast) => (
          <div key={toast.id} className={`toast-card ${toast.tone}`}>
            <strong>{toast.tone === "error" ? "Attention" : toast.tone === "success" ? "Done" : "Update"}</strong>
            <p>{toast.text}</p>
          </div>
        ))}
      </div>

      <div className="dashboard-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <span className="brand-mark">RE</span>
          <div className="sidebar-brand-copy">
            <strong>Rent Ease</strong>
            <small>{role.toLowerCase()} workspace</small>
            <span className="sidebar-presence">Business-ready rental operations</span>
          </div>
        </div>

        <nav className="side-nav">
          {navItems.map((item) => (
            <button
              key={item.id}
              type="button"
              className={activeView === item.id ? "is-active" : ""}
              onClick={() => setActiveView(item.id)}
            >
              {item.label}
            </button>
          ))}
        </nav>

        <div className="sidebar-profile">
          <strong>{profile?.name ?? session.email}</strong>
          <span>{session.email}</span>
          <button className="ghost-button" type="button" onClick={onLogout}>
            Logout
          </button>
        </div>
      </aside>

      <main className="dashboard-main">
        <header className="dashboard-topbar">
          <div className="dashboard-topbar-copy">
            <p className="eyebrow">Responsive business application</p>
            <h1>{dashboardTitle(role, activeView)}</h1>
            <p className="lead-inline">{dashboardSubtitle(role, activeView)}</p>
          </div>
          <div className="dashboard-topbar-meta">
            <div className="status-chip">{role}</div>
            <p className="small-note">Connected to the Rent Ease service workspace</p>
          </div>
        </header>

        {message ? <p className="feedback success">{message}</p> : null}
        {error ? <p className="feedback error">{error}</p> : null}

        <section className="stat-grid">
          {statCards.map((item) => (
            <article key={item.label} className="stat-card">
              <strong>{item.value}</strong>
              <span>{item.label}</span>
            </article>
          ))}
        </section>

        {activeView === "overview" && (
          <section className="panel-grid">
            {(isTenant || isAdmin) && (
              <article className="panel wide-panel">
                <div className="panel-header">
                  <div>
                    <p className="eyebrow">Properties</p>
                    <h2>Find rentals and start a booking</h2>
                  </div>
                  <button className="ghost-button" type="button" onClick={() => void refreshPublicProperties(filters)}>
                    Refresh
                  </button>
                </div>

                <form className="search-grid" onSubmit={onSearchSubmit}>
                  <input
                    placeholder="Search by title or area"
                    value={filters.query}
                    onChange={(event) => setFilters({ ...filters, query: event.target.value })}
                  />
                  <input
                    placeholder="Location"
                    value={filters.location}
                    onChange={(event) => setFilters({ ...filters, location: event.target.value })}
                  />
                  <input
                    type="number"
                    min="0"
                    placeholder="Min price"
                    value={filters.minPrice}
                    onChange={(event) => setFilters({ ...filters, minPrice: event.target.value })}
                  />
                  <input
                    type="number"
                    min="0"
                    placeholder="Max price"
                    value={filters.maxPrice}
                    onChange={(event) => setFilters({ ...filters, maxPrice: event.target.value })}
                  />
                  <select
                    value={filters.booked}
                    onChange={(event) => setFilters({ ...filters, booked: event.target.value })}
                  >
                    <option value="all">All properties</option>
                    <option value="false">Available only</option>
                    <option value="true">Booked only</option>
                  </select>
                  <button className="primary-button" type="submit" disabled={loading}>
                    Search
                  </button>
                </form>
              </article>
            )}

            {(isOwner || isAdmin) && (
              <article className="panel">
                <div className="panel-header">
                  <div>
                    <p className="eyebrow">Operations</p>
                    <h2>Owner quick view</h2>
                  </div>
                </div>
                <ul className="plain-list">
                  <li>{myProperties.length} properties currently in your portfolio</li>
                  <li>{ownerBookings.length} booking requests tied to your listings</li>
                  <li>{ownerPayments.length} payment records connected to your properties</li>
                </ul>
              </article>
            )}

            {properties.filter((property) => !isTenant || !property.booked).map((property) => {
              const bookingDraft = bookingDrafts[property.id] ?? { startDate: "", durationMonths: 1 };
              const availability = availabilityMap[property.id];
              const durationMonths = Number(bookingDraft.durationMonths || 1);
              const calculatedCheckoutDate = checkoutDateForDuration(bookingDraft.startDate, durationMonths);
              const calculatedTotal = Number(property.price || 0) * durationMonths;

              return (
                <article className="panel property-card" key={property.id}>
                  <div className="property-media">
                    <img src={propertyImage(property)} alt={property.title} />
                    <span className={`status-badge ${property.booked ? "blocked" : "open"}`}>
                      {property.booked ? "Booked" : "Available"}
                    </span>
                  </div>
                  <div className="panel-header">
                    <div>
                      <h3>{property.title}</h3>
                      <p>{property.location}</p>
                    </div>
                    <strong>INR {property.price}</strong>
                  </div>

                  <div className="property-meta">
                    <span>Verified owner</span>
                    <span>Instant availability check</span>
                    <span>Secure payment flow</span>
                  </div>

                  <div className="detail-grid">
                    <div>
                      <span>Owner ID</span>
                      <strong>{property.ownerId}</strong>
                    </div>
                    <div>
                      <span>Booking ID</span>
                      <strong>{property.currentBookingId ?? "None"}</strong>
                    </div>
                  </div>

                  {isTenant ? (
                    <div className="action-stack">
                      <label>
                        <span>Start date</span>
                        <input
                          type="date"
                          min={minBookingDate}
                          value={bookingDraft.startDate}
                          onChange={(event) =>
                            updateBookingDraft(property.id, bookingDraft, { startDate: event.target.value })
                          }
                        />
                      </label>
                      <label>
                        <span>Duration</span>
                        <select
                          value={durationMonths}
                          onChange={(event) =>
                            updateBookingDraft(property.id, bookingDraft, { durationMonths: Number(event.target.value) })
                          }
                        >
                          {durationOptions.map((option) => (
                            <option key={option.months} value={option.months}>
                              {option.label}
                            </option>
                          ))}
                        </select>
                      </label>
                      <label>
                        <span>Custom months</span>
                        <input
                          type="number"
                          min="1"
                          max="60"
                          value={durationMonths}
                          onChange={(event) =>
                            updateBookingDraft(property.id, bookingDraft, {
                              durationMonths: Math.min(60, Math.max(1, Number(event.target.value || 1)))
                            })
                          }
                        />
                      </label>
                      <div className="detail-grid">
                        <div>
                          <span>Calculated checkout</span>
                          <strong>{calculatedCheckoutDate || "Choose start date"}</strong>
                        </div>
                        <div>
                          <span>Total rent</span>
                          <strong>{moneyLabel(calculatedTotal)}</strong>
                        </div>
                      </div>
                      <div className="row-actions">
                        <button className="ghost-button" type="button" onClick={() => void onCheckAvailability(property.id)}>
                          Check date
                        </button>
                        <button className="primary-button" type="button" onClick={() => void onCreateBooking(property)}>
                          Book property
                        </button>
                      </div>
                      {availability ? (
                        <p className={`availability-note ${availability.available ? "available" : "unavailable"}`}>
                          {availability.available ? "This duration is currently available." : "This property already has an accepted booking for those dates."}
                        </p>
                      ) : null}
                    </div>
                  ) : null}
                </article>
              );
            })}
          </section>
        )}

        {activeView === "bookings" && isTenant && (
          <section className="panel-grid">
            {myBookings.map((booking) => {
              const draft = paymentDraftFor(booking);
              const paymentState = paymentStateForBooking(booking);

              return (
                <article className="panel" key={booking.id}>
                  <span className={`status-badge inline ${booking.status.toLowerCase()}`}>{booking.status}</span>
                  <h3>{booking.propertyTitle}</h3>
                  <p>Booking #{booking.id}</p>
                  <div className="detail-grid">
                      <div>
                        <span>Check-in / checkout</span>
                        <strong>{bookingDateLabel(booking)}</strong>
                      </div>
                    <div>
                      <span>Total rent</span>
                      <strong>{moneyLabel(paymentAmountForBooking(booking, propertyPriceForBooking(booking)))}</strong>
                    </div>
                    <div>
                      <span>Property ID</span>
                      <strong>{booking.propertyId}</strong>
                    </div>
                  </div>

                  <div className="form-slab">
                    <p className="small-note">
                      <strong>{paymentState.title}</strong> {paymentState.note}
                    </p>
                    {paymentState.canPay ? (
                      <>
                        <label>
                          <span>Amount</span>
                          <input
                            type="number"
                            min="0"
                            value={draft.amount}
                            onChange={(event) => updatePaymentDraft(booking.id, { ...draft, amount: event.target.value })}
                          />
                        </label>
                        <label>
                          <span>Currency</span>
                          <input
                            value={draft.currency}
                            onChange={(event) => updatePaymentDraft(booking.id, { ...draft, currency: event.target.value.toUpperCase() })}
                          />
                        </label>
                        <label>
                          <span>Method</span>
                          <select
                            value={draft.paymentMethod}
                            onChange={(event) => updatePaymentDraft(booking.id, { ...draft, paymentMethod: event.target.value })}
                          >
                            <option value="UPI">UPI</option>
                            <option value="CARD">Card</option>
                            <option value="EMI">EMI</option>
                          </select>
                        </label>
                        <button className="primary-button" type="button" onClick={() => void onCreatePayment(booking)}>
                          Pay now
                        </button>
                      </>
                    ) : null}
                    <button className="ghost-button" type="button" onClick={() => void openBookingChat(booking.id)}>
                      Open chat
                    </button>
                  </div>
                </article>
              );
            })}
          </section>
        )}

        {activeView === "properties" && isOwner && (
          <section className="panel-grid">
            <article className="panel wide-panel">
              <div className="panel-header">
                <div>
                  <p className="eyebrow">Property management</p>
                  <h2>Add or update rental inventory</h2>
                  <p className="small-note">Add a property photo from your computer or paste a public image link. Use a clear area, city, or landmark for the location.</p>
                </div>
              </div>
              <form className="search-grid" onSubmit={onSaveProperty}>
                <input
                  placeholder="Property title"
                  value={propertyForm.title}
                  onChange={(event) => setPropertyForm({ ...propertyForm, title: event.target.value })}
                  required
                />
                <input
                  placeholder="Location"
                  value={propertyForm.location}
                  onChange={(event) => setPropertyForm({ ...propertyForm, location: event.target.value })}
                  required
                />
                <input
                  type="number"
                  min="0"
                  placeholder="Monthly price"
                  value={propertyForm.price}
                  onChange={(event) => setPropertyForm({ ...propertyForm, price: event.target.value })}
                  required
                />
                <input
                  placeholder="Photo URL"
                  value={propertyForm.imageUrl}
                  onChange={(event) => setPropertyForm({ ...propertyForm, imageUrl: event.target.value })}
                />
                <label className="file-picker">
                  <span>Upload photo from desktop</span>
                  <input type="file" accept="image/*" onChange={onPropertyImageFile} />
                </label>
                <div className="row-actions">
                  <button className="primary-button" type="submit">
                    {editingPropertyId ? "Update property" : "Add property"}
                  </button>
                  {editingPropertyId ? (
                    <button
                      className="ghost-button"
                      type="button"
                      onClick={() => {
                        setEditingPropertyId(null);
                        setPropertyForm(emptyProperty);
                      }}
                    >
                      Cancel
                    </button>
                  ) : null}
                </div>
              </form>
              <div className="owner-form-preview">
                <div className="owner-preview-media">
                  <img src={propertyImage({ ...propertyForm, id: editingPropertyId ?? "preview" })} alt="Property preview" />
                </div>
                <div className="owner-preview-copy">
                  <p className="eyebrow">Listing preview</p>
                  <h3>{propertyForm.title || "Your property title will appear here"}</h3>
                  <p>{propertyForm.location || "Add the full area, city, or landmark so tenants can find it easily."}</p>
                  <div className="property-meta">
                    <span>{propertyForm.price ? `INR ${propertyForm.price}` : "Monthly rent"}</span>
                    <span>{propertyForm.imageUrl ? "Custom photo added" : "Using fallback visual"}</span>
                  </div>
                  {propertyForm.location ? (
                    <a className="map-link" href={mapSearchUrl(propertyForm.location)} target="_blank" rel="noreferrer">
                      Check nearby area in maps
                    </a>
                  ) : null}
                </div>
              </div>
            </article>

            {myProperties.map((property) => (
              <article className="panel property-card" key={property.id}>
                <div className="property-media compact">
                  <img src={propertyImage(property)} alt={property.title} />
                  <span className={`status-badge ${property.booked ? "blocked" : "open"}`}>
                    {property.booked ? "Booked" : "Available"}
                  </span>
                </div>
                <div className="panel-header">
                  <div>
                    <h3>{property.title}</h3>
                    <p>{property.location}</p>
                  </div>
                  <strong>INR {property.price}</strong>
                </div>
                <div className="detail-grid">
                  <div>
                    <span>Property ID</span>
                    <strong>{property.id}</strong>
                  </div>
                  <div>
                    <span>Booking ID</span>
                    <strong>{property.currentBookingId ?? "None"}</strong>
                  </div>
                </div>
                <a className="map-link" href={mapSearchUrl(property.location)} target="_blank" rel="noreferrer">
                  View location
                </a>
                <div className="row-actions">
                  <button className="ghost-button" type="button" onClick={() => beginPropertyEdit(property)}>
                    Edit details
                  </button>
                </div>
              </article>
            ))}
          </section>
        )}

        {activeView === "requests" && (isOwner || isAdmin) && (
          <section className="panel-grid">
            {(isOwner ? ownerBookings : adminBookings).map((booking) => (
              <article className="panel" key={booking.id}>
                <span className={`status-badge inline ${booking.status.toLowerCase()}`}>{booking.status}</span>
                <h3>{booking.propertyTitle}</h3>
                <p>Booking #{booking.id}</p>
                <div className="detail-grid">
                  <div>
                    <span>User ID</span>
                    <strong>{booking.userId}</strong>
                  </div>
                  <div>
                    <span>Owner ID</span>
                    <strong>{booking.ownerId}</strong>
                  </div>
                    <div>
                      <span>Check-in / checkout</span>
                      <strong>{bookingDateLabel(booking)}</strong>
                    </div>
                  <div>
                    <span>Property ID</span>
                    <strong>{booking.propertyId}</strong>
                  </div>
                </div>

                {isOwner ? (
                  <div className="row-actions">
                    {["CONFIRMED", "COMPLETED", "CANCELLED"].map((status) => (
                      <button key={status} className="primary-button" type="button" onClick={() => void onOwnerBookingStatus(booking.id, status)}>
                        {status}
                      </button>
                    ))}
                    <button className="ghost-button" type="button" onClick={() => void openBookingChat(booking.id)}>
                      Open chat
                    </button>
                  </div>
                ) : null}
                {isAdmin ? (
                  <div className="row-actions">
                    <button className="ghost-button" type="button" onClick={() => void openBookingChat(booking.id)}>
                      Open chat
                    </button>
                  </div>
                ) : null}
              </article>
            ))}
          </section>
        )}

        {activeView === "chat" && (
          <section className="panel-grid">
            <article className="panel">
              <div className="panel-header">
                <div>
                  <p className="eyebrow">Conversations</p>
                  <h2>Tenant-owner booking chat</h2>
                </div>
              </div>
              <div className="chat-booking-list">
                {availableChatBookings().map((booking) => (
                  <button
                    key={booking.id}
                    type="button"
                    className={`chat-booking-item ${openChatBookingId === booking.id ? "is-active" : ""}`}
                    onClick={() => void openBookingChat(booking.id)}
                  >
                    <strong>{booking.propertyTitle}</strong>
                    <span>Booking #{booking.id}</span>
                    <small>{booking.status}</small>
                  </button>
                ))}
              </div>
            </article>

            <article className="panel">
              <div className="panel-header">
                <div>
                  <p className="eyebrow">Messages</p>
                  <h2>{openChatBookingId ? `Booking #${openChatBookingId}` : "Select a conversation"}</h2>
                </div>
              </div>

              {openChatBookingId ? (
                <>
                  <div className="chat-thread">
                    {(chatMessagesByBooking[openChatBookingId] ?? []).length === 0 ? (
                      <p className="small-note">No messages yet. Start the conversation.</p>
                    ) : null}
                    {(chatMessagesByBooking[openChatBookingId] ?? []).map((messageItem) => (
                      <div
                        key={messageItem.id}
                        className={`chat-bubble ${
                          String(messageItem.senderUserId) === String(session.userId) ? "mine" : "theirs"
                        }`}
                      >
                        <strong>{messageItem.senderRole}</strong>
                        <p>{messageItem.message}</p>
                        <span>{messageItem.senderEmail}</span>
                      </div>
                    ))}
                  </div>

                  <div className="chat-compose">
                    <textarea
                      rows="4"
                      placeholder="Ask about move-in, amenities, rent details, or anything related to this booking..."
                      value={chatDrafts[openChatBookingId] ?? ""}
                      onChange={(event) =>
                        setChatDrafts((current) => ({
                          ...current,
                          [openChatBookingId]: event.target.value
                        }))
                      }
                    />
                    <button className="primary-button" type="button" onClick={() => void onSendChatMessage(openChatBookingId)}>
                      Send message
                    </button>
                  </div>
                </>
              ) : (
                <p className="small-note">Choose a booking on the left to open the chat.</p>
              )}
            </article>
          </section>
        )}

        {activeView === "users" && isAdmin && (
          <section className="panel-grid">
            <article className="panel wide-panel">
              <div className="panel-header">
                <div>
                  <p className="eyebrow">Users</p>
                  <h2>All registered platform accounts</h2>
                </div>
              </div>
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Name</th>
                      <th>Email</th>
                      <th>Role</th>
                    </tr>
                  </thead>
                  <tbody>
                    {adminUsers.map((user) => (
                      <tr key={user.id}>
                        <td>{user.id}</td>
                        <td>{user.name}</td>
                        <td>{user.email}</td>
                        <td>{user.role}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </article>
          </section>
        )}

        {activeView === "payments" && (
          <section className="panel-grid">
            {(isTenant ? myPayments : isOwner ? ownerPayments : adminPayments).map((payment) => {
              const reviewDraft = paymentReviewDrafts[payment.id] ?? {
                status: "SUCCESS",
                providerReference: payment.providerReference ?? ""
              };

              return (
                <article className="panel" key={payment.id}>
                  <span className={`status-badge inline ${payment.status.toLowerCase()}`}>
                    {payment.status === "SUCCESS" ? "PAYMENT COMPLETED" : payment.status}
                  </span>
                  <h3>{payment.propertyTitle}</h3>
                  <p>{payment.transactionId}</p>
                  <div className="detail-grid">
                    <div>
                      <span>Amount</span>
                      <strong>
                        {payment.currency} {payment.amount}
                      </strong>
                    </div>
                    <div>
                      <span>Gateway</span>
                      <strong>{payment.gatewayProvider}</strong>
                    </div>
                    <div>
                      <span>Method</span>
                      <strong>{payment.paymentMethod}</strong>
                    </div>
                    <div>
                      <span>Booking ID</span>
                      <strong>{payment.bookingId}</strong>
                    </div>
                  </div>

                  <p className="small-note">Provider reference: {payment.providerReference || "Not available yet"}</p>
                  {payment.status === "SUCCESS" && payment.nextPaymentDueAt ? (
                    <p className="small-note">Next rent payment appears on {formatDateTime(payment.nextPaymentDueAt)}.</p>
                  ) : null}
                  {payment.checkoutUrl ? <p className="small-note break">Checkout URL: {payment.checkoutUrl}</p> : null}

                  {isAdmin ? (
                    <div className="form-slab">
                      <label>
                        <span>Status</span>
                        <select
                          value={reviewDraft.status}
                          onChange={(event) =>
                            setPaymentReviewDrafts((current) => ({
                              ...current,
                              [payment.id]: { ...reviewDraft, status: event.target.value }
                            }))
                          }
                        >
                          <option value="PROCESSING">PROCESSING</option>
                          <option value="SUCCESS">SUCCESS</option>
                          <option value="FAILED">FAILED</option>
                          <option value="REFUNDED">REFUNDED</option>
                        </select>
                      </label>
                      <label>
                        <span>Provider reference</span>
                        <input
                          value={reviewDraft.providerReference}
                          onChange={(event) =>
                            setPaymentReviewDrafts((current) => ({
                              ...current,
                              [payment.id]: { ...reviewDraft, providerReference: event.target.value }
                            }))
                          }
                        />
                      </label>
                      <button className="primary-button" type="button" onClick={() => void onAdminPaymentStatus(payment.id)}>
                        Update payment
                      </button>
                    </div>
                  ) : null}
                </article>
              );
            })}
          </section>
        )}

        {activeView === "profile" && (
          <section className="panel-grid">
            <article className="panel">
              <div className="panel-header">
                <div>
                  <p className="eyebrow">Profile</p>
                  <h2>{profile?.name}</h2>
                </div>
              </div>
              <p className="small-note">
                {profile?.email} | {profile?.role}
              </p>
              <form className="auth-form compact" onSubmit={onProfileSave}>
                <label>
                  <span>Display name</span>
                  <input
                    value={profileForm.name}
                    onChange={(event) => setProfileForm({ name: event.target.value })}
                    required
                  />
                </label>
                <button className="primary-button" type="submit">
                  Save profile
                </button>
              </form>
            </article>

            <article className="panel">
              <div className="panel-header">
                <div>
                  <p className="eyebrow">Notifications</p>
                  <h2>Recent alerts</h2>
                </div>
              </div>
              <div className="notification-list">
                {notifications.map((notification) => (
                  <div className="notification-card" key={notification.id}>
                    <strong>{notification.type}</strong>
                    <p>{notification.message}</p>
                    <span>{notification.createdAt}</span>
                  </div>
                ))}
              </div>
            </article>
          </section>
        )}
      </main>
      </div>

      <div className={`assistant-widget ${assistantOpen ? "is-open" : ""}`}>
        {assistantOpen ? (
          <section className="assistant-panel">
            <div className="assistant-header">
              <div>
                <strong>RentEase Assistant</strong>
                <span>Navigation and workflow help</span>
              </div>
              <button className="ghost-button" type="button" onClick={() => setAssistantOpen(false)}>
                Close
              </button>
            </div>
            <div className="assistant-thread">
              {assistantMessages.map((item, index) => (
                <p key={`${item.sender}-${index}`} className={`assistant-bubble ${item.sender}`}>
                  {item.text}
                </p>
              ))}
            </div>
            <form className="assistant-compose" onSubmit={onAskAssistant}>
              <input
                value={assistantDraft}
                onChange={(event) => setAssistantDraft(event.target.value)}
                placeholder="Ask about booking, payment, login..."
              />
              <button className="primary-button" type="submit" disabled={loading}>
                Ask
              </button>
            </form>
          </section>
        ) : (
          <button className="assistant-fab" type="button" onClick={() => setAssistantOpen(true)}>
            AI Help
          </button>
        )}
      </div>

      {paymentCheckout ? (
        <div className="payment-overlay" role="dialog" aria-modal="true" aria-label="Payment checkout">
          <section className="payment-modal">
            <div className="panel-header">
              <div>
                <p className="eyebrow">Secure payment</p>
                <h2>{paymentCheckout.booking?.propertyTitle || paymentCheckout.payment.propertyTitle}</h2>
              </div>
              <button className="ghost-button" type="button" onClick={() => setPaymentCheckout(null)}>
                Close
              </button>
            </div>

            <div className="payment-method-banner">
              <div>
                <strong>
                  {paymentCheckout.currency} {Number(paymentCheckout.amount).toLocaleString("en-IN")}
                </strong>
                <span>Booking #{paymentCheckout.payment.bookingId}</span>
              </div>
              <strong>Razorpay {paymentCheckout.method}</strong>
            </div>
            {error ? <p className="feedback error">{error}</p> : null}

            <div className="payment-sheet-grid">
              {String(paymentCheckout.method).toUpperCase() === "UPI" ? (
                <>
                  <div className="upi-scanner">
                    <div className="upi-qr" aria-hidden="true">
                      {Array.from({ length: 9 }).map((_, index) => (
                        <span key={index} />
                      ))}
                    </div>
                    <p>Scan with any UPI app or choose an app and enter your UPI ID.</p>
                  </div>
                  <div className="wallet-stack">
                    <div className="upi-app-grid">
                      {["Google Pay", "PhonePe", "BHIM", "Paytm"].map((appName) => (
                        <button
                          key={appName}
                          type="button"
                          className={`upi-app ${paymentEntry.upiApp === appName ? "active" : ""}`}
                          onClick={() => setPaymentEntry((current) => ({ ...current, upiApp: appName }))}
                        >
                          {appName}
                        </button>
                      ))}
                    </div>
                    <label>
                      <span>UPI ID</span>
                      <input
                        placeholder="name@bank"
                        value={paymentEntry.upiId}
                        onChange={(event) => setPaymentEntry((current) => ({ ...current, upiId: event.target.value }))}
                      />
                    </label>
                  </div>
                </>
              ) : (
                <>
                  <div className="card-preview">
                    <span>Razorpay secured card</span>
                    <strong>{paymentEntry.cardNumber || "0000 0000 0000 0000"}</strong>
                    <div>
                      <span>{paymentEntry.cardName || "CARD HOLDER"}</span>
                      <span>{paymentEntry.cardExpiry || "MM/YY"}</span>
                    </div>
                  </div>
                  <div className="wallet-stack">
                    <div className="payment-inline-fields">
                      <label>
                        <span>Card number</span>
                        <input
                          inputMode="numeric"
                          placeholder="1234 5678 9012 3456"
                          value={paymentEntry.cardNumber}
                          onChange={(event) =>
                            setPaymentEntry((current) => ({ ...current, cardNumber: formatCardNumber(event.target.value) }))
                          }
                        />
                      </label>
                      <label>
                        <span>Card holder</span>
                        <input
                          placeholder="Name on card"
                          value={paymentEntry.cardName}
                          onChange={(event) =>
                            setPaymentEntry((current) => ({ ...current, cardName: event.target.value.toUpperCase() }))
                          }
                        />
                      </label>
                      <label>
                        <span>Expiry</span>
                        <input
                          inputMode="numeric"
                          placeholder="MM/YY"
                          value={paymentEntry.cardExpiry}
                          onChange={(event) =>
                            setPaymentEntry((current) => ({ ...current, cardExpiry: formatCardExpiry(event.target.value) }))
                          }
                        />
                      </label>
                      <label>
                        <span>CVV</span>
                        <input
                          type="password"
                          inputMode="numeric"
                          placeholder="123"
                          value={paymentEntry.cardCvv}
                          onChange={(event) =>
                            setPaymentEntry((current) => ({
                              ...current,
                              cardCvv: event.target.value.replace(/\D/g, "").slice(0, 3)
                            }))
                          }
                        />
                      </label>
                    </div>
                    {String(paymentCheckout.method).toUpperCase() === "EMI" ? (
                      <div className="payment-inline-fields compact-grid">
                        <label>
                          <span>EMI tenure</span>
                          <select
                            value={paymentEntry.emiMonths}
                            onChange={(event) => setPaymentEntry((current) => ({ ...current, emiMonths: event.target.value }))}
                          >
                            <option value="3">3 months</option>
                            <option value="6">6 months</option>
                            <option value="9">9 months</option>
                            <option value="12">12 months</option>
                          </select>
                        </label>
                        <label>
                          <span>Interest rate</span>
                          <select
                            value={paymentEntry.interestRate}
                            onChange={(event) => setPaymentEntry((current) => ({ ...current, interestRate: event.target.value }))}
                          >
                            <option value="12">12% per year</option>
                            <option value="14">14% per year</option>
                            <option value="16">16% per year</option>
                          </select>
                        </label>
                      </div>
                    ) : null}
                  </div>
                </>
              )}
              <div className="bank-note">
                <p className="small-note">Provider reference: {paymentCheckout.payment.providerReference}</p>
                <p className="small-note">Transaction ID: {paymentCheckout.payment.transactionId}</p>
                <button className="primary-button" type="button" onClick={() => void completePaymentCheckout()}>
                  Confirm payment
                </button>
              </div>
            </div>
          </section>
        </div>
      ) : null}
    </div>
  );
}

function dashboardTitle(role, activeView) {
  if (role === "TENANT") {
    return {
      overview: "Browse and book properties",
      bookings: "Track your bookings",
      payments: "Manage your payments",
      chat: "Chat with property owners",
      profile: "Profile and notifications"
    }[activeView];
  }

  if (role === "OWNER") {
    return {
      overview: "Owner dashboard",
      properties: "Property management",
      requests: "Booking requests",
      payments: "Property payment tracking",
      chat: "Chat with tenants",
      profile: "Profile and notifications"
    }[activeView];
  }

  return {
    overview: "Admin dashboard",
    users: "User administration",
    requests: "Booking administration",
    payments: "Payment administration",
    chat: "Booking conversations",
    profile: "Profile and notifications"
  }[activeView];
}

export default App;
