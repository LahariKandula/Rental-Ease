from docx import Document
from docx.oxml import OxmlElement
from docx.text.paragraph import Paragraph


SOURCE_PATH = r"C:\Users\HP\Desktop\SPECIALIZED -CSE_CDV- CSE7302_INTERNSHIP REPORT TEMPLATE.docx"
OUTPUT_PATH = r"C:\Users\HP\Desktop\Kondeti Jaswanth Sai Internship Report - Detailed.docx"

NAME = "Kondeti Jaswanth Sai"
ROLL_NO = "20221CSE0129"
COMPANY = "Wimate Technologies"
ROLE = "Front End Developer Intern"
START_DATE = "19 January 2026"
END_DATE = "19 May 2026"
TITLE = "RESPONSIVE FRONT END DEVELOPMENT FOR MODERN WEB APPLICATIONS"
SHORT_TITLE = "Responsive Front End Development for Modern Web Applications"
DEGREE = "COMPUTER SCIENCE AND ENGINEERING"


def set_paragraph_text(paragraph, text):
    paragraph.text = text


def insert_paragraph_after(paragraph, text=""):
    new_p = OxmlElement("w:p")
    paragraph._p.addnext(new_p)
    new_para = Paragraph(new_p, paragraph._parent)
    if text:
        new_para.add_run(text)
    return new_para


def fill_table(table, rows):
    while len(table.rows) < len(rows):
        table.add_row()
    for r_index, row_values in enumerate(rows):
        row = table.rows[r_index]
        for c_index, value in enumerate(row_values):
            row.cells[c_index].text = value
    for r_index in range(len(rows), len(table.rows)):
        for cell in table.rows[r_index].cells:
            cell.text = ""


def add_paragraphs_after_index(doc, index, paragraphs):
    anchor = doc.paragraphs[index]
    current = anchor
    for text in paragraphs:
        current = insert_paragraph_after(current, text)


def replace_core_paragraphs(doc):
    updates = {
        5: TITLE,
        10: f"{NAME} - {ROLL_NO}",
        19: DEGREE,
        28: "May - 2026",
        35: (
            f'Certified that this report "{TITLE}" is a Bonafide work of {NAME} '
            f'({ROLL_NO}), who has successfully carried out the internship work at '
            f"{COMPANY} as a {ROLE} from {START_DATE} to {END_DATE} and submitted "
            "the report for partial fulfilment of the requirements for the award of "
            f"the degree of BACHELOR OF TECHNOLOGY in {DEGREE} during 2025-2026."
        ),
        47: (
            f"I am a student of final year B. Tech in {DEGREE}, at Presidency "
            f"University, Bengaluru, named {NAME}, hereby declare that the internship "
            f'work titled "{SHORT_TITLE}" carried out at {COMPANY} as a {ROLE} from '
            f"{START_DATE} to {END_DATE} has been independently completed by me and "
            "submitted in partial fulfillment for the award of the degree of B. Tech "
            f"in {DEGREE} during the academic year of 2025-2026. Further, the matter "
            "embodied in this internship report has not been submitted previously by "
            "anybody for the award of any Degree or Diploma to any other institution."
        ),
        52: f"{NAME}            {ROLL_NO}",
        58: "DATE:   19 - May 2026",
        60: f"Company              : {COMPANY}",
        61: f"Intern Name          : {NAME}",
        62: f"Roll Number          : {ROLL_NO}",
        63: f"Role                 : {ROLE}",
        64: f"Internship Duration  : {START_DATE} to {END_DATE}",
        65: (
            f"This report documents the front end development work carried out during "
            f"the internship at {COMPANY}, with focus on responsive interfaces, reusable "
            "components, performance-conscious implementation, and user-friendly web experiences."
        ),
        74: (
            "For completing this internship work, I have received support and guidance "
            "from many people to whom I express my sincere gratitude. I thank the "
            "management of Presidency University for encouraging practical industry exposure "
            "as part of the academic curriculum and for providing an environment where "
            "classroom concepts could be connected to real software development practice."
        ),
        75: (
            "I would like to sincerely thank my internal guide Dr. Boorugu Chandrashekar, "
            "Presidency School of Computer Science and Engineering, Presidency University, "
            "for his guidance, encouragement, review support, and continuous motivation "
            "throughout the internship period and report preparation."
        ),
        76: (
            f"I also extend my thanks to the mentors and development team at {COMPANY} "
            "for providing an opportunity to work on practical front end tasks, understand "
            "industry expectations, receive feedback on implementation quality, and improve "
            "my professional communication and development discipline."
        ),
        77: (
            "I am thankful to the Head of the Department, the Dean, and the faculty of "
            "the Presidency School of Computer Science and Engineering for creating a "
            "strong academic environment that supported this internship journey and encouraged "
            "technical learning beyond textbook boundaries."
        ),
        78: (
            "I express gratitude to the internship coordinators for facilitating the "
            "internship process, monitoring progress, and offering timely assistance during "
            "the various academic and submission stages."
        ),
        79: (
            "I am also grateful to my friends, classmates, and family members whose "
            "encouragement, patience, and motivation helped me complete the internship "
            "activities and the documentation of this report."
        ),
        81: NAME,
        86: (
            f"This internship report presents the work carried out at {COMPANY} as a "
            f"{ROLE}. The internship focused on designing and developing responsive, "
            "maintainable, and user-friendly web interfaces using modern front end "
            "development practices. The work included understanding requirements, building "
            "reusable components, improving layouts for multiple screen sizes, integrating "
            "dynamic data, handling form interactions, and refining user experience through "
            "continuous testing and revision."
        ),
        88: (
            "The internship activities were organized in a structured manner that included "
            "requirement analysis, interface breakdown, component development, styling, "
            "state handling, validation, debugging, review cycles, and deployment-oriented "
            "verification. Special emphasis was placed on clean layout structure, responsive "
            "design, consistency in visual language, maintainable code organization, and "
            "clear user interaction patterns. This process demonstrated that front end "
            "development contributes directly to product quality, user engagement, and "
            "the overall credibility of digital systems."
        ),
        90: (
            "The outcome of the internship was a much stronger understanding of modern "
            "web development, component-based design, browser behavior, API-integrated UI "
            "flows, debugging strategy, and team-based software execution. The internship "
            "improved both technical and professional skills and highlighted the importance "
            "of building interfaces that are maintainable, accessible, consistent, and "
            "aligned with practical product expectations."
        ),
        103: "LIST OF FIGURES",
        134: "LIST OF TABLES",
        149: "ABBREVIATIONS",
        162: "INTRODUCTION",
        164: "1.1 Background",
        168: "1.2 Statistics",
        173: "1.3 Prior Existing Technologies",
        177: "1.4 Proposed Approach",
        181: "Proposed Approach",
        188: "1.5 Objectives",
        201: "1.6 Sustainable Development Goals (SDGs)",
        207: "Overview of Project Report",
        218: "LITERATURE SURVEY",
        219: "2.1 Literature Review",
        254: "METHODOLOGY",
        321: "PROJECT MANAGEMENT",
        356: "ANALYSIS AND DESIGN",
        518: "HARDWARE, SOFTWARE AND SIMULATION",
        576: "EVALUATION AND RESULTS",
        628: "SOCIAL, LEGAL, ETHICAL, SUSTAINABILITY AND SAFETY ASPECTS",
        650: "CONCLUSION",
        694: "REFERENCES",
        717: "APPENDIX – A",
    }
    for index, text in updates.items():
        if index < len(doc.paragraphs):
            set_paragraph_text(doc.paragraphs[index], text)


def build_long_content():
    return {
        164: [
            "The growth of digital platforms has made front end engineering one of the most visible and influential areas of software development. For every digital product, the user interface is the point at which technical capability becomes actual user experience. Even when backend systems are powerful, a poorly designed interface can create confusion, reduce trust, and weaken adoption. This makes front end development a critical layer that connects business goals, technical implementation, and user satisfaction.",
            f"The internship at {COMPANY} created an opportunity to observe how this principle works in practice. Instead of treating front end development as only a visual task, the work environment reflected that interface engineering involves requirement understanding, layout planning, interaction logic, validation, error handling, responsiveness, and collaborative iteration. During the internship, each feature had to satisfy both functional expectations and presentation standards, reinforcing that modern front end work is multidisciplinary in nature.",
            "Another important realization was that front end systems influence perception as much as they influence operation. Loading states, empty states, form responses, button hierarchy, typography consistency, and spacing discipline all contribute to whether a system appears reliable. Because users judge applications quickly, even small design or behavior flaws can affect confidence. Therefore, the front end layer was approached as an engineered product surface rather than a decorative addition.",
            "The internship also helped connect academic concepts to industrial workflows. Topics learned in software engineering, human-computer interaction, web technologies, and software testing became directly relevant when converting design expectations into maintainable UI modules. This strengthened the understanding that structured engineering methods are just as necessary in front end work as in backend or infrastructure-heavy domains.",
        ],
        168: [
            "The importance of front end development can be understood from current patterns of digital usage. A significant portion of users access services through browsers and mobile devices, often across a wide variety of screen sizes, browser versions, and network conditions. As a result, interfaces are expected to remain responsive, readable, and interactive under many practical constraints. This expectation increases the importance of layout adaptability and efficient rendering.",
            "Organizations also depend on front end quality for business outcomes. A confusing checkout screen, inconsistent dashboard, inaccessible form, or poorly structured navigation can directly affect conversion rates, support costs, and customer retention. This means that interface quality has measurable operational value. A well-developed front end improves discoverability of features, reduces user mistakes, and supports smoother workflows for different user groups.",
            "From a development perspective, the scale of front end work has expanded significantly. Earlier web pages often relied on simple static structures, whereas modern applications are interactive systems with state handling, reusable components, asynchronous data, conditional rendering, and cross-platform behavior expectations. This evolution requires developers to think in terms of architecture, testing, and long-term maintainability rather than isolated page design.",
            "During the internship period, these realities became clear while working on layouts, components, and interactive flows. The tasks demonstrated that responsive behavior, validation logic, API-driven content, and consistent styling are no longer optional enhancements. They are central quality requirements for any serious web product.",
        ],
        173: [
            "Prior existing technologies in front end development begin with the foundational web stack of HTML, CSS, and JavaScript. HTML provides the semantic structure of pages, CSS controls presentation and layout behavior, and JavaScript enables dynamic interaction. Together, these technologies form the basis of almost all web interfaces and remain essential regardless of the frameworks used above them.",
            "Over time, front end development expanded through the adoption of libraries and frameworks such as React, Angular, and Vue, along with utility and component systems such as Bootstrap and Tailwind CSS. These tools improved development speed and scalability by supporting modular design, code reuse, and faster styling workflows. However, they also introduced the need for stronger project organization and deeper understanding of state flow and component lifecycle.",
            "In professional settings, front end development is also supported by version control systems, package managers, bundlers, browser developer tools, UI libraries, testing utilities, and API integration patterns. These technologies help teams manage collaboration, deployment readiness, debugging, performance tuning, and long-term maintainability. The internship made it clear that using these tools effectively requires disciplined engineering decisions rather than mechanical adoption.",
            "A key limitation of many older or ad hoc approaches is inconsistency. Pages may be built quickly, but without shared patterns and reusable structures, the system becomes difficult to scale. Repeated styles, duplicated logic, and weak responsive planning often lead to maintenance issues. This is one of the reasons structured front end methodology is important in practical projects.",
        ],
        177: [
            f"The internship work at {COMPANY} followed a structured front end development approach focused on transforming requirements into usable and maintainable interfaces. The approach combined requirement analysis, layout planning, component design, responsive implementation, validation, testing, and iterative refinement. This helped ensure that the final work was not only visually acceptable but also functionally dependable.",
            "Instead of treating implementation as a one-step coding activity, the work was divided into connected phases. First, the expected screen behavior and user flow were understood. Next, the pages were translated into layout structure and smaller reusable modules. After that, styling and interaction logic were implemented in a controlled way. Finally, testing and review were used to identify corrections and improvements. This method created clarity and reduced rework.",
            "An important element of the proposed approach was component reuse. Rather than building every page independently, common UI units such as headers, buttons, form inputs, cards, tables, and feedback elements were treated as reusable building blocks. This improved consistency, saved development time, and made future enhancement easier.",
            "Another important element was responsiveness. The proposed approach assumed from the beginning that pages must support multiple viewport sizes and practical user behaviors. Therefore, spacing, grid structure, text hierarchy, and interaction layout were considered from a multi-device perspective rather than being adjusted only at the end.",
        ],
        181: [
            "The proposed solution can be described as a front end workflow that begins with requirement capture and ends with validated user interaction. It includes the following major stages: requirement understanding, UI decomposition, reusable component creation, responsive styling, behavior implementation, data integration, validation, and review-based refinement.",
            "In this workflow, requirement understanding is not limited to reading tasks. It also includes identifying user goals, expected content hierarchy, interaction points, and potential edge cases. UI decomposition converts high-level needs into smaller modules such as forms, navigation areas, information panels, and action elements. Component creation then transforms these into reusable units with clearly defined responsibilities.",
            "Responsive styling ensures that the same design can adapt across devices without breaking readability or usability. Behavior implementation includes handling events, validation, and conditional rendering. Data integration covers communication between the interface and supporting backend services or mock data sources. Finally, review and testing ensure that the resulting interface behaves reliably and communicates clearly with users.",
        ],
        188: [
            "The project objectives were designed to cover technical, usability, and professional learning dimensions of the internship. Each objective supported the larger goal of understanding how modern front end systems are built and improved in a practical work environment.",
            "i. User Interface Design: To design and implement interfaces that are clean, readable, and visually consistent so that users can complete their tasks comfortably across different devices and display contexts.",
            "ii. Component Reusability: To build the interface using reusable modules so that repeated elements can be maintained centrally, reducing duplication and enabling future feature extension with lower effort.",
            "iii. Functional Interaction: To implement useful interface behavior such as validation, navigation, state-driven rendering, and data-linked UI responses so that the interface is not only attractive but operationally meaningful.",
            "iv. Quality and Reliability: To ensure that the developed screens satisfy expectations of responsiveness, accessibility, structural clarity, and browser-level usability through systematic testing and refinement.",
            "v. Professional Development: To gain industry-oriented experience in requirement interpretation, communication, debugging, revision cycles, and disciplined documentation within an internship setting.",
        ],
        201: [
            "This internship aligns with Sustainable Development Goal 9 because digital products depend on reliable software infrastructure and user-centered interface systems. Front end engineering directly contributes to innovation by making digital systems accessible, understandable, and usable for wider groups of users.",
            "It also aligns with Sustainable Development Goal 8 because internships build employable skills and improve readiness for professional work. By gaining practical experience in web interface development, the internship supports skill development that is relevant to technology-driven employment environments.",
            "A strong front end also contributes indirectly to inclusion. When interfaces are responsive, readable, and easier to use, digital services become more accessible to people working on different devices and with different levels of technical familiarity. Therefore, interface quality is not only a product issue but also a digital access issue.",
        ],
        207: [
            "This report has been structured into multiple chapters to present the internship in a complete and organized manner. Chapter 1 introduces the context, motivation, and objectives of the internship. Chapter 2 presents a literature-based understanding of front end development concepts and related practices. Chapter 3 explains the methodology used to carry out the internship work in a structured manner.",
            "Chapter 4 discusses project planning, implementation scheduling, and risk analysis relevant to the internship period. Chapter 5 provides detailed discussion of the analysis and design aspects, including requirements, domain model, communication flow, functional view, and operational perspective. Chapter 6 describes the hardware and software environment, representative code concepts, and simulation approach.",
            "Chapter 7 focuses on testing, evaluation, results, and analytical observations from the internship work. Chapter 8 examines broader social, legal, ethical, sustainability, and safety considerations associated with front end systems. Chapter 9 concludes the report by summarizing learning outcomes, technical takeaways, professional development, and future scope. Additional supporting material is included in the appendix section.",
        ],
        219: [
            "The literature survey for this internship is organized around themes that are directly relevant to practical front end development. Instead of focusing on one single library or framework, the survey examines foundational and applied ideas that influence the development of user-facing systems: responsive design, core web technologies, reusable component architectures, usability principles, accessibility, performance, API integration, collaboration, and testing. Together, these themes explain why front end work must be approached systematically.",
        ],
        220: [
            "Responsive web design is one of the most important foundations of modern front end systems. It addresses the reality that users access applications from devices with different widths, input behaviors, and viewing conditions. The concept encourages layouts that can reorganize, resize, and reprioritize content rather than remaining fixed. In practice, this improves usability, readability, and platform reach.",
            "From the internship perspective, responsive design was not only a styling technique but a design philosophy. It influenced how content blocks were grouped, how navigation was displayed, how spacing was managed, and how text hierarchy was preserved when space became limited. A responsive interface reduces the need for separate device-specific implementations and promotes a more consistent product identity.",
        ],
        224: [
            "The foundational stack of HTML, CSS, and JavaScript remains central even in projects that use advanced frameworks. HTML contributes semantic meaning and structural accessibility, CSS defines layout and visual hierarchy, and JavaScript enables dynamic interaction and client-side behavior. A strong command of these basics improves debugging ability and helps developers reason more clearly about how frameworks generate UI behavior.",
            "During the internship, this foundation became especially important when interpreting layout issues, spacing behavior, rendering order, and form interactions. Although high-level abstractions may accelerate development, the ability to understand the underlying markup and browser interpretation remains a practical advantage.",
        ],
        227: [
            "Component-based development is widely used in modern front end systems because it allows interfaces to be divided into smaller, reusable pieces. Each component can manage a limited responsibility such as displaying a card, capturing a field, or presenting a modal. This encourages maintainability, makes debugging easier, and supports consistency across multiple pages.",
            "However, component-based systems also require thoughtful architecture. If components are too large, they become difficult to reuse. If they are too small, the structure becomes fragmented and harder to manage. The internship experience reinforced that useful component design depends on clear responsibility boundaries and predictable data flow.",
        ],
        230: [
            "Literature and practical design guidance on UI and UX principles emphasize that functionality alone does not guarantee a good interface. Users need clarity, consistency, visual hierarchy, meaningful feedback, and reduced cognitive load. The interface should communicate what actions are possible, what information matters most, and what will happen when users interact with controls.",
            "These principles directly influenced internship thinking around alignment, spacing, headings, form arrangement, and error messaging. A technically correct page can still be ineffective if it causes hesitation or confusion. Therefore, interface design decisions must support comprehension, not just implementation completeness.",
        ],
        233: [
            "Performance optimization in front end systems is important because user patience is limited and interface delay can damage trust. Efficient rendering, reduction of unnecessary network requests, optimized asset loading, and careful state updates all contribute to smoother experiences. Even when the product logic is correct, sluggish behavior can make the application feel unreliable.",
            "The literature on performance suggests that optimization should begin during development rather than after completion. Practical awareness of component re-rendering, asset size, and render-blocking patterns helps maintain responsiveness. This insight is valuable in internships because early habits often shape future development quality.",
        ],
        236: [
            "Accessibility literature emphasizes that good interfaces should be usable by a wider range of people, including users who rely on keyboard navigation, semantic labeling, and clear contrast. Accessibility is not a separate add-on but a quality lens through which interface design should be reviewed.",
            "In practical work, accessibility also improves general usability. When labels are clear, structures are semantic, and interactions are predictable, many users benefit even if they do not use assistive technologies. The internship therefore reinforced accessibility as both a social responsibility and a practical design standard.",
        ],
        239: [
            "API integration is an important part of modern front end systems because many interfaces are data-driven rather than static. The front end must request, receive, validate, and present data in a way that remains understandable to the user. This requires state handling, loading management, empty state messaging, and error feedback.",
            "The literature around client-server interaction highlights that interface quality depends on how well uncertainty is communicated. A good front end does not simply wait silently for data or fail without explanation. It guides the user by showing progress, outcomes, and next possible actions.",
        ],
        242: [
            "Version control and collaborative workflows are important because front end systems are rarely built in isolation. Multiple developers may modify the same components, styling systems, routes, or shared utilities. Structured collaboration through Git and review processes reduces conflict, preserves history, and supports accountability.",
            "For internship learning, this is valuable because technical ability alone is not enough. Professional development also includes the ability to make understandable changes, document intent, and work within a team process that values clarity and maintainability.",
        ],
        245: [
            "Design systems and reusable style patterns are increasingly important in modern products. They provide repeatable guidance for spacing, typography, color usage, component states, and interaction consistency. Without such systems, products often become visually fragmented as new screens are added by different contributors.",
            "The idea of front end reuse was reflected during the internship through shared UI patterns and repeated design decisions. This reduces not only development effort but also user confusion, because consistency helps users transfer understanding from one screen to another.",
        ],
        248: [
            "Testing and browser compatibility are essential in front end systems because visual and behavioral issues may appear only under certain conditions. Layouts can break on smaller screens, interactions can fail under invalid input, and rendering may differ across browsers. Literature on testing therefore emphasizes scenario-based verification rather than assuming correctness from visual inspection alone.",
            "The internship demonstrated that even simple components need practical testing. Buttons, validations, alignment, messaging, and responsive transitions must be checked in realistic flows. This transforms front end development into a disciplined engineering task rather than a one-time visual activity.",
        ],
        255: [
            "To carry out this internship work in a systematic way, the V-Model was selected as the guiding methodology. The V-Model is useful because it links development stages with corresponding validation stages, making it suitable for quality-conscious software execution. Although often discussed in broader software engineering contexts, it also applies effectively to front end work when interfaces are built through structured planning and review.",
            "The use of the V-Model supported a disciplined connection between requirement understanding, design planning, module implementation, and testing. This was especially helpful in front end work because interface errors may emerge not only from logic problems but also from layout inconsistencies, interaction mistakes, or weak responsiveness. Associating each phase with verification reduced the likelihood of hidden defects passing into the final output.",
            "Another advantage of this methodology is traceability. When requirements are clear and each implementation step maps to a later testing step, it becomes easier to explain why a specific interface element exists and how its behavior was validated. This improves not only quality but also documentation clarity.",
        ],
        260: [
            "The V-Model can be visualized as two connected sides. The left side includes requirement analysis, system design, functional design, and module design. The right side includes unit testing, integration testing, system testing, and acceptance-oriented validation. The logic behind this model is that no development phase should remain unverified.",
            "In the context of this internship, requirement analysis corresponded to understanding page needs, user flows, and design expectations. System design corresponded to planning the overall interface structure and navigation flow. Functional design addressed how specific UI sections should behave, and module design defined smaller reusable front end elements.",
            "On the validation side, unit testing focused on smaller UI modules, integration testing verified interaction across components and data exchange, and system testing reviewed the full page flow and responsive behavior. Final validation ensured that the delivered work satisfied the intended internship goals and reflected practical usability.",
        ],
        270: [
            "The mapping of internship activities to the V-Model created a practical engineering workflow. This section explains how each stage of development corresponded to a front end activity and how its quality was later checked through the associated test phase.",
        ],
        271: [
            "Requirement analysis involved identifying what the page or feature was expected to do from the user perspective. This included understanding navigation intent, content priority, expected interactions, validation needs, and visual constraints. In several cases, even a small front end task required careful interpretation so that the implemented screen aligned with both usability expectations and practical business purpose.",
            "This stage also included identifying non-functional needs such as responsiveness, clarity of messaging, and consistency with existing patterns. Documenting these expectations mentally or structurally before coding made development more focused and reduced unnecessary redesign later.",
        ],
        278: [
            "System design translated the understood requirements into a top-level UI plan. Here the major pages, sections, flows, and reusable structures were identified. This stage did not yet focus on small implementation details but instead on how the interface should be organized as a coherent product surface.",
            "A good system design in front end work includes content grouping, route or section boundaries, consistent interaction zones, and common style behaviors. This planning phase helped prevent fragmented development and encouraged a cleaner page architecture.",
        ],
        285: [
            "Functional design addressed the behavior of interface elements. At this stage, the goal was to define how forms should react, how state changes should appear, what feedback messages should be shown, and how content should be updated based on user action or incoming data.",
            "This phase is especially important in front end work because visual structure alone does not define the user experience. Functional clarity ensures that users understand what the system expects, what has happened, and what can be done next.",
        ],
        292: [
            "Module design broke the interface into manageable and reusable units. Typical examples included navigation bars, input fields, buttons, cards, modal windows, content sections, and feedback containers. This modular perspective improved maintainability because updates could be localized instead of repeated across many files or pages.",
            "The internship experience reinforced that good module design is one of the strongest indicators of front end maturity. Reusability, naming clarity, predictable props or inputs, and separation of responsibilities all contribute to cleaner systems.",
        ],
        300: [
            "Unit testing in the front end context refers to validating individual modules or isolated interface behavior. This can include checking whether a component renders expected content, whether input rules are enforced, whether a button triggers the correct action, or whether conditional states are displayed correctly.",
            "Even when testing is partly manual in internship settings, the principle remains valuable: smaller parts should be validated before full integration. This saves time and reduces the complexity of later debugging.",
        ],
        306: [
            "Integration testing verified whether individually correct modules continued to work properly when combined. For front end systems, this includes checking data flow between components, navigation continuity, validation feedback propagation, and UI updates after actions such as submission or selection.",
            "This stage was important because many interface issues appear only when modules interact. A field may validate correctly by itself but still behave poorly when connected to a larger form workflow. Integration testing helped identify such issues.",
        ],
        311: [
            "System testing reviewed the full application or feature flow from the user point of view. At this stage, the concern shifted from isolated correctness to overall usability and reliability. The major questions included whether the user could complete tasks smoothly, whether the screen remained stable across device sizes, and whether the interface communicated status clearly.",
            "This stage also helped assess whether the visual and behavioral quality matched practical expectations rather than only technical assumptions.",
        ],
        316: [
            "Validation and verification formed the final quality gate. Verification checked whether the implementation was built according to the planned specifications, while validation considered whether the result truly addressed the intended need. In front end work, both are necessary because a screen can be coded exactly as planned and still fail to serve users effectively.",
            "This final step strengthened the habit of reviewing interface quality from both engineering and user perspectives.",
        ],
        323: [
            f"Project planning for the internship at {COMPANY} involved organizing tasks into manageable weekly objectives between {START_DATE} and {END_DATE}. Because the internship was time-bound, careful sequencing was important. Activities were divided into requirement study, technology familiarization, interface design interpretation, implementation, debugging, testing, feedback incorporation, and documentation.",
            "Planning was valuable for two reasons. First, it helped maintain continuity between technical work and report preparation. Second, it allowed learning tasks and execution tasks to coexist without reducing output quality. For example, understanding a framework concept and applying it to a screen often had to happen within the same stage of work.",
            "A planning mindset also improved discipline. Instead of approaching tasks in an unstructured way, each week could be aligned with expected outcomes such as module completion, validation improvement, responsiveness fixes, or documentation updates. This made progress measurable and more professionally aligned.",
        ],
        328: [
            "Project implementation was carried out according to the planned schedule and evolved through practical iteration. The initial focus was on understanding the scope of front end tasks and the expected interface behavior. Once clarity improved, the implementation proceeded through layout creation, component structuring, styling, event handling, data-related behavior, and validation.",
            "Implementation also involved continuous adjustment. Front end work rarely finishes in a single draft because small changes in spacing, component behavior, or content hierarchy can significantly affect usability. Therefore, coding and refinement happened in repeated cycles. This reflects real development environments where quality emerges through feedback and correction.",
            "The internship also showed that implementation quality depends on code organization. Maintaining readable structure, reducing duplication, and using predictable component patterns saved time during later fixes and improved confidence in extending the interface.",
        ],
        331: [
            "Risk analysis was important because front end projects are influenced by both technical and non-technical factors. From a technical side, there are risks related to browser compatibility, layout instability, dependency issues, delayed data responses, and unclear design requirements. From an organizational side, there may be changing expectations, limited time, and evolving priorities.",
            "Political and legal factors matter when interfaces handle user information or present regulated content. Economic factors affect tool selection, hosting practicality, and resource availability. Social factors influence acceptance, because users quickly judge whether a product appears professional and trustworthy. Technological factors include framework constraints, rendering performance, and integration dependencies. Environmental considerations relate to efficient use of digital resources and maintainable systems that reduce unnecessary rework.",
            "By identifying these risks early, the internship work could prioritize practices such as modular coding, validation, careful review, and documentation. Risk-aware implementation improves both technical outcomes and professional decision-making.",
        ],
        357: [
            "Requirement analysis was one of the most important phases in the internship because it established the quality direction of the entire interface. Before implementation, it was necessary to determine what the screen must communicate, how the user would move through it, what inputs were expected, which feedback states were necessary, and which behaviors were likely to create confusion if not handled clearly.",
            "This analysis included both functional and non-functional requirements. Functional requirements covered actions like navigation, input collection, validation, and content display. Non-functional requirements covered responsiveness, readability, consistency, performance-conscious structure, and maintainability. The internship reinforced that overlooking non-functional requirements is a common source of front end quality problems.",
            "Documenting these requirements through thought process and structured planning reduced ambiguity. It also made later testing more meaningful because success could be judged against clearly identified expectations rather than vague impressions.",
        ],
        361: [
            "The block diagram of the front end workflow represents the major stages through which a user-facing system operates. These stages generally include the user layer, page structure, reusable component layer, interaction logic, state handling, API communication, and final feedback or output rendering. Such a diagram is useful because it reveals how interface concerns are distributed rather than treating the front end as a single monolithic unit.",
            "From a design perspective, the block diagram also clarifies responsibility boundaries. It shows that layout, logic, and communication are interconnected but not identical. This conceptual separation supports cleaner implementation and easier debugging.",
        ],
        365: [
            "The system flow chart captures how the interface responds over time as a user interacts with it. A typical flow begins when the user opens the page, reviews visible content, performs an action, triggers validation or data logic, and then receives an updated state or response message. This flow perspective is especially useful for identifying where users may experience uncertainty or interruption.",
            "During the internship, thinking in terms of flow helped ensure that interfaces were not only visually correct but also operationally clear. A smooth sequence from page load to action completion is a major indicator of front end usability.",
        ],
        370: [
            "Standards were necessary to maintain consistency across development tasks and to avoid quality variation between different parts of the interface. In front end work, standards reduce confusion and support collaboration because they define how components should be structured, how styles should be applied, how naming should be handled, and how user feedback should appear.",
            "Without standards, interfaces can become visually inconsistent and technically harder to maintain. The internship therefore treated standards as quality enablers rather than formal overhead.",
        ],
        373: [
            "Coding and UI standards included semantic structuring of content, consistent spacing, readable class and variable naming, and predictable arrangement of interactive controls. These practices help future developers understand the code and help users understand the product. They also reduce debugging time by making patterns easier to recognize.",
            "Another important standard was alignment between design intent and implementation consistency. Repeated elements such as buttons, form sections, and content cards were expected to behave and appear similarly unless there was a clear reason to differ.",
        ],
        379: [
            "Standards of coding and development focused on modularity, readability, reuse, and disciplined modification. Instead of writing large, difficult-to-maintain code blocks, the preferred approach was to organize logic into understandable units. This improves both quality and team communication.",
            "Version control discipline and careful change management were also part of the development standards. Good code is not only about correctness but also about making future updates safe and comprehensible.",
        ],
        387: [
            "Usability and accessibility standards ensured that the interface remained understandable to a wide range of users. This included attention to label clarity, input grouping, interaction feedback, hierarchy of headings, and visual contrast. Accessibility-oriented thinking encourages developers to ask whether the system is actually operable and understandable under realistic conditions.",
            "The internship confirmed that these standards benefit all users, not only users with specific accessibility needs. Clarity is a universal quality factor.",
        ],
        395: [
            "System design standards emphasized logical separation between layout, behavior, and communication. Front end code becomes easier to maintain when the rendered structure is understandable, the behavior layer is predictable, and shared styles are consistently applied. This also helps the product evolve without repeated large-scale rewrites.",
            "Design standards further encouraged the use of diagrams and model-based thinking. Even when the implementation is code-centered, conceptual diagrams help explain the system to reviewers and future maintainers.",
        ],
        403: [
            "Security and privacy standards in front end work include validating inputs, preventing careless exposure of sensitive information, and ensuring that users are guided safely through actions that may affect data. Although deeper security logic often resides on the backend, the interface plays an important role in reducing user error and communicating trustworthy behavior.",
            "For example, front end systems should avoid ambiguous actions, unclear permissions, misleading buttons, or careless handling of entered values. These practices improve both safety and professionalism.",
        ],
        411: [
            "The domain model provides a conceptual view of the key entities that shape the front end system. It identifies who interacts with the system, what structures are displayed, how data is captured, and how responses are communicated back to the user. A good domain model simplifies understanding before implementation details become dominant.",
            "In this internship context, the domain model is particularly useful because front end systems combine static structure and dynamic behavior. Identifying the major entities allows the interface to be reasoned about in a more systematic way.",
        ],
        415: [
            "The main entities in the front end system include the user, page, component, form data, API service, response data, and feedback message. Each of these entities contributes to the visible and behavioral outcome of the application. The user initiates actions, pages group related interface areas, components provide reusable building blocks, form data captures intent, API services connect the interface with backend information, response data updates content, and feedback messages guide user understanding.",
            "Thinking in terms of entities also helps decide where responsibilities should reside. This supports cleaner code and stronger reusability.",
        ],
        425: [
            "The relationships between these entities reveal how the front end behaves as a system. The user interacts with pages, pages are composed of components, components capture form data and trigger communication, API services return response data, and the interface converts outcomes into feedback. This chain is central to user-facing applications.",
            "By modeling these relationships clearly, developers can design interfaces that are easier to test and reason about. It becomes simpler to identify where errors originate and where improvements should be applied.",
        ],
        436: [
            "The domain model follows a layered and modular front end view. User actions occur at the surface, components handle localized responsibilities, and communication or state layers support dynamic behavior. This layered understanding prevents front end code from collapsing into mixed concerns where layout, logic, and data handling are intertwined.",
            "A scalable system benefits from this conceptual separation because each layer can evolve with less disruption to the others.",
        ],
        440: [
            "The domain model provides several benefits. It improves clarity of system structure, supports early design decisions, helps identify dependencies, and enables modular planning. It is especially useful for academic reports because it translates implementation practice into a formal conceptual representation.",
        ],
        446: [
            "Like any model, the domain model has limitations. It cannot fully express visual nuance, runtime performance behavior, or all edge cases of state transition. It is also a simplified representation that may require revision when new features or workflows are introduced. Nevertheless, it remains useful as a high-level design aid.",
        ],
        451: [
            "The communication model describes how information moves through the front end system. It includes user-initiated actions, component-level event handling, temporary state changes, API requests, response processing, and visible feedback. This model helps explain front end behavior in a form that is more operational than the domain model.",
            "Communication modeling is important because users experience the interface not as a collection of files but as a sequence of interactions. The quality of this sequence affects trust, efficiency, and usability.",
        ],
        454: [
            "The communication model includes the user, UI components, state management logic, API interaction layer, and feedback presentation layer. Each part plays a role in making sure the system responds correctly to input. If any part is weak, the user experience suffers. For example, a valid backend response may still feel poor if the interface does not show loading or completion states clearly.",
        ],
        462: [
            "Communication flow typically begins with a user event such as navigation, typing, selection, or submission. The responsible component captures the event, updates local state if necessary, and triggers further processing. If data exchange is needed, the interface communicates with an API or service. Once a response is received, the content is rendered and any feedback is displayed.",
            "This sequence appears simple, but many front end quality issues emerge within it. Delay, ambiguity, poor validation, or unclear messaging can interrupt user confidence. That is why communication flow deserves formal analysis.",
        ],
        473: [
            "The communication model used in this internship can be described as modular, event-driven, and feedback-aware. Components are responsible for localized interaction, but the user must still perceive the entire flow as coherent. Therefore, messages, state changes, and content transitions should appear synchronized rather than disconnected.",
        ],
        481: [
            "The functional view focuses on what the front end system does for the user. It looks at the application as a set of useful operations such as loading screens, capturing input, validating values, updating content, and presenting results. This view is important because it describes the system in user-centered terms rather than implementation-only terms.",
            "During the internship, thinking in terms of function helped prioritize clarity. Each visible section needed a clear role, and each action needed a meaningful result.",
        ],
        487: [
            "The functional process of the system begins when a page loads and presents content or controls to the user. The user then performs an action such as selecting an item, entering data, or moving to another section. The interface captures the action, validates where necessary, updates state, and displays a new result. This process is repeated throughout the system in different forms.",
            "Because front end behavior is highly visible, the clarity of this process has direct impact on satisfaction. Delays, missing feedback, or unstable layout can weaken the user experience even when the system logic is technically correct.",
        ],
        491: [
            "The functional flow summary shows that front end quality depends on coordination between presentation and behavior. Each module must contribute to the same larger user journey. Reusable patterns improve efficiency, while clear input-output relationships reduce confusion and maintenance effort.",
        ],
        494: [
            "The operational view describes how the system behaves when it is actually used. Unlike the functional view, which emphasizes purpose, the operational view emphasizes sequence, coordination, and runtime interaction. It is concerned with how the interface loads, how users progress through actions, and how the system responds under practical conditions.",
            "This is valuable because a well-planned system can still feel weak if the runtime flow is unstable or unclear. Operational analysis helps anticipate such issues.",
        ],
        497: [
            "The operational workflow starts when the user opens the application or page. Initial content is displayed, navigation or form options become available, and the user begins interaction. As events occur, the interface updates, validations may appear, data may be fetched or submitted, and the final visible state guides the user to the next action. This cycle must remain understandable from start to finish.",
        ],
        502: [
            "Module interaction is a crucial part of front end reliability. Layout modules, form modules, display modules, API-linked modules, and feedback modules rarely operate in isolation. They influence one another through state changes and shared user context. Therefore, interaction design must anticipate coordination and not only individual correctness.",
        ],
        507: [
            "The execution flow description captures how the interface behaves dynamically. A user arrives at a screen, sees available options, interacts with controls, causes internal state changes, and then receives updated content or feedback. If the sequence is well implemented, the user feels guided. If it is poorly implemented, the user feels uncertain.",
            "This section is important because it translates abstract design into lived digital experience. Operational clarity is one of the strongest outcomes of disciplined front end engineering.",
        ],
        511: [
            "The system operation summary confirms that the front end modules work together to create a coherent user experience. It highlights the importance of predictable navigation, valid interaction, responsive presentation, and understandable feedback. The internship work reinforced that successful front end systems are not built only from individual pages but from coordinated behavior across the entire interface.",
        ],
        520: [
            "The front end solution developed during the internship does not require specialized hardware and can be implemented and tested on standard development systems. A laptop or desktop with moderate memory, stable browser support, and sufficient screen resolution is generally adequate for coding, local testing, and responsive verification.",
            "This practical accessibility is one of the reasons front end development is widely adopted in academic and professional settings. Students and developers can simulate meaningful workflows with commonly available hardware while still producing industry-relevant outputs.",
        ],
        535: [
            "Software development tools played a major role in enabling efficient front end work. Core technologies such as HTML, CSS, and JavaScript formed the implementation base, while tools like React, code editors, browser developer tools, and Git supported productivity, modularity, debugging, and collaboration.",
            "The internship reinforced that tools should be chosen based on clarity and suitability rather than popularity alone. A good toolchain helps developers focus on structure, iteration, and maintainable output.",
        ],
        542: [
            "The software code used in the internship reflected common front end patterns such as controlled inputs, event-driven state changes, reusable UI components, and simple validation logic. Even a small code snippet can reveal important principles including user feedback, input safety, and predictable rendering behavior.",
            "Sample code in this chapter is not intended as a full application but as a representative example of how front end interaction logic can be organized. The objective is to demonstrate the implementation style and reasoning pattern followed during the internship.",
        ],
        556: [
            "Simulation in this project refers to practical testing of the implemented interface under realistic usage conditions. It includes loading the application, moving across views, entering sample values, observing validations, checking responsive behavior, and verifying that output is understandable and stable.",
            "Simulation is useful because it converts theoretical correctness into operational confidence. Especially in front end systems, the best indication of quality is whether the screen behaves clearly for a user performing actual tasks.",
        ],
        578: [
            "Testing of the front end application was carried out through practical user scenarios designed to verify responsiveness, input handling, navigation continuity, rendering correctness, and feedback clarity. Because interface quality is visible and experience-driven, testing focused not only on logic but also on presentation stability and user perception.",
            "The test plan included both isolated checks and end-to-end flow checks. Individual components were observed for correct rendering and interaction, while full user journeys were checked to ensure continuity. This combination improved confidence in both module-level correctness and system-level reliability.",
        ],
        587: [
            "The analytical results of the internship indicate that structured front end practice improves both usability and maintainability. Reusable components supported consistency across screens, while requirement-oriented development reduced unnecessary rework. Testing also revealed that early attention to responsiveness and validation has a strong positive effect on final quality.",
            "Another meaningful result was the improvement in development maturity. The internship made it clear that quality interfaces emerge from process discipline rather than from visual styling alone. Planning, decomposition, testing, and iterative refinement all contributed to better outcomes.",
        ],
        594: [
            "Quantitative outcomes in front end projects can be interpreted through practical quality indicators such as reduction of repeated UI code, improved consistency of interaction patterns, more reliable validation behavior, and better adaptability across viewport sizes. While academic internships may not always track production-level analytics, measurable improvements in these areas still reflect successful execution.",
            "The work carried out during the internship improved modularity, reduced confusion during implementation, and strengthened the repeatability of design patterns. These outcomes support future extension and maintenance.",
        ],
        604: [
            "The discussion of insights shows that front end development quality depends on a combination of design awareness and engineering discipline. Responsive behavior, visual consistency, state handling clarity, and user feedback were all important contributors to the success of the implementation.",
            "The internship also highlighted that technical correctness is not enough unless the final interface feels understandable and dependable to users. Therefore, front end quality should always be reviewed through both system and user lenses.",
        ],
        605: [
            "Responsive design proved to be one of the most important themes during the internship. When layouts adapt smoothly across devices, users experience less friction and the product appears more polished. In contrast, cramped alignment, broken grids, or hidden interaction elements quickly reduce trust.",
            "This observation confirms that responsiveness must be integrated from the beginning of implementation rather than added as a late-stage adjustment.",
        ],
        608: [
            "Visual consistency improved user comprehension significantly. Repeated design patterns, stable spacing rules, and recognizable control styles reduced the effort required to understand each screen. This means consistency is not only an aesthetic value but also a usability advantage.",
        ],
        611: [
            "A structured workflow improved development efficiency because each stage had a clear purpose. Requirement understanding reduced ambiguity, modular implementation reduced duplication, and testing reduced later correction effort. The internship therefore reinforced process discipline as a practical productivity tool.",
        ],
        614: [
            "The practices followed during this internship are applicable across many digital domains including service portals, dashboards, educational systems, internal business tools, and public-facing websites. This broad relevance shows that front end engineering is a transferable and professionally valuable skill area.",
        ],
        628: [
            "Front end systems influence how people access and interpret digital services. Therefore, the broader impact of interface design goes beyond coding quality alone. Social inclusion, legal compliance, ethical presentation, sustainability of development, and user safety are all relevant to how such systems should be created.",
        ],
        629: [
            "From a social perspective, a clear interface reduces digital friction and improves participation. Users with different backgrounds, levels of technical familiarity, and device availability benefit when interfaces are readable, predictable, and responsive. Good front end design can therefore support digital inclusion in practical ways.",
            "At an organizational level, clear interfaces also reduce support overhead and improve efficiency because users make fewer mistakes and understand workflows more quickly.",
        ],
        633: [
            "Legal aspects in front end systems include privacy awareness, proper handling of user-facing content, responsible use of visual assets, and respect for accessibility-related standards where required. Even when the backend enforces core policy, the interface still has legal significance because it controls how consent, data collection, and user actions are presented.",
        ],
        637: [
            "Ethical design requires that interfaces be honest, understandable, and respectful of user autonomy. Manipulative patterns, hidden actions, confusing feedback, and visually misleading layouts weaken trust. Ethical front end work should aim to help users make informed actions rather than pressure or misdirect them.",
        ],
        642: [
            "Sustainability in front end development includes efficient use of digital resources, maintainable component reuse, reduced design duplication, and optimization that allows interfaces to run effectively on a wider range of devices. Sustainable development is not limited to energy issues; it also includes building systems that remain easier to maintain over time.",
        ],
        647: [
            "Safety aspects in front end systems involve preventing user mistakes where possible, making actions predictable, showing validations before harmful submissions, and presenting warnings clearly when required. A safe interface minimizes confusion and helps users recover from mistakes without losing confidence.",
        ],
        650: [
            f"The internship at {COMPANY} provided meaningful exposure to real-world front end development and helped transform academic knowledge into practical engineering understanding. Through work on layouts, components, interactions, validations, and responsive behavior, the internship demonstrated how modern web interfaces are shaped through structured thinking and iterative execution.",
            "One of the strongest outcomes of the internship was the realization that front end development demands both technical and user-centered thinking. Code quality, architecture, and maintainability matter deeply, but they must always support clarity, usability, and consistency from the user perspective.",
            "The internship also improved confidence in approaching web development tasks systematically. Rather than viewing screens as isolated outputs, the experience encouraged thinking in terms of models, modules, communication flows, testing phases, and product behavior. This is a valuable professional shift that will support future academic projects and industry work.",
        ],
        655: [
            "Responsive design is essential: interfaces must adapt to real devices and not only to ideal design assumptions. This was one of the clearest technical lessons from the internship.",
            "Component reusability is valuable: repeated UI elements should be built as shared modules because this improves consistency and lowers maintenance effort.",
            "Structured workflow improves efficiency: planning, decomposition, implementation, and testing reduce confusion and strengthen output quality.",
            "Validation and feedback improve usability: a user interface becomes far more effective when it communicates both errors and successful outcomes clearly.",
            "Collaboration improves product quality: review cycles, team discussion, and disciplined change handling make front end results stronger and more reliable.",
        ],
        662: [
            "The internship contributed significantly to professional growth. It improved communication, debugging patience, attention to detail, and the ability to organize work under time constraints. Technical skill improved alongside the ability to interpret requirements more carefully and explain implementation choices more clearly.",
            "Another important area of professional development was confidence. Working on real interface tasks, even at internship level, showed that practical progress comes from structured effort and revision rather than instant perfection. This mindset is valuable for long-term engineering growth.",
        ],
        666: [
            "There are several directions in which this work can be extended. Future versions of the front end system may include stronger accessibility practices, more advanced state management, broader API integration, design system formalization, and more comprehensive testing coverage. These enhancements would make the interface more scalable and production-ready.",
            "Further scope also exists in areas such as animation design, performance optimization, role-based views, reusable documentation of components, and tighter collaboration between design and development workflows. Each of these areas would deepen the maturity of the overall solution.",
        ],
        670: [
            "This internship strengthened my interest in front end development as a career direction and showed that high-quality interface work requires curiosity, discipline, and empathy for users. The experience highlighted the importance of translating requirements into clear and dependable digital interaction.",
            "Overall, the internship created a strong foundation for future work in web development and reinforced the value of combining technical knowledge with structured process and user-oriented thinking.",
        ],
        694: [
            "[1] MDN Web Docs, \"Responsive design,\" Mozilla Developer Network. Available: https://developer.mozilla.org/.",
            "[2] W3C, \"HTML Standard and Web Accessibility Guidelines,\" World Wide Web Consortium.",
            "[3] MDN Web Docs, \"CSS layout, flexbox, and grid guides,\" Mozilla Developer Network.",
            "[4] React Documentation, \"Building user interfaces with reusable components.\"",
            "[5] web.dev, \"Fast, responsive, and accessible web experiences.\"",
            "[6] Google Developers, \"Core front end performance and optimization practices.\"",
            "[7] Git Documentation, \"Version control for collaborative development.\"",
            "[8] JavaScript.info, \"Modern JavaScript concepts for interactive interfaces.\"",
            "[9] Bootstrap Documentation, \"Responsive component-based front end development.\"",
            "[10] Tailwind CSS Documentation, \"Utility-first styling for scalable UI development.\"",
        ],
        717: [
            "Appendix A provides expanded supporting material for the internship work. It is included to deepen the report and document practical aspects that may not fit fully within the main chapter flow. The appendix includes weekly progress outlines, representative module descriptions, expanded test scenarios, UI review checkpoints, and glossary-style notes that support the technical narrative of the report.",
            "This section is important because internship learning happens not only through final output but also through process, iteration, correction, and observation. Recording these details helps communicate the seriousness and depth of the internship experience.",
            "A.1 Weekly Progress Summary",
            "Week 1 focused on orientation, understanding internship expectations, reviewing the product context, and identifying the role of front end development within the broader application workflow. This week was important for establishing context and understanding the types of user-facing responsibilities involved in the internship.",
            "Week 2 focused on technology familiarization and review of core front end concepts relevant to the tasks. This included revision of HTML structure, CSS organization, JavaScript interaction patterns, and component-based development principles. The goal was to align academic knowledge with practical task readiness.",
            "Week 3 emphasized requirement understanding and interpretation of UI expectations. At this stage, the work involved analyzing how screens should be arranged, which elements needed to be reusable, and how users were expected to interact with visible components.",
            "Week 4 involved planning the structure of key interface sections. Layout decomposition, hierarchy of content blocks, placement of controls, and responsiveness assumptions were considered so that implementation could proceed in an organized manner.",
            "Week 5 focused on the implementation of initial reusable components. These included common visual building blocks and structured sections that could be used across multiple pages while preserving style and behavior consistency.",
            "Week 6 concentrated on responsive styling and adaptation across viewport sizes. Media behavior, spacing strategy, alignment decisions, and mobile readability were reviewed to improve the practicality of the interface.",
            "Week 7 involved form handling and interactive behavior. User inputs, validation logic, action triggers, and feedback states were implemented or refined so that the interface could support practical user workflows.",
            "Week 8 included debugging and visual refinement. Issues related to spacing, alignment, rendering, conditional display, and feedback messaging were examined and corrected to improve product polish.",
            "Week 9 focused on API-related understanding and dynamic content rendering. The main concern was how interface elements should behave when data is requested, received, absent, or invalid, and how such states should be communicated.",
            "Week 10 emphasized integration of modules and review of the interface as a connected system rather than as isolated sections. This stage reinforced the importance of continuity between components, state updates, and user flow.",
            "Week 11 was used for testing and validation. The interface was reviewed under multiple practical scenarios, including layout checks, navigation checks, validation checks, and responsive behavior checks. This helped identify final corrections before documentation.",
            "Week 12 focused on report preparation, consolidation of technical learning, and reflection on the professional value of the internship. Documentation at this stage also helped convert practical activity into formal academic presentation.",
            "A.2 Expanded Module Notes",
            "Navigation Module: This module is responsible for helping users understand where they are, where they can go next, and how to move through the application without confusion. A strong navigation structure improves orientation and reduces repeated effort for users.",
            "Form Module: This module captures user input and therefore represents one of the most sensitive areas of interface quality. Poorly designed forms create friction, while well-structured forms improve speed, confidence, and data correctness.",
            "Content Display Module: This module presents information in cards, sections, tables, or panels. It must balance readability with density, ensuring that the user can identify key content without being overwhelmed.",
            "Feedback Module: This module communicates status changes such as success, loading, warning, or error states. Clear feedback is essential because it reduces uncertainty and helps users recover when something goes wrong.",
            "API Communication Module: This module represents the front end layer responsible for requesting or consuming external data. Even when much of the logic is abstracted, the user still experiences this module through loading states, updated content, and failure messages.",
            "A.3 Expanded Test Scenarios",
            "Scenario 1: Verify whether the interface loads without broken structure on a standard desktop browser and preserves visual hierarchy during the first render.",
            "Scenario 2: Verify whether the same page remains readable and navigable on reduced screen width with no overlap of important controls or text truncation that blocks understanding.",
            "Scenario 3: Verify whether mandatory fields show understandable validation messages when the user submits incomplete input.",
            "Scenario 4: Verify whether valid input clears previous error states and allows the next step of interaction without ambiguity.",
            "Scenario 5: Verify whether content rendered from data sources appears in the correct location and with stable formatting.",
            "Scenario 6: Verify whether feedback states are communicated clearly when operations succeed, fail, or remain in progress.",
            "Scenario 7: Verify whether navigation maintains continuity across sections and does not leave the user without orientation.",
            "Scenario 8: Verify whether repeated components remain visually and behaviorally consistent across multiple screens.",
            "Scenario 9: Verify whether spacing, typography, and alignment preserve readability when content length varies.",
            "Scenario 10: Verify whether the interface remains understandable when users perform actions in unexpected order or trigger error conditions.",
            "A.4 UI Review Checklist",
            "Check whether headings correctly reflect content priority.",
            "Check whether buttons use clear labels and visual prominence appropriate to their importance.",
            "Check whether forms avoid unnecessary complexity and group related fields meaningfully.",
            "Check whether spacing between major sections improves readability rather than compressing the layout.",
            "Check whether visual repetition is intentional and supports consistency.",
            "Check whether messages shown after user actions are specific enough to guide the next step.",
            "Check whether mobile views preserve both readability and control access.",
            "Check whether interface color and emphasis support comprehension rather than distraction.",
            "A.5 Professional Reflection Notes",
            "The internship highlighted that patience in debugging is a valuable engineering skill. Many issues in front end systems are small in appearance but important in user impact. Learning to approach them methodically improved both confidence and quality.",
            "It also showed that collaboration is a practical skill. Understanding feedback, adapting code without unnecessary defensiveness, and improving clarity of implementation are all part of professional maturity.",
            "Finally, the internship reinforced that front end development is a meaningful specialization because it directly shapes how users encounter digital systems. It combines technical precision with design sensitivity and therefore offers broad opportunities for future growth.",
        ],
    }


def update_tables(doc):
    fill_table(
        doc.tables[3],
        [
            ["Sl. No.", "Title", "Page No."],
            ["", "Declaration", "iii"],
            ["", "Acknowledgement", "v"],
            ["", "Abstract", "vi"],
            ["", "List of Figures", "ix"],
            ["", "List of Tables", "x"],
            ["", "Abbreviations", "xi"],
            [
                "1.",
                "Introduction\n1.1 Background\n1.2 Statistics of project\n1.3 Prior existing technologies\n1.4 Proposed approach\n1.5 Objectives\n1.6 SDGs\n1.7 Overview of project report",
                "1-6",
            ],
            ["2.", "Literature review", "7-12"],
            ["3.", "Methodology\n3.1 Selected Methodology\n3.2 Description of Model\n3.3 Mapping Project to V-Model", "13-18"],
            ["4.", "Project management\n4.1 Project Planning\n4.2 Project Implementation\n4.3 Risk Analysis", "19-23"],
            [
                "5.",
                "Analysis and Design\n5.1 Requirements\n5.2 Block Diagram\n5.3 System Flow Chart\n5.4 Standards\n5.5 Domain model specification\n5.6 Communication model\n5.7 Functional view\n5.8 Operational view",
                "24-41",
            ],
            ["6.", "Hardware, Software and Simulation", "42-47"],
            ["7.", "Evaluation and Results", "48-53"],
            ["8.", "Social, Legal, Ethical, Sustainability and Safety Aspects", "54-57"],
            ["9.", "Conclusion", "58-60"],
            ["", "References", "61-62"],
            ["", "Appendix", "63-68"],
        ],
    )

    fill_table(
        doc.tables[4],
        [
            ["Sl. No.", "Figure Number", "Figure Caption", "Page No."],
            ["1", "Fig 1.1", "Sustainable development goals", "6"],
            ["2", "Fig 3.1", "Description of V-Model", "14"],
            ["3", "Fig 5.1", "Front End Development Workflow", "25"],
            ["4", "Fig 5.2", "System Flow Chart", "27"],
        ],
    )

    fill_table(
        doc.tables[5],
        [
            ["Sl. No.", "Table Number", "Table Caption", "Page No."],
            ["1", "Table 2.1", "Summary of Literature Review", "11"],
            ["2", "Table 3.1", "Major Phases of V-Model", "15"],
            ["3", "Table 4.1", "Gantt Chart", "20"],
            ["4", "Table 4.2", "Project phase risk matrix", "22"],
            ["5", "Table 5.1", "Functional Modules of the System", "34"],
            ["6", "Table 5.2", "Functional Mapping of System", "35"],
            ["7", "Table 5.3", "Operational Workflow of the System", "38"],
            ["8", "Table 5.4", "Module Interaction", "39"],
            ["9", "Table 6.1", "Hardware Requirements", "43"],
            ["10", "Table 6.2", "Software Tools Used", "44"],
            ["11", "Table 6.3", "Simulation Results Summary", "46"],
            ["12", "Table 7.1", "Test Cases and Results", "49"],
            ["13", "Table 7.2", "Metrics and observations", "50"],
        ],
    )

    fill_table(
        doc.tables[7],
        [
            ["Abbreviation", "Full Form"],
            ["UI", "User Interface"],
            ["UX", "User Experience"],
            ["HTML", "HyperText Markup Language"],
            ["CSS", "Cascading Style Sheets"],
            ["JS", "JavaScript"],
            ["API", "Application Programming Interface"],
            ["DOM", "Document Object Model"],
            ["RWD", "Responsive Web Design"],
            ["SPA", "Single Page Application"],
            ["IDE", "Integrated Development Environment"],
            ["WCAG", "Web Content Accessibility Guidelines"],
            ["VCS", "Version Control System"],
            ["CLI", "Command Line Interface"],
            ["UI Kit", "User Interface Kit"],
        ],
    )

    fill_table(
        doc.tables[8],
        [
            ["S.No", "Article Title, Year, Journal", "Methods", "Key Features", "Merits", "Demerits"],
            ["1", "Responsive Web Design, 2010, Web Design", "Fluid Layout and Media Queries", "Adapts to multiple screens", "Improves mobile usability", "Requires careful layout planning"],
            ["2", "HTML, CSS and JavaScript Foundations", "Standards-Based Web Development", "Core technologies of the web", "Strong technical base", "Needs practice for mastery"],
            ["3", "Component-Based UI Development", "Reusable Component Architecture", "Breaks UI into reusable blocks", "Improves maintainability", "Can become complex at scale"],
            ["4", "UI and UX Principles for Web Systems", "Design and Usability Evaluation", "Focuses on readability and navigation", "Enhances user satisfaction", "Needs continuous user feedback"],
            ["5", "Front End Performance Optimization", "Rendering and Asset Optimization", "Improves loading speed", "Better user retention", "Requires careful implementation"],
            ["6", "Accessibility in Web Interfaces", "Inclusive Design Practices", "Supports keyboard and assistive access", "Improves reach and usability", "Needs detailed compliance checks"],
            ["7", "API Integration in Front End Apps", "Client-Server Interaction", "Dynamic data rendering", "Supports real-time features", "Dependent on backend reliability"],
            ["8", "Version Control for Web Teams", "Collaborative Development", "Tracks history and teamwork", "Improves code safety", "Requires disciplined workflow"],
            ["9", "Design Systems and Reusability", "Consistent Component Libraries", "Promotes consistency", "Speeds up development", "Initial setup takes time"],
            ["10", "Browser Testing and Compatibility", "Cross-Browser Verification", "Reduces UI defects", "Improves reliability", "Testing can be time consuming"],
        ],
    )

    fill_table(
        doc.tables[9],
        [
            ["Checking Phase (Left Side)", "Validation Phase (Right Side)"],
            ["Requirement Analysis", "Unit Testing"],
            ["System Design", "Integration Testing"],
            ["Functional Design / Module Design", "System Testing / Acceptance Testing"],
        ],
    )

    fill_table(
        doc.tables[10],
        [
            ["S.No", "Module Name", "Description"],
            ["1", "Layout and Navigation", "Controls page structure, headers, menus, and routing flow"],
            ["2", "Reusable UI Components", "Provides cards, buttons, forms, and common visual elements"],
            ["3", "Form Handling", "Captures user input and validates fields"],
            ["4", "State and Data Rendering", "Manages UI state and dynamic content updates"],
            ["5", "API Integration", "Handles communication between front end and backend services"],
            ["6", "Feedback and Alerts", "Shows success, loading, and error states to the user"],
        ],
    )

    fill_table(
        doc.tables[11],
        [
            ["Stage", "Input", "Process", "Output"],
            ["Requirement Analysis", "Design/task input", "Understand page goals", "UI plan"],
            ["Layout Development", "UI plan", "Build structure and styling", "Responsive screens"],
            ["Interaction Handling", "User actions", "Validate and process events", "Updated interface state"],
            ["API/Data Rendering", "Request/response data", "Fetch and display content", "Dynamic content"],
            ["Feedback", "Validation or server response", "Show status to user", "Messages/alerts"],
            ["Review", "Rendered screens", "Test and refine", "Improved UI quality"],
        ],
    )

    fill_table(
        doc.tables[12],
        [
            ["Step", "Operation", "Description", "Output"],
            ["1", "Open Application", "User accesses the required page", "Visible interface"],
            ["2", "Navigate", "User moves between pages or sections", "Updated screen"],
            ["3", "Enter Data", "User fills forms or triggers actions", "Captured input"],
            ["4", "Validate and Process", "System checks values and handles logic", "Accepted or rejected input"],
            ["5", "Render Output", "Updated content or response is displayed", "Visual feedback"],
            ["6", "Complete Action", "User confirms or continues workflow", "Task completion"],
        ],
    )

    fill_table(
        doc.tables[13],
        [
            ["Module", "Input", "Operation", "Output"],
            ["Navigation", "User selection", "Move across pages", "Target screen"],
            ["Form Module", "User-entered values", "Validate and submit", "Processed input"],
            ["Display Module", "Static or dynamic content", "Render UI data", "Visible information"],
            ["API Module", "Request payload", "Exchange data with backend", "Response data"],
            ["Feedback Module", "Result state", "Show message or alert", "User guidance"],
        ],
    )

    fill_table(
        doc.tables[14],
        [
            ["Configuration", "Specification"],
            ["Processor", "Intel i3 or above"],
            ["RAM", "4 GB minimum, 8 GB recommended"],
            ["Storage", "20 GB free space"],
            ["Display", "1366 x 768 resolution or above"],
            ["Internet", "Required for package installs and testing"],
        ],
    )

    fill_table(
        doc.tables[15],
        [
            ["Tool", "Purpose"],
            ["HTML5", "Provides semantic page structure"],
            ["CSS3", "Used for layout, styling, and responsiveness"],
            ["JavaScript", "Adds interactivity and event handling"],
            ["React", "Builds reusable component-based interfaces"],
            ["VS Code", "Code editor for development"],
            ["Git", "Version control and collaboration"],
        ],
    )

    fill_table(
        doc.tables[16],
        [
            ["Stage", "Input", "Process", "Output"],
            ["Load Page", "Route or URL", "Render initial screen", "Visible page"],
            ["User Input", "Form values", "Capture and validate", "Clean input"],
            ["Interaction", "Button click or event", "Execute UI logic", "Updated state"],
            ["Data Handling", "API call or mock data", "Fetch and map response", "Rendered content"],
            ["Result", "Processed state", "Display feedback", "User-visible output"],
        ],
    )

    fill_table(
        doc.tables[17],
        [
            ["ID", "Description", "Expected Result", "Actual Result", "Status"],
            ["TC-01", "Page loads successfully", "Screen renders without layout issues", "Page rendered correctly", "PASS"],
            ["TC-02", "Responsive layout check", "UI adapts to different screen sizes", "Responsive behavior verified", "PASS"],
            ["TC-03", "Form validation", "Required fields show validation messages", "Validation worked correctly", "PASS"],
            ["TC-04", "Navigation flow", "User moves between sections correctly", "Navigation performed as expected", "PASS"],
            ["TC-05", "Dynamic content rendering", "Fetched or mapped data displays correctly", "Content displayed properly", "PASS"],
            ["TC-06", "Feedback handling", "Success or error states are shown", "Messages displayed correctly", "PASS"],
        ],
    )

    fill_table(
        doc.tables[18],
        [
            ["Metric", "Observation"],
            ["Responsiveness", "Layouts adjusted properly across tested screen sizes"],
            ["Usability", "Navigation and form flow were easy to understand"],
            ["Consistency", "Reusable components improved visual uniformity"],
            ["Validation", "Input checks reduced submission mistakes"],
            ["Maintainability", "Modular structure supported easier updates"],
        ],
    )

    fill_table(
        doc.tables[19],
        [
            ["Term", "Definition"],
            ["Responsive Design", "An approach that adapts layouts to different screen sizes and devices"],
            ["Component", "A reusable user interface building block"],
            ["State", "Temporary data used to manage UI behavior"],
            ["Form Validation", "Checking whether user input meets expected rules"],
            ["API", "A mechanism used by the front end to communicate with backend services"],
            ["Navigation", "Movement between pages, routes, or interface sections"],
            ["Accessibility", "Designing interfaces usable by a wide range of users"],
            ["Reusable UI", "A design approach where common interface parts are shared"],
            ["Rendering", "Displaying content visually in the browser"],
            ["Viewport", "The visible area of a web page on a device"],
            ["Feedback Message", "A visible success, warning, or error response shown to the user"],
        ],
    )

    fill_table(
        doc.tables[20],
        [
            ["Stage ID", "Stage Name", "Input", "Process", "Output", "Purpose"],
            ["FE-01", "Requirement Review", "Task or design", "Understand UI need", "Implementation plan", "Clarify development scope"],
            ["FE-02", "Screen Development", "Plan and styles", "Build pages/components", "Responsive UI", "Create usable interface"],
            ["FE-03", "Interaction Logic", "User events", "Handle form or state changes", "Updated behavior", "Improve functionality"],
            ["FE-04", "Data Integration", "API or mock data", "Fetch and render content", "Dynamic interface", "Show useful information"],
            ["FE-05", "Testing", "Built screens", "Verify behavior and layout", "Validated output", "Improve reliability"],
            ["FE-06", "Refinement", "Review feedback", "Fix issues and polish UI", "Improved release", "Enhance user experience"],
        ],
    )

    fill_table(
        doc.tables[21],
        [
            ["Technique", "Description", "Application"],
            ["Responsive Layout", "Adjusts structure based on screen size", "Mobile and desktop support"],
            ["Component Reuse", "Uses common UI blocks in multiple places", "Faster and consistent development"],
            ["Form Validation", "Checks user input before submission", "Safer and clearer interactions"],
            ["State Management", "Controls UI data and behavior", "Dynamic screens and workflows"],
            ["API Integration", "Connects interface to backend data", "Real-time or stored content display"],
            ["Usability Review", "Evaluates user comfort and clarity", "Improved overall experience"],
        ],
    )


def estimate_word_count(doc):
    count = 0
    for p in doc.paragraphs:
        count += len(p.text.split())
    for table in doc.tables:
        for row in table.rows:
            for cell in row.cells:
                count += len(cell.text.split())
    return count


def main():
    doc = Document(SOURCE_PATH)
    replace_core_paragraphs(doc)
    long_content = build_long_content()
    for index in sorted(long_content.keys(), reverse=True):
        add_paragraphs_after_index(doc, index, long_content[index])
    update_tables(doc)
    doc.save(OUTPUT_PATH)
    print(OUTPUT_PATH)
    print(f"ESTIMATED_WORDS={estimate_word_count(doc)}")


if __name__ == "__main__":
    main()
