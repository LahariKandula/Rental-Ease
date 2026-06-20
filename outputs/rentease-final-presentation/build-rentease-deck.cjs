const fs = require("fs");
const path = require("path");
const PptxGenJS = require("pptxgenjs");
const sharp = require("sharp");

const root = __dirname;
const outDir = path.join(root, "output");
const assetDir = path.join(root, "assets");
fs.mkdirSync(outDir, { recursive: true });
fs.mkdirSync(assetDir, { recursive: true });

const pptx = new PptxGenJS();
pptx.layout = "LAYOUT_WIDE";
pptx.author = "RentEase";
pptx.subject = "RentEase microservices project presentation";
pptx.title = "RentEase Project Presentation";
pptx.company = "RentEase";
pptx.lang = "en-US";
pptx.theme = {
  headFontFace: "Aptos Display",
  bodyFontFace: "Aptos",
  lang: "en-US",
};
pptx.defineLayout({ name: "CUSTOM_WIDE", width: 13.333, height: 7.5 });
pptx.layout = "CUSTOM_WIDE";

const C = {
  ink: "12202B",
  muted: "5E6E7A",
  paper: "F8FAF7",
  white: "FFFFFF",
  blue: "1E6B8C",
  teal: "2F9D8C",
  leaf: "7FB069",
  gold: "F2B84B",
  coral: "D86C5B",
  line: "D9E4DF",
  dark: "0F1C22",
};

function addBg(slide, fill = C.paper) {
  slide.background = { color: fill };
}

function addTitle(slide, title, subtitle) {
  slide.addText(title, {
    x: 0.55, y: 0.35, w: 8.4, h: 0.45,
    margin: 0, fontFace: "Aptos Display", fontSize: 25,
    bold: true, color: C.ink, breakLine: false, fit: "shrink",
  });
  if (subtitle) {
    slide.addText(subtitle, {
      x: 0.56, y: 0.86, w: 9.9, h: 0.32,
      margin: 0, fontSize: 10.5, color: C.muted, fit: "shrink",
    });
  }
}

function footer(slide, n) {
  slide.addText(`RentEase | ${String(n).padStart(2, "0")}`, {
    x: 11.55, y: 7.05, w: 1.15, h: 0.18, margin: 0,
    fontSize: 6.5, color: "7A8A92", align: "right",
  });
}

function pill(slide, text, x, y, w, color = C.blue, fill = "E8F2EF") {
  slide.addShape(pptx.ShapeType.roundRect, {
    x, y, w, h: 0.34, rectRadius: 0.06,
    fill: { color: fill }, line: { color: fill },
  });
  slide.addText(text, { x: x + 0.08, y: y + 0.09, w: w - 0.16, h: 0.12, margin: 0, fontSize: 7.5, bold: true, color, fit: "shrink", align: "center" });
}

function bullet(slide, text, x, y, w, color = C.ink) {
  slide.addShape(pptx.ShapeType.ellipse, { x, y: y + 0.05, w: 0.08, h: 0.08, fill: { color: C.teal }, line: { color: C.teal } });
  slide.addText(text, { x: x + 0.16, y, w, h: 0.28, margin: 0, fontSize: 10.5, color, fit: "shrink", breakLine: false });
}

function addCode(slide, lines, x, y, w, h) {
  slide.addShape(pptx.ShapeType.roundRect, { x, y, w, h, rectRadius: 0.08, fill: { color: "101820" }, line: { color: "20303A" } });
  slide.addText(lines.join("\n"), { x: x + 0.18, y: y + 0.17, w: w - 0.35, h: h - 0.3, margin: 0, fontFace: "Cascadia Mono", fontSize: 8.3, color: "E8F7F4", fit: "shrink", breakLine: false });
}

async function svgPng(name, svg, width = 1600, height = 900) {
  const svgPath = path.join(assetDir, `${name}.svg`);
  const pngPath = path.join(assetDir, `${name}.png`);
  fs.writeFileSync(svgPath, svg, "utf8");
  await sharp(Buffer.from(svg)).png().resize(width, height, { fit: "contain", background: "#F8FAF7" }).toFile(pngPath);
  return pngPath;
}

const svgWrap = (body) => `<svg xmlns="http://www.w3.org/2000/svg" width="1600" height="900" viewBox="0 0 1600 900"><defs><marker id="arrow" markerWidth="12" markerHeight="12" refX="10" refY="6" orient="auto"><path d="M2,2 L10,6 L2,10 z" fill="#1E6B8C"/></marker><style>.t{font-family:Aptos,Arial,sans-serif;fill:#12202B}.m{font-family:Aptos,Arial,sans-serif;fill:#5E6E7A}.b{fill:#fff;stroke:#D9E4DF;stroke-width:3}.role{fill:#E8F2EF;stroke:#2F9D8C;stroke-width:3}.svc{fill:#FFFFFF;stroke:#1E6B8C;stroke-width:3}.db{fill:#FDF4DB;stroke:#F2B84B;stroke-width:3}.line{stroke:#1E6B8C;stroke-width:3;fill:none;marker-end:url(#arrow)}.thin{stroke:#8AA5A2;stroke-width:2;fill:none;marker-end:url(#arrow)}.assoc{stroke:#8AA5A2;stroke-width:2;fill:none}.small{font-size:22px}.med{font-size:28px;font-weight:700}.big{font-size:36px;font-weight:700}</style></defs><rect width="1600" height="900" fill="#F8FAF7"/>${body}</svg>`;

async function makeAssets() {
  const architecture = await svgPng("system-architecture", svgWrap(`
    <text class="t big" x="70" y="72">System Flow Architecture</text>
    <rect class="role" x="75" y="150" width="240" height="92" rx="22"/><text class="t med" x="135" y="205">Client UI</text>
    <rect class="svc" x="430" y="135" width="280" height="122" rx="22"/><text class="t med" x="488" y="184">API Gateway</text><text class="m small" x="480" y="220">JWT filter + routing</text>
    <rect class="svc" x="830" y="75" width="245" height="74" rx="16"/><text class="t med" x="878" y="122">Eureka</text>
    <line class="line" x1="315" y1="196" x2="430" y2="196"/><line class="thin" x1="710" y1="155" x2="830" y2="118"/>
    ${[
      ["Auth", 250, 360, "auth_db"], ["User", 515, 360, "user_db"], ["Property", 780, 360, "property_db"],
      ["Booking", 1045, 360, "booking_db"], ["Payment", 1310, 360, "payment_db"], ["Notification", 645, 650, "email / SSE"]
    ].map(([a,x,y,d]) => `<rect class="svc" x="${x}" y="${y}" width="205" height="84" rx="18"/><text class="t med" x="${x+34}" y="${y+51}">${a}</text><rect class="${d.includes('_') ? 'db' : 'role'}" x="${x+22}" y="${y+105}" width="162" height="58" rx="16"/><text class="m small" x="${x+44}" y="${y+142}">${d}</text><line class="thin" x1="570" y1="257" x2="${x+103}" y2="${y}"/>`).join("")}
    <line class="thin" x1="1148" y1="444" x2="883" y2="650"/><line class="thin" x1="1410" y1="444" x2="850" y2="650"/><line class="thin" x1="355" y1="444" x2="720" y2="650"/>
  `));

  const usecase = await svgPng("use-case-diagram", svgWrap(`
    <text class="t big" x="70" y="72">Use Case Diagram</text>
    ${[["Tenant",100,170],["Owner",100,590],["Admin",1290,380]].map(([r,x,y]) => `<circle cx="${x+55}" cy="${y}" r="32" fill="#2F9D8C"/><line x1="${x+55}" y1="${y+32}" x2="${x+55}" y2="${y+116}" stroke="#12202B" stroke-width="5"/><line x1="${x+8}" y1="${y+67}" x2="${x+102}" y2="${y+67}" stroke="#12202B" stroke-width="5"/><line x1="${x+55}" y1="${y+116}" x2="${x+16}" y2="${y+174}" stroke="#12202B" stroke-width="5"/><line x1="${x+55}" y1="${y+116}" x2="${x+96}" y2="${y+174}" stroke="#12202B" stroke-width="5"/><text class="t med" x="${x+6}" y="${y+220}">${r}</text>`).join("")}
    <rect x="330" y="130" width="820" height="660" rx="36" fill="#fff" stroke="#D9E4DF" stroke-width="4"/><text class="m small" x="655" y="178">RentEase Platform</text>
    ${[
      ["Register / Login",470,230],["Search Properties",760,230],["Book Property",560,350],["Pay Rent",850,350],["Chat on Booking",570,470],["Receive Notifications",850,470],["Manage Properties",485,610],["Approve Booking",795,610],["Manage Users &amp; Reports",620,720]
    ].map(([t,x,y]) => `<ellipse cx="${x}" cy="${y}" rx="150" ry="46" fill="#E8F2EF" stroke="#1E6B8C" stroke-width="3"/><text class="t small" x="${x-95}" y="${y+8}">${t}</text>`).join("")}
    <line class="assoc" x1="215" y1="215" x2="470" y2="230"/><line class="assoc" x1="215" y1="215" x2="760" y2="230"/><line class="assoc" x1="215" y1="215" x2="560" y2="350"/><line class="assoc" x1="215" y1="215" x2="850" y2="350"/><line class="assoc" x1="215" y1="635" x2="485" y2="610"/><line class="assoc" x1="215" y1="635" x2="795" y2="610"/><line class="assoc" x1="1290" y1="500" x2="620" y2="720"/>
  `));

  const process = await svgPng("process-flow", svgWrap(`
    <text class="t big" x="70" y="72">Main Process Flow</text>
    ${[
      ["1", "Register", "Auth creates account", 110, 245],
      ["2", "Login", "Gateway receives JWT", 360, 245],
      ["3", "Search", "Tenant finds property", 610, 245],
      ["4", "Book", "Availability checked", 860, 245],
      ["5", "Pay", "Simulation/Stripe/Razorpay", 1110, 245],
      ["6", "Notify", "Email + SSE stream", 1360, 245],
    ].map(([n,t,d,x,y]) => `<circle cx="${x}" cy="${y}" r="56" fill="#1E6B8C"/><text x="${x-14}" y="${y+12}" font-family="Aptos" font-size="40" fill="#fff" font-weight="700">${n}</text><text class="t med" x="${x-65}" y="${y+112}">${t}</text><text class="m small" x="${x-90}" y="${y+150}">${d}</text>`).join("")}
    ${[225,475,725,975,1225].map(x => `<line class="line" x1="${x}" y1="245" x2="${x+95}" y2="245"/>`).join("")}
    <rect class="b" x="190" y="545" width="1220" height="150" rx="24"/><text class="t med" x="240" y="602">Status loop</text><text class="m small" x="240" y="642">Owner confirms or rejects booking, payment status changes, property booking flag refreshes, and notifications are sent.</text>
  `));

  const sequence = await svgPng("sequence-flow", svgWrap(`
    <text class="t big" x="70" y="72">Booking + Payment Sequence Flow</text>
    ${["Tenant","Gateway","Booking","Property","Payment","Notification"].map((t,i)=>`<rect class="svc" x="${115+i*245}" y="135" width="170" height="58" rx="14"/><text class="t small" x="${145+i*245}" y="173">${t}</text><line x1="${200+i*245}" y1="193" x2="${200+i*245}" y2="760" stroke="#C8D8D3" stroke-width="3" stroke-dasharray="8 10"/>`).join("")}
    ${[
      [200,445,245,"POST /bookings"],
      [445,690,315,"route to booking"],
      [690,935,365,"validate property"],
      [935,690,415,"availability ok"],
      [690,1180,485,"create payment"],
      [1180,690,545,"payment status"],
      [690,1425,605,"send event"],
      [1425,200,665,"email / SSE"],
    ].map(([a,b,y,t])=>`<line class="line" x1="${a}" y1="${y}" x2="${b}" y2="${y}"/><text class="m small" x="${Math.min(a,b)+30}" y="${y-12}">${t}</text>`).join("")}
    <text class="t small" x="410" y="740">Final state: booking and payment records persisted, property status refreshed, user notified.</text>
  `));

  const swagger = await svgPng("swagger-documentation", svgWrap(`
    <text class="t big" x="70" y="72">Swagger / OpenAPI Documentation</text>
    <rect class="svc" x="120" y="150" width="560" height="600" rx="28"/><text class="t med" x="170" y="215">OpenAPI 3.0 contract</text><text class="m small" x="170" y="270">/auth, /users, /properties, /bookings, /payments, /notifications</text><text class="m small" x="170" y="330">JWT bearer security for protected APIs</text><text class="m small" x="170" y="390">Schemas for request and response DTOs</text><text class="m small" x="170" y="450">Role headers documented for gateway-forwarded identity</text><text class="m small" x="170" y="510">Webhook endpoints for Stripe and Razorpay</text>
    <rect class="b" x="790" y="150" width="630" height="600" rx="28"/><text class="t med" x="835" y="215">How it helps presentation</text><text class="m small" x="835" y="275">Shows complete API surface, not only screenshots.</text><text class="m small" x="835" y="335">Lets evaluators test endpoints with request bodies.</text><text class="m small" x="835" y="395">Documents authentication and role-based access.</text><text class="m small" x="835" y="455">Connects backend implementation to professional API practice.</text>
  `));
  return { architecture, usecase, process, sequence, swagger };
}

function addImageSlide(n, title, subtitle, imgPath) {
  const slide = pptx.addSlide(); addBg(slide); addTitle(slide, title, subtitle);
  slide.addImage({ path: imgPath, x: 0.55, y: 1.28, w: 12.25, h: 5.5 });
  footer(slide, n);
}

function addSimpleSlide(n, title, subtitle, items, accent = C.teal) {
  const slide = pptx.addSlide(); addBg(slide); addTitle(slide, title, subtitle);
  slide.addShape(pptx.ShapeType.rect, { x: 0.55, y: 1.35, w: 0.08, h: 4.75, fill: { color: accent }, line: { color: accent } });
  items.forEach((it, i) => {
    const y = 1.45 + i * 0.72;
    slide.addText(it[0], { x: 0.85, y, w: 3.1, h: 0.22, margin: 0, fontSize: 12.5, bold: true, color: C.ink, fit: "shrink" });
    slide.addText(it[1], { x: 3.9, y: y - 0.01, w: 7.6, h: 0.34, margin: 0, fontSize: 10.2, color: C.muted, fit: "shrink" });
  });
  footer(slide, n);
}

function writeOpenApi() {
  const yaml = `openapi: 3.0.3
info:
  title: RentEase Microservices API
  version: 1.0.0
  description: Swagger/OpenAPI documentation for the RentEase property rental platform.
servers:
  - url: http://localhost:8080
    description: Spring Cloud Gateway
security:
  - bearerAuth: []
tags:
  - name: Auth
  - name: Users
  - name: Properties
  - name: Bookings
  - name: Payments
  - name: Notifications
paths:
  /auth/register:
    post:
      tags: [Auth]
      security: []
      summary: Register tenant or owner account
      responses: { "201": { description: Registered } }
  /auth/login:
    post:
      tags: [Auth]
      security: []
      summary: Login and receive JWT
      responses: { "200": { description: Authenticated } }
  /auth/forgot-password:
    post:
      tags: [Auth]
      security: []
      summary: Send reset code to email
      responses: { "200": { description: Reset code sent } }
  /auth/verify-reset-code:
    post:
      tags: [Auth]
      security: []
      summary: Verify reset code
      responses: { "200": { description: Code verified } }
  /auth/reset-password:
    post:
      tags: [Auth]
      security: []
      summary: Reset password
      responses: { "200": { description: Password reset } }
  /users:
    get:
      tags: [Users]
      summary: Admin list users
      responses: { "200": { description: Users returned } }
    post:
      tags: [Users]
      summary: Admin create user profile
      responses: { "201": { description: User created } }
  /users/me:
    get:
      tags: [Users]
      summary: Get logged-in user profile
      responses: { "200": { description: Profile returned } }
    put:
      tags: [Users]
      summary: Update own profile
      responses: { "200": { description: Profile updated } }
  /properties:
    get:
      tags: [Properties]
      summary: Search properties
      parameters:
        - { name: query, in: query, schema: { type: string } }
        - { name: location, in: query, schema: { type: string } }
        - { name: minPrice, in: query, schema: { type: number } }
        - { name: maxPrice, in: query, schema: { type: number } }
      responses: { "200": { description: Properties returned } }
    post:
      tags: [Properties]
      summary: Owner/admin create property
      responses: { "201": { description: Property created } }
  /bookings:
    get:
      tags: [Bookings]
      summary: Admin list bookings
      responses: { "200": { description: Bookings returned } }
    post:
      tags: [Bookings]
      summary: Tenant/admin create booking
      responses: { "201": { description: Booking created }, "409": { description: Date conflict } }
  /bookings/my:
    get:
      tags: [Bookings]
      summary: Tenant list own bookings
      responses: { "200": { description: Bookings returned } }
  /bookings/{id}/messages:
    get:
      tags: [Bookings]
      summary: Read booking chat messages
      parameters: [ { name: id, in: path, required: true, schema: { type: integer } } ]
      responses: { "200": { description: Messages returned } }
    post:
      tags: [Bookings]
      summary: Send booking chat message
      parameters: [ { name: id, in: path, required: true, schema: { type: integer } } ]
      responses: { "201": { description: Message sent } }
  /payments:
    get:
      tags: [Payments]
      summary: Admin list payments
      responses: { "200": { description: Payments returned } }
    post:
      tags: [Payments]
      summary: Create payment for booking
      responses: { "201": { description: Payment created } }
  /payments/webhooks/stripe:
    post:
      tags: [Payments]
      security: []
      summary: Stripe payment webhook
      responses: { "200": { description: Payment status updated } }
  /payments/webhooks/razorpay:
    post:
      tags: [Payments]
      security: []
      summary: Razorpay payment webhook
      responses: { "200": { description: Payment status updated } }
  /notifications:
    get:
      tags: [Notifications]
      summary: Admin list notifications
      responses: { "200": { description: Notifications returned } }
    post:
      tags: [Notifications]
      summary: Send notification
      responses: { "201": { description: Notification created } }
  /notifications/my:
    get:
      tags: [Notifications]
      summary: User list own notifications
      responses: { "200": { description: Notifications returned } }
components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT
  parameters:
    AuthRole:
      name: X-Auth-Role
      in: header
      schema: { type: string, enum: [ADMIN, OWNER, TENANT] }
    AuthUser:
      name: X-Auth-User
      in: header
      schema: { type: string, format: email }
    AuthUserId:
      name: X-Auth-User-Id
      in: header
      schema: { type: integer }
`;
  fs.writeFileSync(path.join(outDir, "rentease-openapi.yaml"), yaml, "utf8");
}

async function main() {
  writeOpenApi();
  const img = await makeAssets();

  let s = pptx.addSlide(); addBg(s, C.dark);
  s.addShape(pptx.ShapeType.rect, { x: 0, y: 0, w: 13.333, h: 7.5, fill: { color: C.dark }, line: { color: C.dark } });
  s.addText("RentEase", { x: 0.7, y: 1.25, w: 6.2, h: 0.82, margin: 0, fontFace: "Aptos Display", fontSize: 50, bold: true, color: C.white, fit: "shrink" });
  s.addText("Property rental platform built with Spring Boot microservices", { x: 0.72, y: 2.16, w: 6.7, h: 0.36, margin: 0, fontSize: 15, color: "B7D9D1", fit: "shrink" });
  s.addShape(pptx.ShapeType.arc, { x: 7.25, y: 0.75, w: 5.1, h: 5.1, line: { color: C.teal, width: 3, transparency: 10 } });
  ["Gateway", "Auth", "Users", "Properties", "Bookings", "Payments", "Notifications"].forEach((t, i) => pill(s, t, 7.35 + (i % 2) * 2.25, 1.55 + Math.floor(i / 2) * 0.78, 1.75, i % 2 ? C.gold : C.teal, i % 2 ? "3C3420" : "14312F"));
  s.addText("Presentation date: 04 May 2026", { x: 0.72, y: 6.65, w: 3.4, h: 0.2, margin: 0, fontSize: 9.5, color: "9CB7B0" });
  footer(s, 1);

  addSimpleSlide(2, "Project Overview", "RentEase connects tenants, owners, and admins through a secure rental workflow.", [
    ["Problem solved", "Centralizes property listing, booking, payment, chat, and notification flows."],
    ["Architecture choice", "Independent Spring Boot services connected through Eureka and Spring Cloud Gateway."],
    ["Security model", "JWT-based gateway validation forwards user identity and role headers to services."],
    ["Data model", "Separate MySQL database per core service for clean ownership of business data."],
    ["Presentation focus", "Backend architecture, API flow, diagrams, Swagger documentation, and implementation evidence."],
  ]);

  addSimpleSlide(3, "What I Built", "The implemented modules cover the complete rental lifecycle from account creation to notification.", [
    ["Auth service", "Registration, login, BCrypt password storage, JWT issue, password reset codes, profile sync."],
    ["User service", "Admin user management, self profile update, internal lookup APIs."],
    ["Property service", "Owner/admin property CRUD, search filters, booking status updates, stream publishing."],
    ["Booking service", "Availability checks, calendars, status changes, owner/tenant access rules, booking chat."],
    ["Payment service", "Payment creation, simulated gateway, optional Stripe/Razorpay setup, webhooks, reminders."],
    ["Notification service", "Notification persistence, email delivery, test email, user/admin notification streams."],
  ], C.leaf);

  addImageSlide(4, "Use Case Diagram", "Tenant, owner, and admin actions mapped to platform capabilities.", img.usecase);
  addImageSlide(5, "System Flow Architecture", "Gateway, service discovery, service modules, databases, and notification path.", img.architecture);
  addImageSlide(6, "Main Process Flow", "End-to-end path from account creation through property booking and notification.", img.process);
  addImageSlide(7, "Sequence Flow", "Core interaction sequence for booking creation, payment, and notification.", img.sequence);

  addSimpleSlide(8, "Technology Stack", "The stack is stable and presentation-friendly: Java 17, Spring Boot, Spring Cloud, and MySQL.", [
    ["Backend", "Java 17, Spring Boot 3.3.13, Maven multi-module project."],
    ["Microservices", "Spring Cloud 2023.0.6, Eureka service registry, Spring Cloud Gateway."],
    ["Security", "Spring Security, BCrypt password encoder, JJWT 0.12.6."],
    ["Persistence", "Spring Data JPA, Hibernate, MySQL databases per service."],
    ["Realtime/events", "WebSocket/SSE style stream services for bookings, properties, and notifications."],
    ["Quality", "JUnit/Spring Boot tests and JaCoCo configured across service modules."],
  ], C.gold);

  addSimpleSlide(9, "Frontend Implementation", "The React interface connects directly to the gateway APIs and changes by user role.", [
    ["React + Vite", "Frontend is built with React 18 and Vite for a fast single-page app experience."],
    ["Role dashboards", "Tenant, owner, and admin each see different navigation, stats, and workflows."],
    ["API layer", "api.js centralizes fetch calls, JWT headers, role headers, session storage, and friendly errors."],
    ["Rental workflow", "UI supports property search, availability check, booking creation, payments, chat, and notifications."],
    ["Payment UI", "Tenant can choose card, UPI, bank transfer, or wallet style payment entry before request creation."],
    ["Frontend tests", "Jest and Testing Library verify auth screen rendering, API calls, session storage, and error messages."],
  ], C.blue);

  addSimpleSlide(10, "Database Design", "Each service owns its data and exposes only the APIs other services need.", [
    ["auth_db", "AuthUser: credentials, role, reset code, reset expiry."],
    ["user_db", "UserProfile: display profile synchronized during registration."],
    ["property_db", "Property: title, location, price, owner, image URL, current booking state."],
    ["booking_db", "Booking and ChatMessage: tenant, owner, property, date, status, conversation history."],
    ["payment_db", "Payment: amount, provider, transaction ID, status, checkout details, due reminders."],
    ["Notification store", "Notification messages are exposed to users/admins and delivered over email/stream."],
  ], C.coral);

  addSimpleSlide(11, "Security And Roles", "Gateway JWT validation protects the platform and services enforce business permissions.", [
    ["Public APIs", "/auth/** is public for register, login, forgot password, code verification, reset password."],
    ["Protected APIs", "User, property, booking, payment, and notification routes require JWT at the gateway."],
    ["Forwarded identity", "Services read X-Auth-User, X-Auth-User-Id, and X-Auth-Role after gateway validation."],
    ["Role checks", "Tenant can book/pay, owner can manage properties and booking status, admin can manage all."],
    ["Password safety", "BCrypt hashes passwords and reset codes expire after 10 minutes."],
  ], C.blue);

  s = pptx.addSlide(); addBg(s); addTitle(s, "Swagger Documentation", "A Swagger/OpenAPI file is included with the deck output for API explanation and testing.");
  s.addImage({ path: img.swagger, x: 0.55, y: 1.22, w: 12.25, h: 4.55 });
  addCode(s, [
    "Swagger file: outputs/rentease-final-presentation/output/rentease-openapi.yaml",
    "Open in Swagger Editor or serve through springdoc-openapi in the gateway.",
    "Main tags: Auth, Users, Properties, Bookings, Payments, Notifications",
  ], 1.0, 6.0, 11.3, 0.72);
  footer(s, 12);

  s = pptx.addSlide(); addBg(s); addTitle(s, "API Surface", "Representative routes exposed through the gateway.");
  const endpoints = [
    ["Auth", "POST /auth/register, /auth/login, /auth/forgot-password, /auth/reset-password"],
    ["Users", "GET /users/me, PUT /users/me, admin CRUD /users"],
    ["Properties", "GET /properties with filters, POST /properties, PUT/DELETE /properties/{id}"],
    ["Bookings", "POST /bookings, GET /bookings/my, /owner/my, availability, calendar, chat messages"],
    ["Payments", "POST /payments, process/success/fail/refund, booking lookup, Stripe/Razorpay webhooks"],
    ["Notifications", "POST /notifications, GET /notifications/my, SSE stream endpoints, test email"],
  ];
  endpoints.forEach((e, i) => {
    const y = 1.45 + i * 0.75;
    s.addText(e[0], { x: 0.72, y, w: 1.45, h: 0.24, margin: 0, fontSize: 12, bold: true, color: C.blue, fit: "shrink" });
    s.addText(e[1], { x: 2.05, y, w: 10.1, h: 0.28, margin: 0, fontFace: "Cascadia Mono", fontSize: 8.7, color: C.ink, fit: "shrink" });
  });
  footer(s, 13);

  addSimpleSlide(14, "Important Business Rules", "These are the rules that prove the project is more than basic CRUD.", [
    ["Registration", "Signup cannot create admin accounts; profile sync retries and rolls back auth user if sync fails."],
    ["Booking", "Tenant bookings default to PENDING and conflict if another blocking status exists for the same date."],
    ["Property state", "Booking changes refresh booked/currentBookingId/bookedByUserId in property-service."],
    ["Chat", "Only tenant, owner, or admin related to a booking can read/send booking messages."],
    ["Payment", "Tenant can pay only their own booking; payment is blocked for cancelled bookings."],
    ["Notifications", "Account, booking, chat, payment, and reminder events send notification messages."],
  ], C.teal);

  addSimpleSlide(15, "Testing And Quality", "The project includes test structure and coverage configuration for service-level confidence.", [
    ["Controller tests", "Controllers are covered per service for API behavior."],
    ["Service tests", "Business logic tests exist for auth, user, property, booking, payment, and notifications."],
    ["Repository/entity tests", "Persistence-facing objects and repositories have focused test files."],
    ["Gateway tests", "JWT utility, route validator, filter, and application tests are present."],
    ["JaCoCo", "Coverage reporting is configured in service Maven builds."],
    ["Run command", "Use mvn clean test from the root or run service modules individually."],
  ], C.leaf);

  addSimpleSlide(16, "How To Run And Demo", "A simple demo script for tomorrow: registry first, gateway second, then services.", [
    ["1. Start Eureka", "mvn -pl service-registry spring-boot:run"],
    ["2. Start gateway", "mvn -pl gateway-service spring-boot:run on port 8080."],
    ["3. Start services", "Auth 8081, User 8082, Property 8083, Booking 8084, Payment 8085, Notification 8086."],
    ["4. Demo flow", "Register tenant/owner, login, create property, search, book, pay, view notifications."],
    ["5. Swagger", "Show the OpenAPI YAML in Swagger Editor to demonstrate documented routes."],
  ], C.gold);

  s = pptx.addSlide(); addBg(s, C.dark);
  s.addText("Closing", { x: 0.78, y: 0.7, w: 3.4, h: 0.48, margin: 0, fontSize: 28, bold: true, color: C.white, fit: "shrink" });
  s.addText("RentEase demonstrates a complete microservices backend for a property rental platform.", { x: 0.78, y: 1.55, w: 8.8, h: 0.74, margin: 0, fontSize: 27, bold: true, color: C.white, fit: "shrink" });
  [["Secure", "JWT + roles"], ["Scalable", "service discovery + gateway"], ["Complete", "booking, payment, chat, notifications"], ["Documented", "Swagger/OpenAPI included"]].forEach((p, i) => {
    s.addText(p[0], { x: 1.0 + i * 3.0, y: 4.08, w: 1.8, h: 0.35, margin: 0, fontSize: 18, bold: true, color: [C.teal, C.gold, C.leaf, C.coral][i], fit: "shrink" });
    s.addText(p[1], { x: 1.0 + i * 3.0, y: 4.56, w: 2.3, h: 0.28, margin: 0, fontSize: 11, color: "B7C8C2", fit: "shrink" });
  });
  s.addText("Thank you", { x: 0.78, y: 6.45, w: 2.0, h: 0.3, margin: 0, fontSize: 16, color: "B7D9D1" });
  footer(s, 17);

  const deckPath = path.join(outDir, "RentEase_Project_Presentation_With_Frontend.pptx");
  await pptx.writeFile({ fileName: deckPath });
  const previewSvg = svgWrap(`<text class="t big" x="110" y="130">RentEase Project Presentation</text><text class="m small" x="110" y="190">16-slide deck exported successfully.</text><rect class="svc" x="120" y="280" width="280" height="100" rx="20"/><text class="t med" x="185" y="342">PPTX</text><rect class="role" x="480" y="280" width="280" height="100" rx="20"/><text class="t med" x="540" y="342">Swagger</text><rect class="db" x="840" y="280" width="280" height="100" rx="20"/><text class="t med" x="910" y="342">Diagrams</text>`);
  const previewPath = await svgPng("deck-preview-summary", previewSvg);
  console.log(JSON.stringify({ deckPath, swaggerPath: path.join(outDir, "rentease-openapi.yaml"), previewPath, slideCount: pptx._slides.length }, null, 2));
}

main().catch(err => {
  console.error(err);
  process.exit(1);
});
