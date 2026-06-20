import fs from "node:fs";
import path from "node:path";

const OUT_DIR = "C:/Users/HP/eclipse-workspace/RentEase1/outputs";
const PPTX_PATH = `${OUT_DIR}/RentEase_Project_Presentation.pptx`;
const PREVIEW_DIR = `${OUT_DIR}/rentease-project-previews`;

const W = 1920;
const H = 1080;

const C = {
  ink: "#132033",
  muted: "#5D6A7A",
  paper: "#F7F3EA",
  white: "#FFFFFF",
  navy: "#172A44",
  teal: "#159A9C",
  tealDark: "#0D6E72",
  coral: "#E76F51",
  gold: "#F2B84B",
  green: "#2A9D62",
  blue: "#4777D9",
  line: "#D7D0C2",
  softTeal: "#DDF2EF",
  softGold: "#FFF0C9",
  softCoral: "#FBE1D8",
  softBlue: "#E4ECFF",
};

const roleColors = {
  Tenant: C.teal,
  Owner: C.coral,
  Admin: C.gold,
};

function short(text, max = 78) {
  return text.length > max ? `${text.slice(0, max - 1)}.` : text;
}

export default async function build(mod, jsx, Canvas) {
  const {
    Presentation,
    PresentationFile,
    row,
    column,
    grid,
    layers,
    panel,
    text,
    shape,
    rule,
    fill,
    hug,
    fixed,
    wrap,
    grow,
    fr,
    auto,
    drawSlideToCtx,
  } = mod;

  fs.mkdirSync(PREVIEW_DIR, { recursive: true });

  const deck = Presentation.create({
    slideSize: { width: W, height: H },
  });

  const titleStyle = { fontSize: 50, bold: true, color: C.ink, fontFace: "Aptos Display" };
  const subtitleStyle = { fontSize: 25, color: C.muted, fontFace: "Aptos" };
  const labelStyle = { fontSize: 17, bold: true, color: C.tealDark, fontFace: "Aptos" };
  const bodyStyle = { fontSize: 24, color: C.ink, fontFace: "Aptos" };
  const smallStyle = { fontSize: 17, color: C.muted, fontFace: "Aptos" };

  function nodeBox(label, sub, color = C.teal, opts = {}) {
    return panel(
      {
        name: `box-${label.replace(/[^a-z0-9]+/gi, "-").toLowerCase()}`,
        fill: opts.fill ?? C.white,
        line: { color: opts.line ?? color, width: opts.lineWidth ?? 2 },
        borderRadius: 14,
        padding: { x: opts.px ?? 22, y: opts.py ?? 17 },
        width: opts.width ?? fill,
        height: opts.height ?? hug,
      },
      column({ width: fill, height: hug, gap: 7 }, [
        text(label, {
          width: fill,
          height: hug,
          style: { fontSize: opts.titleSize ?? 24, bold: true, color: opts.titleColor ?? C.ink, fontFace: "Aptos" },
        }),
        sub
          ? text(sub, {
              width: fill,
              height: hug,
              style: { fontSize: opts.subSize ?? 16, color: opts.subColor ?? C.muted, fontFace: "Aptos" },
            })
          : shape({ width: fixed(1), height: fixed(1), fill: "transparent", line: { color: "transparent" } }),
      ]),
    );
  }

  function pill(label, color = C.teal) {
    return panel(
      {
        fill: `${color}22`,
        line: { color, width: 1.5 },
        borderRadius: 22,
        padding: { x: 17, y: 8 },
        width: fixed(154),
        height: hug,
      },
      text(label, { width: fill, height: hug, style: { fontSize: 15, bold: true, color, fontFace: "Aptos", align: "center" } }),
    );
  }

  function slideBase(title, subtitle, accent = C.teal, children = [], opts = {}) {
    const slide = deck.slides.add();
    slide.compose(
      layers({ name: "slide-layers", width: fill, height: fill }, [
        shape({ name: "background", width: fill, height: fill, fill: opts.bg ?? C.paper, line: { color: opts.bg ?? C.paper } }),
        shape({ name: "accent-strip", width: fixed(18), height: fill, fill: accent, line: { color: accent } }),
        column({ name: "root", width: fill, height: fill, padding: { x: 86, y: 62 }, gap: 34 }, [
          column({ name: "title-stack", width: fill, height: hug, gap: 12 }, [
            row({ width: fill, height: hug, align: "center", justify: "between" }, [
              text(title, { name: "slide-title", width: fixed(1440), height: hug, style: titleStyle }),
              pill(opts.section ?? "RentEase", accent),
            ]),
            subtitle
              ? text(subtitle, { name: "slide-subtitle", width: wrap(1320), height: hug, style: subtitleStyle })
              : shape({ width: fixed(1), height: fixed(1), fill: "transparent", line: { color: "transparent" } }),
          ]),
          ...children,
          row({ width: fill, height: hug, justify: "between", align: "center" }, [
            text("RentEase property rental platform", { width: hug, height: hug, style: { ...smallStyle, fontSize: 13 } }),
            text(String(deck.slides.items.length), { width: hug, height: hug, style: { ...smallStyle, fontSize: 13, bold: true } }),
          ]),
        ]),
      ]),
      { frame: { left: 0, top: 0, width: W, height: H }, baseUnit: 8 },
    );
    return slide;
  }

  function bulletList(items, color = C.teal) {
    return column(
      { width: fill, height: hug, gap: 18 },
      items.map((item) =>
        row({ width: fill, height: hug, gap: 16, align: "start" }, [
          shape({ width: fixed(10), height: fixed(10), fill: color, line: { color }, borderRadius: 5 }),
          text(item, { width: fill, height: hug, style: bodyStyle }),
        ]),
      ),
    );
  }

  // 1. Cover
  {
    const slide = deck.slides.add();
    slide.compose(
      layers({ width: fill, height: fill }, [
        shape({ width: fill, height: fill, fill: C.navy, line: { color: C.navy } }),
        shape({ width: fixed(620), height: fixed(1080), fill: C.teal, line: { color: C.teal } }),
        shape({ width: fixed(520), height: fixed(1080), fill: C.coral, line: { color: C.coral } }),
        grid({ width: fill, height: fill, columns: [fr(1.02), fr(0.98)], padding: { x: 94, y: 76 }, columnGap: 62 }, [
          column({ width: fill, height: fill, justify: "between" }, [
            text("RENT EASE", {
              width: hug,
              height: hug,
              style: { fontSize: 23, bold: true, color: C.paper, fontFace: "Aptos", charSpacing: 3 },
            }),
            column({ width: fill, height: hug, gap: 20 }, [
              text("RentEase", {
                width: fill,
                height: hug,
                style: { fontSize: 116, bold: true, color: C.white, fontFace: "Aptos Display" },
              }),
              text("Property Rental Management Platform", {
                width: wrap(760),
                height: hug,
                style: { fontSize: 36, bold: true, color: C.softGold, fontFace: "Aptos Display" },
              }),
              text("A microservices-based full-stack system for tenants, owners, admins, bookings, payments, notifications, and chat.", {
                width: wrap(780),
                height: hug,
                style: { fontSize: 26, color: "#D7E8EA", fontFace: "Aptos" },
              }),
            ]),
            text("Project presentation | React + Spring Boot Microservices", {
              width: wrap(650),
              height: hug,
              style: { fontSize: 18, color: "#B9CBD5", fontFace: "Aptos" },
            }),
          ]),
          column({ width: fill, height: fill, justify: "center", gap: 22 }, [
            nodeBox("Tenant", "Search, book, pay, chat", C.teal, { fill: "#F7F3EA", titleSize: 34, subSize: 22, px: 30, py: 24 }),
            nodeBox("Owner", "List properties, approve requests, track payments", C.coral, { fill: "#F7F3EA", titleSize: 34, subSize: 22, px: 30, py: 24 }),
            nodeBox("Admin", "Monitor users, bookings, payments, and platform activity", C.gold, { fill: "#F7F3EA", titleSize: 34, subSize: 22, px: 30, py: 24 }),
          ]),
        ]),
      ]),
      { frame: { left: 0, top: 0, width: W, height: H }, baseUnit: 8 },
    );
  }

  // 2. Project objective
  slideBase(
    "What RentEase Solves",
    "RentEase brings the rental lifecycle into one role-based platform instead of spreading it across calls, spreadsheets, and disconnected payment records.",
    C.teal,
    [
      grid({ width: fill, height: grow(1), columns: [fr(1.05), fr(0.95)], columnGap: 54 }, [
        column({ width: fill, height: fill, justify: "center", gap: 26 }, [
          text("One platform for the full rental journey", {
            width: wrap(720),
            height: hug,
            style: { fontSize: 56, bold: true, color: C.ink, fontFace: "Aptos Display" },
          }),
          bulletList([
            "Tenants discover homes, request bookings, pay rent, and chat with owners.",
            "Owners publish listings, approve requests, and track property-level payments.",
            "Admins monitor operational activity across users, bookings, and payments.",
          ]),
        ]),
        grid({ width: fill, height: fill, columns: [fr(1), fr(1)], rows: [fr(1), fr(1)], columnGap: 20, rowGap: 20 }, [
          nodeBox("Search", "Find rentals with filters", C.teal, { fill: C.softTeal }),
          nodeBox("Book", "Create and manage rental requests", C.coral, { fill: C.softCoral }),
          nodeBox("Pay", "Track payment lifecycle", C.gold, { fill: C.softGold }),
          nodeBox("Notify", "Email and in-app alerts", C.blue, { fill: C.softBlue }),
        ]),
      ]),
    ],
    { section: "Objective" },
  );

  // 3. Roles
  slideBase(
    "Role-Based Experience",
    "Each user sees only the workflows that match their role, while the backend enforces the same boundaries at service level.",
    C.coral,
    [
      grid({ width: fill, height: grow(1), columns: [fr(1), fr(1), fr(1)], columnGap: 28 }, [
        roleColumn("Tenant", ["Browse properties", "Check availability", "Create booking", "Make payment", "Chat with owner", "View alerts"], C.teal),
        roleColumn("Owner", ["Add property", "Manage listings", "Approve bookings", "View tenant payments", "Chat with tenants", "Receive booking alerts"], C.coral),
        roleColumn("Admin", ["View all users", "Monitor bookings", "Manage payments", "Inspect notifications", "Review conversations", "Oversee platform health"], C.gold),
      ]),
    ],
    { section: "Users" },
  );

  function roleColumn(title, items, color) {
    return panel(
      { fill: C.white, line: { color, width: 2 }, borderRadius: 18, padding: { x: 30, y: 28 }, width: fill, height: fill },
      column({ width: fill, height: fill, gap: 18 }, [
        text(title, { width: fill, height: hug, style: { fontSize: 36, bold: true, color, fontFace: "Aptos Display" } }),
        rule({ width: fixed(90), stroke: color, weight: 4 }),
        column(
          { width: fill, height: hug, gap: 14 },
          items.map((item) =>
            text(item, { width: fill, height: hug, style: { fontSize: 23, color: C.ink, fontFace: "Aptos" } }),
          ),
        ),
      ]),
    );
  }

  // 4. Architecture
  slideBase(
    "System Architecture",
    "The React frontend talks to the API Gateway. The gateway routes requests to independent Spring Boot microservices registered through Eureka.",
    C.teal,
    [
      column({ width: fill, height: grow(1), justify: "center", gap: 28 }, [
        row({ width: fill, height: hug, align: "center", gap: 26 }, [
          nodeBox("React Frontend", "Vite app, role dashboards", C.teal, { width: fixed(360), fill: C.softTeal }),
          text("→", { width: hug, height: hug, style: { fontSize: 44, bold: true, color: C.muted } }),
          nodeBox("API Gateway", "Single entry point + JWT filter", C.navy, { width: fixed(360), fill: C.white }),
          text("→", { width: hug, height: hug, style: { fontSize: 44, bold: true, color: C.muted } }),
          nodeBox("Microservices", "Auth, User, Property, Booking, Payment, Notification", C.coral, { width: fixed(530), fill: C.softCoral }),
        ]),
        row({ width: fill, height: hug, align: "center", justify: "center", gap: 24 }, [
          nodeBox("Service Registry", "Eureka discovery", C.gold, { width: fixed(380), fill: C.softGold }),
          nodeBox("MySQL Databases", "Service data persistence", C.blue, { width: fixed(410), fill: C.softBlue }),
        ]),
        grid({ width: fill, height: hug, columns: [fr(1), fr(1), fr(1), fr(1), fr(1), fr(1)], columnGap: 12 }, [
          miniService("Auth", C.teal),
          miniService("User", C.coral),
          miniService("Property", C.gold),
          miniService("Booking", C.blue),
          miniService("Payment", C.green),
          miniService("Notification", C.navy),
        ]),
      ]),
    ],
    { section: "Architecture" },
  );

  function miniService(label, color) {
    return panel(
      { fill: C.white, line: { color, width: 1.5 }, borderRadius: 12, padding: { x: 12, y: 14 }, width: fill, height: hug },
      text(label, { width: fill, height: hug, style: { fontSize: 20, bold: true, color, fontFace: "Aptos" } }),
    );
  }

  // 5. Services responsibility map
  slideBase(
    "Microservice Responsibility Map",
    "Each backend service has one focused business area, which keeps development, testing, and future scaling cleaner.",
    C.blue,
    [
      grid({ width: fill, height: grow(1), columns: [fr(1), fr(1), fr(1)], rows: [fr(1), fr(1)], columnGap: 22, rowGap: 22 }, [
        nodeBox("Auth Service", "Register, login, JWT, password reset", C.teal, { fill: C.white, titleSize: 28, subSize: 20 }),
        nodeBox("User Service", "Profiles, internal lookup, admin user actions", C.coral, { fill: C.white, titleSize: 28, subSize: 20 }),
        nodeBox("Property Service", "Listings, search, availability, owner inventory", C.gold, { fill: C.white, titleSize: 28, subSize: 20 }),
        nodeBox("Booking Service", "Requests, approval status, calendar, booking chat", C.blue, { fill: C.white, titleSize: 28, subSize: 20 }),
        nodeBox("Payment Service", "Rent payment records, status updates, reminders", C.green, { fill: C.white, titleSize: 28, subSize: 20 }),
        nodeBox("Notification Service", "In-app alerts, email simulation, streams", C.navy, { fill: C.white, titleSize: 28, subSize: 20 }),
      ]),
    ],
    { section: "Services" },
  );

  // 6. Use case view
  slideBase(
    "Use Case View",
    "The system is centered on three actors and a common rental lifecycle: authenticate, manage properties, book, pay, communicate, and monitor.",
    C.gold,
    [
      grid({ width: fill, height: grow(1), columns: [fr(0.72), fr(1.28)], columnGap: 36 }, [
        column({ width: fill, height: fill, justify: "center", gap: 20 }, [
          nodeBox("Tenant", "Search → Book → Pay", C.teal, { fill: C.softTeal, titleSize: 32, subSize: 20 }),
          nodeBox("Owner", "List → Approve → Track", C.coral, { fill: C.softCoral, titleSize: 32, subSize: 20 }),
          nodeBox("Admin", "Monitor → Manage → Control", C.gold, { fill: C.softGold, titleSize: 32, subSize: 20 }),
        ]),
        grid({ width: fill, height: fill, columns: [fr(1), fr(1), fr(1)], rows: [fr(1), fr(1)], columnGap: 18, rowGap: 18 }, [
          nodeBox("Authentication", "Login, register, reset password", C.teal),
          nodeBox("Property Search", "Filter by title, location, price, status", C.blue),
          nodeBox("Booking", "Create request and update status", C.coral),
          nodeBox("Payment", "Create and track rent payment", C.green),
          nodeBox("Chat", "Booking-based tenant-owner messages", C.gold),
          nodeBox("Admin Control", "Users, bookings, payments", C.navy),
        ]),
      ]),
    ],
    { section: "Use cases" },
  );

  // 7. Tenant flow
  slideBase(
    "Tenant System Flow",
    "This is the core customer journey: the tenant moves from authentication to property discovery, booking, payment, and notifications.",
    C.teal,
    [
      flowRow([
        ["Login", "JWT session", C.teal],
        ["Search", "Filter rentals", C.blue],
        ["Availability", "Check date", C.gold],
        ["Booking", "Request sent", C.coral],
        ["Payment", "Rent record", C.green],
        ["Chat + Alerts", "Stay updated", C.navy],
      ]),
      panel(
        { fill: C.white, line: { color: C.line, width: 1.5 }, borderRadius: 14, padding: { x: 30, y: 24 }, width: fill, height: hug },
        text("Important point for presentation: every frontend action maps to a backend API, and every sensitive action carries role/session details through the gateway.", {
          width: fill,
          height: hug,
          style: { fontSize: 27, bold: true, color: C.ink, fontFace: "Aptos" },
        }),
      ),
    ],
    { section: "Flow" },
  );

  function flowRow(steps) {
    const children = [];
    steps.forEach(([title, sub, color], index) => {
      children.push(nodeBox(title, sub, color, { width: fixed(240), fill: C.white, titleSize: 25, subSize: 17, px: 18, py: 18 }));
      if (index < steps.length - 1) {
        children.push(text("→", { width: hug, height: hug, style: { fontSize: 34, bold: true, color: C.muted } }));
      }
    });
    return row({ width: fill, height: grow(1), align: "center", justify: "center", gap: 12 }, children);
  }

  // 8. Owner/admin flow
  slideBase(
    "Owner and Admin Operating Flow",
    "Owners run property operations while admins supervise the platform across all users and records.",
    C.coral,
    [
      grid({ width: fill, height: grow(1), columns: [fr(1), fr(1)], columnGap: 34 }, [
        panel({ fill: C.white, line: { color: C.coral, width: 2 }, borderRadius: 18, padding: { x: 32, y: 30 }, width: fill, height: fill },
          column({ width: fill, height: fill, gap: 22 }, [
            text("Owner flow", { width: fill, height: hug, style: { fontSize: 38, bold: true, color: C.coral, fontFace: "Aptos Display" } }),
            bulletList(["Login as owner", "Create and update property listings", "Receive booking requests", "Confirm or cancel requests", "Track payments and chat with tenants"], C.coral),
          ])),
        panel({ fill: C.white, line: { color: C.gold, width: 2 }, borderRadius: 18, padding: { x: 32, y: 30 }, width: fill, height: fill },
          column({ width: fill, height: fill, gap: 22 }, [
            text("Admin flow", { width: fill, height: hug, style: { fontSize: 38, bold: true, color: C.gold, fontFace: "Aptos Display" } }),
            bulletList(["Login as admin", "View all users", "Monitor all bookings", "Update or review payments", "Inspect notifications and conversations"], C.gold),
          ])),
      ]),
    ],
    { section: "Flow" },
  );

  // 9. Sequence flow
  slideBase(
    "Sequence Flow: Booking and Payment",
    "A single tenant booking touches multiple services through the gateway, then produces payment and notification records.",
    C.blue,
    [
      column({ width: fill, height: grow(1), justify: "center", gap: 20 }, [
        swimlane(["Tenant", "Frontend", "Gateway", "Booking Service", "Property Service", "Payment Service", "Notification"]),
        seqStep("1", "Tenant submits booking request", "Frontend", "Gateway"),
        seqStep("2", "Gateway forwards authenticated request", "Gateway", "Booking Service"),
        seqStep("3", "Booking checks property details and availability", "Booking Service", "Property Service"),
        seqStep("4", "Booking is saved as PENDING and owner alert is sent", "Booking Service", "Notification"),
        seqStep("5", "After confirmation, tenant creates payment", "Frontend", "Payment Service"),
        seqStep("6", "Payment status is saved and success/failure alert is sent", "Payment Service", "Notification"),
      ]),
    ],
    { section: "Sequence" },
  );

  function swimlane(labels) {
    return grid(
      { width: fill, height: hug, columns: labels.map(() => fr(1)), columnGap: 8 },
      labels.map((label) =>
        panel({ fill: C.navy, borderRadius: 10, padding: { x: 10, y: 10 }, width: fill, height: hug },
          text(label, { width: fill, height: hug, style: { fontSize: 16, bold: true, color: C.white, fontFace: "Aptos" } })),
      ),
    );
  }

  function seqStep(num, desc, from, to) {
    return panel(
      { fill: C.white, line: { color: C.line, width: 1 }, borderRadius: 10, padding: { x: 20, y: 13 }, width: fill, height: hug },
      row({ width: fill, height: hug, align: "center", gap: 18 }, [
        panel({ fill: C.blue, borderRadius: 18, padding: { x: 12, y: 7 }, width: fixed(44), height: hug },
          text(num, { width: fill, height: hug, style: { fontSize: 16, bold: true, color: C.white, fontFace: "Aptos" } })),
        text(`${from} → ${to}`, { width: fixed(430), height: hug, style: { fontSize: 22, bold: true, color: C.ink, fontFace: "Aptos" } }),
        text(desc, { width: fill, height: hug, style: { fontSize: 21, color: C.muted, fontFace: "Aptos" } }),
      ]),
    );
  }

  // 10. Booking state
  slideBase(
    "Booking State Diagram",
    "Booking status changes are controlled by owners/admins and influence property availability.",
    C.coral,
    [
      stateDiagram([
        ["PENDING", C.gold],
        ["CONFIRMED", C.teal],
        ["PROCESSING", C.blue],
        ["COMPLETED", C.green],
        ["CANCELLED", C.coral],
        ["FAILED", C.navy],
      ], [
        "Tenant creates booking → PENDING",
        "Owner approves → CONFIRMED",
        "Payment starts → PROCESSING",
        "Payment success → COMPLETED",
        "Owner/Admin rejects → CANCELLED",
        "Payment issue → FAILED, then retry",
      ]),
    ],
    { section: "State" },
  );

  function stateDiagram(states, notes) {
    return grid({ width: fill, height: grow(1), columns: [fr(1.2), fr(0.8)], columnGap: 42 }, [
      column({ width: fill, height: fill, justify: "center", gap: 20 }, [
        row({ width: fill, height: hug, justify: "center", align: "center", gap: 20 }, [
          nodeBox(states[0][0], "initial request", states[0][1], { width: fixed(260), fill: C.white }),
          text("→", { width: hug, height: hug, style: { fontSize: 38, bold: true, color: C.muted } }),
          nodeBox(states[1][0], "approved", states[1][1], { width: fixed(260), fill: C.white }),
          text("→", { width: hug, height: hug, style: { fontSize: 38, bold: true, color: C.muted } }),
          nodeBox(states[2][0], "payment step", states[2][1], { width: fixed(260), fill: C.white }),
        ]),
        row({ width: fill, height: hug, justify: "center", align: "center", gap: 20 }, [
          nodeBox(states[4][0], "request stopped", states[4][1], { width: fixed(260), fill: C.white }),
          text("←", { width: hug, height: hug, style: { fontSize: 38, bold: true, color: C.muted } }),
          nodeBox(states[5][0], "retry possible", states[5][1], { width: fixed(260), fill: C.white }),
          text("→", { width: hug, height: hug, style: { fontSize: 38, bold: true, color: C.muted } }),
          nodeBox(states[3][0], "finished", states[3][1], { width: fixed(260), fill: C.white }),
        ]),
      ]),
      panel({ fill: C.white, line: { color: C.line, width: 1.5 }, borderRadius: 16, padding: { x: 28, y: 26 }, width: fill, height: fill },
        column({ width: fill, height: fill, gap: 16 }, [
          text("How to explain it", { width: fill, height: hug, style: { fontSize: 31, bold: true, color: C.ink, fontFace: "Aptos Display" } }),
          bulletList(notes, C.coral),
        ])),
    ]);
  }

  // 11. Payment state
  slideBase(
    "Payment State Diagram",
    "Payments have their own lifecycle and also support monthly reminder logic for successful rent cycles.",
    C.green,
    [
      stateDiagram([
        ["INITIATED", C.gold],
        ["PROCESSING", C.blue],
        ["SUCCESS", C.green],
        ["PAYMENT DUE", C.coral],
        ["FAILED", C.navy],
        ["REFUNDED", C.teal],
      ], [
        "Payment is created from a confirmed booking",
        "Gateway simulation returns initial provider status",
        "Success creates next rent due date",
        "Scheduler sends reminder when due date passes",
        "Failed payments can be retried",
        "Admin can update status when required",
      ]),
    ],
    { section: "State" },
  );

  // 12. Data/service interaction
  slideBase(
    "Service Data Interaction",
    "Services keep their own records but exchange small DTOs through client calls when a workflow crosses boundaries.",
    C.teal,
    [
      grid({ width: fill, height: grow(1), columns: [fr(1), fr(1), fr(1)], columnGap: 26 }, [
        relationColumn("Property → Booking", ["Booking reads property owner/title", "Property booked flag is updated", "Availability depends on booking status"], C.teal),
        relationColumn("Booking → Payment", ["Payment reads booking owner/user", "Cancelled bookings block payment", "Payment links to booking ID"], C.green),
        relationColumn("Services → Notification", ["Booking alerts owner/tenant", "Payment alerts payer/admin", "Chat sends message notification"], C.coral),
      ]),
    ],
    { section: "Data flow" },
  );

  function relationColumn(title, items, color) {
    return panel({ fill: C.white, line: { color, width: 2 }, borderRadius: 18, padding: { x: 28, y: 26 }, width: fill, height: fill },
      column({ width: fill, height: fill, gap: 18 }, [
        text(title, { width: fill, height: hug, style: { fontSize: 30, bold: true, color, fontFace: "Aptos Display" } }),
        bulletList(items, color),
      ]));
  }

  // 13. Frontend
  slideBase(
    "Frontend Implementation",
    "The frontend is a React single-page application with one main app surface and an API layer that centralizes HTTP calls.",
    C.blue,
    [
      grid({ width: fill, height: grow(1), columns: [fr(0.95), fr(1.05)], columnGap: 36 }, [
        panel({ fill: C.white, line: { color: C.line, width: 1.5 }, borderRadius: 18, padding: { x: 34, y: 30 }, width: fill, height: fill },
          column({ width: fill, height: fill, gap: 18 }, [
            text("React app surface", { width: fill, height: hug, style: { fontSize: 34, bold: true, color: C.blue, fontFace: "Aptos Display" } }),
            bulletList(["Role-based dashboard rendering", "Tenant, owner, and admin navigation", "Forms for login, signup, properties, bookings, payments, profile", "Chat panel and notifications view"], C.blue),
          ])),
        panel({ fill: C.white, line: { color: C.line, width: 1.5 }, borderRadius: 18, padding: { x: 34, y: 30 }, width: fill, height: fill },
          column({ width: fill, height: fill, gap: 18 }, [
            text("API layer", { width: fill, height: hug, style: { fontSize: 34, bold: true, color: C.teal, fontFace: "Aptos Display" } }),
            bulletList(["Stores JWT session in localStorage", "Adds authorization and role headers", "Builds property search queries", "Converts backend errors into user-friendly messages"], C.teal),
          ])),
      ]),
    ],
    { section: "Frontend" },
  );

  // 14. Backend
  slideBase(
    "Backend Implementation",
    "The backend uses Spring Boot microservices with separate controllers, services, repositories, DTOs, and entities.",
    C.navy,
    [
      grid({ width: fill, height: grow(1), columns: [fr(1.1), fr(0.9)], columnGap: 42 }, [
        grid({ width: fill, height: fill, columns: [fr(1), fr(1)], rows: [fr(1), fr(1), fr(1)], columnGap: 18, rowGap: 18 }, [
          miniLayer("Controller", "REST endpoints", C.teal),
          miniLayer("Service", "Business rules", C.coral),
          miniLayer("Repository", "Database access", C.gold),
          miniLayer("DTO", "Request/response models", C.blue),
          miniLayer("Entity", "Stored data model", C.green),
          miniLayer("Client", "Service-to-service calls", C.navy),
        ]),
        column({ width: fill, height: fill, justify: "center", gap: 22 }, [
          text("Key backend rules", { width: fill, height: hug, style: { fontSize: 38, bold: true, color: C.ink, fontFace: "Aptos Display" } }),
          bulletList(["JWT authentication at the gateway", "Role checks inside service methods", "Booking conflicts blocked by availability rules", "Cancelled bookings cannot be paid", "Notifications are emitted after key events"], C.navy),
        ]),
      ]),
    ],
    { section: "Backend" },
  );

  function miniLayer(title, desc, color) {
    return nodeBox(title, desc, color, { fill: C.white, titleSize: 27, subSize: 18 });
  }

  // 15. Testing
  slideBase(
    "Testing Implemented",
    "The project now includes frontend Jest tests and expanded backend unit tests for service behavior.",
    C.gold,
    [
      grid({ width: fill, height: grow(1), columns: [fr(1), fr(1)], columnGap: 36 }, [
        panel({ fill: C.white, line: { color: C.blue, width: 2 }, borderRadius: 18, padding: { x: 34, y: 30 }, width: fill, height: fill },
          column({ width: fill, height: fill, gap: 20 }, [
            text("Frontend Jest", { width: fill, height: hug, style: { fontSize: 36, bold: true, color: C.blue, fontFace: "Aptos Display" } }),
            bulletList(["Jest + JSDOM setup", "React Testing Library render test", "API layer tests for all exported functions", "Session and friendly error tests", "Result: 2 suites, 12 tests passed"], C.blue),
          ])),
        panel({ fill: C.white, line: { color: C.green, width: 2 }, borderRadius: 18, padding: { x: 34, y: 30 }, width: fill, height: fill },
          column({ width: fill, height: fill, gap: 20 }, [
            text("Backend Unit Tests", { width: fill, height: hug, style: { fontSize: 36, bold: true, color: C.green, fontFace: "Aptos Display" } }),
            bulletList(["JUnit 5 and Mockito", "Separate tests for services", "Chat, email, reminder scheduler tests added", "Booking, payment, property, user, notification tests expanded", "Mocks isolate repositories and clients"], C.green),
          ])),
      ]),
    ],
    { section: "Testing" },
  );

  // 16. Closing
  slideBase(
    "Presentation Wrap-Up",
    "RentEase demonstrates a complete full-stack rental platform: role-based UI, secure gateway routing, microservices, persistence, notifications, chat, and testing.",
    C.teal,
    [
      grid({ width: fill, height: grow(1), columns: [fr(1.1), fr(0.9)], columnGap: 42 }, [
        column({ width: fill, height: fill, justify: "center", gap: 28 }, [
          text("Suggested demo order", { width: fill, height: hug, style: { fontSize: 42, bold: true, color: C.ink, fontFace: "Aptos Display" } }),
          bulletList(["Start with problem and roles", "Show architecture and microservices", "Explain tenant booking sequence", "Show booking and payment states", "End with testing result and reliability"], C.teal),
        ]),
        panel({ fill: C.navy, borderRadius: 24, padding: { x: 42, y: 40 }, width: fill, height: fill },
          column({ width: fill, height: fill, justify: "center", gap: 22 }, [
            text("Final takeaway", { width: fill, height: hug, style: { fontSize: 26, bold: true, color: C.gold, fontFace: "Aptos" } }),
            text("RentEase is not only a CRUD app. It connects real rental workflows across users, services, payments, notifications, and operational control.", {
              width: fill,
              height: hug,
              style: { fontSize: 38, bold: true, color: C.white, fontFace: "Aptos Display" },
            }),
          ])),
      ]),
    ],
    { section: "Conclusion" },
  );

  const pptxBlob = await PresentationFile.exportPptx(deck);
  await pptxBlob.save(PPTX_PATH);

  for (let i = 0; i < deck.slides.items.length; i += 1) {
    const slide = deck.slides.items[i];
    const canvas = new Canvas(W, H);
    const ctx = canvas.getContext("2d");
    await drawSlideToCtx(slide, deck, ctx);
    await canvas.toFile(path.join(PREVIEW_DIR, `slide-${String(i + 1).padStart(2, "0")}.png`));
  }

  fs.writeFileSync(
    `${OUT_DIR}/RentEase_Project_Presentation_summary.txt`,
    [
      "RentEase Project Presentation",
      `Slides: ${deck.slides.items.length}`,
      `PPTX: ${PPTX_PATH}`,
      `Previews: ${PREVIEW_DIR}`,
      "Contents: overview, architecture, use cases, workflows, sequence flow, state diagrams, modules, testing, conclusion.",
    ].join("\n"),
    "utf8",
  );

  return { pptxPath: PPTX_PATH, previewDir: PREVIEW_DIR, slideCount: deck.slides.items.length };
}
