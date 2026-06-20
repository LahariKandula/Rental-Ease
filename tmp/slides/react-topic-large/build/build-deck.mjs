const fs = await import("node:fs/promises");
const path = await import("node:path");
const { Presentation, PresentationFile } = await import("@oai/artifact-tool");

const W = 1280;
const H = 720;
const OUT_DIR = "C:\\Users\\HP\\eclipse-workspace\\RentEase1\\outputs\\react-topic-large";
const SCRATCH_DIR = "C:\\Users\\HP\\eclipse-workspace\\RentEase1\\tmp\\slides\\react-topic-large";
const PREVIEW_DIR = path.join(SCRATCH_DIR, "preview");
const OUTPUT_PATH = path.join(OUT_DIR, "output.pptx");
const INSPECT_PATH = path.join(SCRATCH_DIR, "inspect.ndjson");

const C = {
  bg: "#F4F7FB",
  panel: "#FFFFFF",
  ink: "#1F2937",
  muted: "#64748B",
  navy: "#193559",
  blue: "#2563EB",
  cyan: "#0EA5E9",
  green: "#059669",
  amber: "#D97706",
  rose: "#DC2626",
  border: "#D8E1EC",
  softBlue: "#EAF2FF",
  softCyan: "#EDF9FF",
  softGreen: "#ECFDF5",
  softAmber: "#FFF7ED",
  softRose: "#FEF2F2",
  dark: "#0F172A",
  white: "#FFFFFF",
  codeMuted: "#94A3B8",
};

const F = {
  title: "Poppins",
  body: "Lato",
  mono: "Aptos Mono",
};

const inspect = [];

async function ensureDirs() {
  await fs.mkdir(OUT_DIR, { recursive: true });
  await fs.mkdir(PREVIEW_DIR, { recursive: true });
}

function addShape(slide, geometry, left, top, width, height, fill, line = fill, lineWidth = 0) {
  return slide.shapes.add({
    geometry,
    position: { left, top, width, height },
    fill,
    line: { style: "solid", fill: line, width: lineWidth },
  });
}

function addRound(slide, left, top, width, height, fill, line = C.border, lineWidth = 1) {
  return slide.shapes.add({
    geometry: "roundRect",
    position: { left, top, width, height },
    fill,
    line: { style: "solid", fill: line, width: lineWidth },
    adjustmentList: [{ name: "adj", formula: "val 16000" }],
  });
}

function addText(slide, slideNo, text, left, top, width, height, opts = {}) {
  const {
    fontSize = 22,
    color = C.ink,
    bold = false,
    face = F.body,
    align = "left",
    valign = "top",
  } = opts;
  const box = slide.shapes.add({
    geometry: "rect",
    position: { left, top, width, height },
    fill: "#00000000",
    line: { style: "solid", fill: "#00000000", width: 0 },
  });
  box.text = text;
  box.text.fontSize = fontSize;
  box.text.color = color;
  box.text.bold = bold;
  box.text.typeface = face;
  box.text.alignment = align;
  box.text.verticalAlignment = valign;
  box.text.insets = { left: 0, right: 0, top: 0, bottom: 0 };
  inspect.push({ kind: "textbox", slide: slideNo, text: String(text), bbox: [left, top, width, height] });
}

function bullets(slide, slideNo, items, left, top, width, height, fontSize = 17, color = C.ink) {
  addText(slide, slideNo, items.map((x) => `• ${x}`).join("\n"), left, top, width, height, {
    fontSize,
    color,
    face: F.body,
  });
}

function header(slide, slideNo, section, title, subtitle) {
  addText(slide, slideNo, section.toUpperCase(), 72, 40, 220, 18, {
    fontSize: 14,
    bold: true,
    face: F.title,
    color: C.blue,
  });
  addText(slide, slideNo, title, 72, 72, 980, 48, {
    fontSize: 30,
    bold: true,
    face: F.title,
    color: C.navy,
  });
  addText(slide, slideNo, subtitle, 72, 124, 1060, 42, {
    fontSize: 18,
    color: C.muted,
  });
}

function footer(slide, slideNo) {
  addShape(slide, "rect", 72, 684, 1136, 1, C.border);
  addText(slide, slideNo, "Detailed React concept deck", 72, 692, 220, 12, {
    fontSize: 11,
    color: C.muted,
  });
  addText(slide, slideNo, `Slide ${slideNo}`, 1130, 692, 78, 12, {
    fontSize: 11,
    color: C.muted,
    align: "right",
  });
}

function card(slide, slideNo, title, body, left, top, width, height, accent, fill = C.panel) {
  addRound(slide, left, top, width, height, fill, C.border, 1);
  addShape(slide, "rect", left, top, 8, height, accent);
  addText(slide, slideNo, title, left + 22, top + 16, width - 36, 24, {
    fontSize: 21,
    bold: true,
    face: F.title,
    color: C.navy,
  });
  if (Array.isArray(body)) {
    bullets(slide, slideNo, body, left + 22, top + 52, width - 36, height - 66, 16);
  } else {
    addText(slide, slideNo, body, left + 22, top + 52, width - 36, height - 66, {
      fontSize: 16,
      color: C.ink,
    });
  }
}

function slide1(p) {
  const n = 1;
  const s = p.slides.add();
  s.background.fill = C.bg;
  addRound(s, 52, 40, 1176, 620, C.panel, C.border, 1);
  addShape(s, "rect", 52, 40, 20, 620, C.navy);
  addText(s, n, "REACT ADVANCED BASICS", 104, 96, 280, 20, {
    fontSize: 15,
    bold: true,
    face: F.title,
    color: C.blue,
  });
  addText(s, n, "Component Lifecycle,\nFragments and Pure Components", 104, 128, 650, 118, {
    fontSize: 34,
    bold: true,
    face: F.title,
    color: C.navy,
  });
  addText(s, n, "A larger and more informative presentation covering concept meaning, methods, use cases, optimization notes, and a practical VS Code example.", 104, 268, 640, 68, {
    fontSize: 20,
    color: C.muted,
  });
  card(s, n, "Presentation Scope", [
    "Lifecycle stages and methods",
    "Fragments and their syntax",
    "Pure component optimization",
    "Practical React example",
  ], 780, 130, 340, 226, C.blue, C.softBlue);
  card(s, n, "Learning Outcome", [
    "Understand when code runs",
    "Write cleaner JSX",
    "Know when to optimize rendering",
  ], 780, 386, 340, 154, C.green, C.softGreen);
  footer(s, n);
}

function slide2(p) {
  const n = 2;
  const s = p.slides.add();
  s.background.fill = C.bg;
  header(s, n, "Agenda", "Presentation Roadmap", "This deck explains each concept step by step and ends with code plus reference links.");
  card(s, n, "1. Lifecycle Overview", ["Meaning of lifecycle", "Main phases in React"], 72, 206, 344, 138, C.blue, C.softBlue);
  card(s, n, "2. Lifecycle Methods", ["Important methods in class components", "Modern hook-based view"], 468, 206, 344, 138, C.cyan, C.softCyan);
  card(s, n, "3. React Fragments", ["Purpose, syntax, and benefits", "Where fragments are useful"], 864, 206, 344, 138, C.green, C.softGreen);
  card(s, n, "4. Pure Components", ["How shallow comparison works", "React.PureComponent and memo"], 72, 386, 344, 138, C.amber, C.softAmber);
  card(s, n, "5. Comparison", ["How all three ideas differ", "When to use them together"], 468, 386, 344, 138, C.rose, C.softRose);
  card(s, n, "6. Example + References", ["VS Code style sample", "Shared video links included"], 864, 386, 344, 138, C.navy, C.panel);
  footer(s, n);
}

function slide3(p) {
  const n = 3;
  const s = p.slides.add();
  s.background.fill = C.bg;
  header(s, n, "Lifecycle", "Component Lifecycle Overview", "Lifecycle is the series of stages a component passes through during its existence in a React application.");
  card(s, n, "Mounting", [
    "Component is created and inserted into the DOM.",
    "Initial state is prepared and first render happens.",
    "A good time to start API calls or subscriptions.",
  ], 72, 210, 350, 262, C.blue, C.softBlue);
  card(s, n, "Updating", [
    "Runs when props or state values change.",
    "React recalculates the UI and updates the view.",
    "Useful for reacting to changed data or inputs.",
  ], 464, 210, 350, 262, C.green, C.softGreen);
  card(s, n, "Unmounting", [
    "Happens when a component is removed from the UI.",
    "Cleanup avoids memory leaks and extra listeners.",
    "Timers and subscriptions should be cleared here.",
  ], 856, 210, 352, 262, C.rose, C.softRose);
  addText(s, n, "Key idea: lifecycle knowledge helps you control side effects, rendering behavior, and resource cleanup.", 72, 520, 1030, 26, {
    fontSize: 19,
    bold: true,
    face: F.title,
    color: C.navy,
  });
  footer(s, n);
}

function slide4(p) {
  const n = 4;
  const s = p.slides.add();
  s.background.fill = C.bg;
  header(s, n, "Lifecycle Methods", "Important Lifecycle Methods and Modern Hook Mapping", "Older class components use explicit lifecycle methods, while modern React mostly uses hooks.");
  card(s, n, "Mounting Methods", [
    "constructor() initializes state and binds functions.",
    "render() returns JSX.",
    "componentDidMount() runs after first render.",
  ], 72, 204, 360, 248, C.blue, C.softBlue);
  card(s, n, "Updating Methods", [
    "shouldComponentUpdate() controls re-rendering.",
    "componentDidUpdate() runs after updates.",
    "getDerivedStateFromProps() updates state from props when needed.",
  ], 460, 204, 360, 248, C.green, C.softGreen);
  card(s, n, "Unmounting Method", [
    "componentWillUnmount() runs before removal.",
    "Used for cleanup of timers or subscriptions.",
    "Important in real apps with events or APIs.",
  ], 848, 204, 360, 248, C.rose, C.softRose);
  addRound(s, 72, 486, 1136, 126, C.panel, C.border, 1);
  addText(s, n, "Modern React mapping", 98, 508, 240, 20, {
    fontSize: 18,
    bold: true,
    face: F.title,
    color: C.navy,
  });
  bullets(s, n, [
    "useEffect commonly replaces componentDidMount, componentDidUpdate, and componentWillUnmount patterns.",
    "The cleanup function returned by useEffect works like unmount cleanup.",
    "Hooks are preferred in new React projects because they are simpler and more flexible.",
  ], 98, 540, 1030, 56, 17);
  footer(s, n);
}

function slide5(p) {
  const n = 5;
  const s = p.slides.add();
  s.background.fill = C.bg;
  header(s, n, "Fragments", "React Fragments and Clean JSX Structure", "Fragments let developers group children together without introducing an extra container element.");
  card(s, n, "Definition", [
    "A fragment is a wrapper with no extra DOM output.",
    "It allows multiple sibling elements to be returned together.",
    "It keeps JSX compact and readable.",
  ], 72, 208, 344, 252, C.blue, C.softBlue);
  card(s, n, "Syntax Choices", [
    "Short syntax: <> ... </>",
    "Full syntax: <React.Fragment> ... </React.Fragment>",
    "Use the full syntax when a key prop is needed.",
  ], 468, 208, 344, 252, C.green, C.softGreen);
  card(s, n, "Common Use Cases", [
    "Rendering table rows and cells.",
    "Returning several elements from a small component.",
    "Avoiding layout issues caused by extra wrapper divs.",
  ], 864, 208, 344, 252, C.amber, C.softAmber);
  addRound(s, 72, 492, 1136, 128, C.panel, C.border, 1);
  addText(s, n, "<>\n  <h2>Profile</h2>\n  <p>Clean UI without extra wrappers</p>\n</>", 98, 516, 320, 72, {
    fontSize: 18,
    face: F.mono,
    color: C.blue,
  });
  addText(s, n, "Benefit: fragments improve maintainability by keeping markup semantically cleaner and visually simpler.", 466, 534, 620, 34, {
    fontSize: 18,
    color: C.ink,
  });
  footer(s, n);
}

function slide6(p) {
  const n = 6;
  const s = p.slides.add();
  s.background.fill = C.bg;
  header(s, n, "Pure Components", "Pure Components and Rendering Optimization", "Pure components help performance by avoiding re-renders when values have not changed.");
  card(s, n, "Core Idea", [
    "Same props and state should give the same output.",
    "React performs shallow comparison on props and state.",
    "If no change is detected, render is skipped.",
  ], 72, 208, 344, 258, C.blue, C.softBlue);
  card(s, n, "Class-Based Approach", [
    "Use React.PureComponent in class components.",
    "It automatically provides shallow comparison behavior.",
    "It is useful in older class-heavy projects.",
  ], 468, 208, 344, 258, C.green, C.softGreen);
  card(s, n, "Function-Based Approach", [
    "Use React.memo for function components.",
    "It provides similar optimization for props.",
    "Useful for repeated UI elements and dashboards.",
  ], 864, 208, 344, 258, C.amber, C.softAmber);
  addRound(s, 72, 500, 1136, 112, C.softRose, C.border, 1);
  addText(s, n, "Important caution", 98, 520, 220, 20, {
    fontSize: 18,
    bold: true,
    face: F.title,
    color: C.rose,
  });
  bullets(s, n, [
    "Shallow comparison does not deeply inspect nested objects and arrays.",
    "Creating a new object each render can still trigger updates.",
  ], 98, 548, 1020, 38, 17, C.ink);
  footer(s, n);
}

function slide7(p) {
  const n = 7;
  const s = p.slides.add();
  s.background.fill = C.bg;
  header(s, n, "Comparison", "Lifecycle vs Fragments vs Pure Components", "These ideas are related to different parts of component design: behavior, structure, and performance.");
  addRound(s, 72, 194, 1136, 380, C.panel, C.border, 1);
  const xs = [72, 288, 582, 876];
  const ws = [216, 294, 294, 332];
  const heads = ["Concept", "Main Purpose", "Best Use", "Key Note"];
  for (let i = 0; i < 4; i += 1) {
    addShape(s, "rect", xs[i], 194, ws[i], 54, C.navy);
    addText(s, n, heads[i], xs[i] + 8, 212, ws[i] - 16, 22, {
      fontSize: 18,
      bold: true,
      face: F.title,
      color: C.white,
      align: "center",
    });
  }
  const rows = [
    ["Lifecycle", "Controls when logic runs in a component.", "Data fetching, updates, cleanup.", "Important for app reliability and side effects."],
    ["Fragments", "Improves JSX structure without extra nodes.", "Small reusable components, lists, tables.", "Best when wrapper divs are unnecessary."],
    ["Pure Components", "Optimizes rendering behavior.", "Repeated components and performance-sensitive screens.", "Works best with stable props and simple comparisons."],
  ];
  let top = 260;
  const fills = [C.softBlue, C.softGreen, C.softAmber];
  for (let r = 0; r < rows.length; r += 1) {
    addShape(s, "rect", 72, top, 1136, 92, fills[r], C.border, 1);
    let x = 72;
    for (let c = 0; c < 4; c += 1) {
      addText(s, n, rows[r][c], x + 12, top + 16, ws[c] - 24, 58, {
        fontSize: c === 0 ? 18 : 16,
        bold: c === 0,
        face: c === 0 ? F.title : F.body,
        color: C.ink,
      });
      x += ws[c];
    }
    top += 92;
  }
  addText(s, n, "Combined use: lifecycle manages behavior, fragments manage structure, and pure components manage rendering efficiency.", 72, 602, 1080, 26, {
    fontSize: 18,
    bold: true,
    face: F.title,
    color: C.navy,
  });
  footer(s, n);
}

function slide8(p) {
  const n = 8;
  const s = p.slides.add();
  s.background.fill = C.bg;
  header(s, n, "Code Example", "Detailed React Example in VS Code Style", "This example combines lifecycle logic through useEffect, fragment syntax, and optimization with memo.");
  addRound(s, 72, 194, 1136, 392, C.dark, C.dark, 0);
  addText(s, n, "UserCard.jsx", 98, 210, 180, 18, {
    fontSize: 14,
    face: F.mono,
    color: C.codeMuted,
  });
  const code = [
    "import React, { memo, useEffect } from \"react\";",
    "",
    "const UserCard = memo(({ name }) => {",
    "  useEffect(() => {",
    "    console.log(\"Component mounted or updated\");",
    "",
    "    return () => {",
    "      console.log(\"Component unmounted\");",
    "    };",
    "  }, [name]);",
    "",
    "  return (",
    "    <>",
    "      <h2>{name}</h2>",
    "      <p>Learning lifecycle, fragments and optimization</p>",
    "    </>",
    "  );",
    "});",
    "",
    "export default UserCard;",
  ].join("\n");
  addText(s, n, code, 98, 238, 610, 316, {
    fontSize: 14,
    face: F.mono,
    color: C.white,
  });
  card(s, n, "Explanation", [
    "useEffect handles side effects after render.",
    "Its cleanup function works during unmounting.",
    "Fragment returns multiple elements together.",
    "memo prevents unnecessary re-rendering if props do not change.",
  ], 754, 240, 404, 238, C.blue, C.panel);
  card(s, n, "Why this matters", [
    "This pattern is practical for cards, profiles, and reusable widgets.",
    "It mixes structure, behavior, and optimization in one simple example.",
  ], 754, 498, 404, 118, C.green, C.softGreen);
  footer(s, n);
}

function slide9(p) {
  const n = 9;
  const s = p.slides.add();
  s.background.fill = C.bg;
  header(s, n, "References", "Video References and Final Notes", "The requested video links are included below as topic references for this deck.");
  addRound(s, 72, 190, 1136, 424, C.panel, C.border, 1);
  addText(s, n, "Shared YouTube Links", 98, 216, 240, 22, {
    fontSize: 22,
    bold: true,
    face: F.title,
    color: C.navy,
  });
  bullets(s, n, [
    "https://youtu.be/YCRuTT31qR0",
    "https://youtu.be/KDXZibVdiEI",
    "https://youtu.be/DyPkojd1fas",
    "https://youtu.be/bHdh1T0-US4",
  ], 98, 258, 520, 170, 18);
  addText(s, n, "Final Learning Points", 716, 216, 260, 22, {
    fontSize: 22,
    bold: true,
    face: F.title,
    color: C.navy,
  });
  bullets(s, n, [
    "Understand component lifecycle to manage execution timing.",
    "Use fragments for cleaner JSX and fewer wrapper nodes.",
    "Use PureComponent or memo only when optimization is actually helpful.",
    "Combine all three ideas to write cleaner and smarter React components.",
  ], 716, 258, 410, 180, 18);
  addText(s, n, "This larger deck was designed to be more informative than the earlier short version while still staying neat and classroom-friendly.", 98, 506, 1010, 30, {
    fontSize: 18,
    color: C.muted,
  });
  footer(s, n);
}

async function exportPreviews(presentation) {
  let i = 1;
  for (const slide of presentation.slides.items) {
    const png = await presentation.export({ slide, format: "png", scale: 1 });
    const bytes = Buffer.from(await png.arrayBuffer());
    await fs.writeFile(path.join(PREVIEW_DIR, `slide-${String(i).padStart(2, "0")}.png`), bytes);
    i += 1;
  }
}

async function main() {
  await ensureDirs();
  const p = Presentation.create({ slideSize: { width: W, height: H } });
  slide1(p);
  slide2(p);
  slide3(p);
  slide4(p);
  slide5(p);
  slide6(p);
  slide7(p);
  slide8(p);
  slide9(p);
  await exportPreviews(p);
  const pptx = await PresentationFile.exportPptx(p);
  await pptx.save(OUTPUT_PATH);
  await fs.writeFile(INSPECT_PATH, inspect.map((x) => JSON.stringify(x)).join("\n"), "utf8");
}

await main();
