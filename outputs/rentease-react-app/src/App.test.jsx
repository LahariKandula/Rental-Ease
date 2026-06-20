import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import App from "./App.jsx";

beforeEach(() => {
  localStorage.clear();
  global.fetch = jest.fn();
});

it("renders the public authentication experience when no session is saved", () => {
  render(<App />);

  expect(screen.getByRole("heading", { name: /login/i })).toBeInTheDocument();
  expect(screen.getByRole("button", { name: /login/i })).toBeInTheDocument();
  expect(screen.getByRole("button", { name: /sign up/i })).toBeInTheDocument();
  expect(screen.getByRole("button", { name: /enter workspace/i })).toBeInTheDocument();
});

it("shows login password and validates matching reset passwords", async () => {
  render(<App />);

  const passwordInput = screen.getByLabelText("Password");
  expect(passwordInput).toHaveAttribute("type", "password");
  fireEvent.click(screen.getByRole("button", { name: "Show" }));
  expect(passwordInput).toHaveAttribute("type", "text");

  fireEvent.click(screen.getByRole("button", { name: "Forgot password?" }));
  global.fetch = jest.fn().mockResolvedValue({
    ok: true,
    status: 200,
    text: jest.fn().mockResolvedValue(JSON.stringify({ message: "ok" }))
  });
  fireEvent.change(screen.getByLabelText("Email address"), { target: { value: "tenant@test.com" } });
  fireEvent.click(screen.getByRole("button", { name: "Send reset code" }));
  fireEvent.change(await screen.findByLabelText("Reset code"), { target: { value: "123456" } });
  fireEvent.click(screen.getByRole("button", { name: "Verify code" }));

  fireEvent.change(await screen.findByLabelText("New password"), { target: { value: "new-password" } });
  fireEvent.change(screen.getByLabelText("Confirm password"), { target: { value: "different-password" } });
  fireEvent.click(screen.getByRole("button", { name: "Reset password" }));

  expect(await screen.findByText("New password and confirm password must match.")).toBeInTheDocument();
});

it("opens a local checkout before completing a simulated tenant payment", async () => {
  localStorage.setItem(
    "rentease-session",
    JSON.stringify({ token: "token", userId: 29, email: "tenant@test.com", role: "TENANT" })
  );
  window.open = jest.fn();
  let paymentCreated = false;
  global.fetch = jest.fn(async (path, init = {}) => {
    if (path === "/payments" && init.method === "POST") {
      paymentCreated = true;
      return {
        ok: true,
        status: 201,
        text: async () =>
          JSON.stringify({
            id: 24,
            bookingId: 45,
            propertyId: 198,
            propertyTitle: "Flow Test Home",
            amount: 12500,
            currency: "INR",
            gatewayProvider: "SIMULATION",
            paymentMethod: "UPI",
            status: "SUCCESS",
            transactionId: "REN-LOCAL",
            providerReference: "SIM-REN-LOCAL",
            checkoutUrl: "http://localhost:8085/payments/transaction/REN-LOCAL",
            nextPaymentDueAt: "2026-06-10T12:00:00"
          })
      };
    }

    const payload = path.startsWith("/bookings/my")
      ? [
          {
            id: 45,
            userId: 29,
            ownerId: 28,
            propertyId: 198,
            propertyTitle: "Flow Test Home",
            startDate: "2026-05-13",
            endDate: "2026-06-12",
            durationMonths: 1,
            monthlyRent: 12500,
            totalAmount: 12500,
            status: "CONFIRMED"
          }
        ]
      : path.startsWith("/payments/my") && paymentCreated
        ? [
            {
              id: 24,
              bookingId: 45,
              propertyId: 198,
              propertyTitle: "Flow Test Home",
              amount: 12500,
              currency: "INR",
              gatewayProvider: "SIMULATION",
              paymentMethod: "UPI",
              status: "SUCCESS",
              transactionId: "REN-LOCAL",
              providerReference: "SIM-REN-LOCAL",
              nextPaymentDueAt: "2026-06-10T12:00:00"
            }
          ]
      : path.startsWith("/properties")
        ? []
        : path.startsWith("/users/me")
          ? { id: 29, name: "Flow Tenant", email: "tenant@test.com", role: "TENANT" }
          : [];

    return { ok: true, status: 200, text: async () => JSON.stringify(payload) };
  });

  render(<App />);

  fireEvent.click(await screen.findByRole("button", { name: "My Bookings" }));
  fireEvent.click(await screen.findByRole("button", { name: "Pay now" }));

  expect(await screen.findByRole("dialog", { name: "Payment checkout" })).toBeInTheDocument();
  fireEvent.click(screen.getByRole("button", { name: "PhonePe" }));
  fireEvent.change(screen.getByLabelText("UPI ID"), { target: { value: "tenant@upi" } });
  expect(screen.getByText("Provider reference: SIM-REN-LOCAL")).toBeInTheDocument();
  fireEvent.click(screen.getByRole("button", { name: "Confirm payment" }));

  await waitFor(() => {
    expect(screen.getAllByText(/Payment completed\. Your next rent payment will appear when it is due\./i).length).toBeGreaterThan(0);
  });
  expect(screen.queryByRole("dialog", { name: "Payment checkout" })).not.toBeInTheDocument();
  await waitFor(() => expect(screen.queryByRole("button", { name: "Pay now" })).not.toBeInTheDocument());
  expect(window.open).not.toHaveBeenCalled();
});

it("does not complete payment until selected payment fields are filled", async () => {
  localStorage.setItem(
    "rentease-session",
    JSON.stringify({ token: "token", userId: 29, email: "tenant@test.com", role: "TENANT" })
  );
  let paymentCreated = false;
  global.fetch = jest.fn(async (path, init = {}) => {
    if (path === "/payments" && init.method === "POST") {
      paymentCreated = true;
      return {
        ok: true,
        status: 201,
        text: async () =>
          JSON.stringify({
            id: 24,
            bookingId: 45,
            propertyTitle: "Flow Test Home",
            amount: 12500,
            currency: "INR",
            gatewayProvider: "SIMULATION",
            paymentMethod: "UPI",
            status: "SUCCESS",
            transactionId: "REN-LOCAL",
            providerReference: "SIM-REN-LOCAL"
          })
      };
    }
    const payload = path.startsWith("/bookings/my")
      ? [
          {
            id: 45,
            userId: 29,
            ownerId: 28,
            propertyId: 198,
            propertyTitle: "Flow Test Home",
            startDate: "2026-05-13",
            endDate: "2026-06-12",
            durationMonths: 1,
            totalAmount: 12500,
            status: "CONFIRMED"
          }
        ]
      : path.startsWith("/payments/my") && paymentCreated
        ? []
        : path.startsWith("/properties")
          ? []
          : path.startsWith("/users/me")
            ? { id: 29, name: "Flow Tenant", email: "tenant@test.com", role: "TENANT" }
            : [];

    return { ok: true, status: 200, text: async () => JSON.stringify(payload) };
  });

  render(<App />);

  fireEvent.click(await screen.findByRole("button", { name: "My Bookings" }));
  fireEvent.click(await screen.findByRole("button", { name: "Pay now" }));
  fireEvent.change(await screen.findByLabelText("UPI ID"), { target: { value: "" } });
  fireEvent.click(screen.getByRole("button", { name: "Confirm payment" }));

  await waitFor(() => {
    expect(screen.getAllByText("Enter a valid UPI ID like name@bank.").length).toBeGreaterThan(0);
  });
  expect(screen.getByRole("dialog", { name: "Payment checkout" })).toBeInTheDocument();
});
