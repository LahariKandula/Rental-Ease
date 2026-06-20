from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_ALIGN_VERTICAL
from docx.shared import Inches, Pt, RGBColor
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.enum.style import WD_STYLE_TYPE
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

OUT = Path("outputs")
OUT.mkdir(exist_ok=True)
DOCX = OUT / "RentEase_Internship_Project_Report.docx"
ASSET = OUT / "report_assets"
ASSET.mkdir(exist_ok=True)


def set_cell_shading(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:fill"), fill)
    tc_pr.append(shd)


def set_cell_border(cell, **kwargs):
    tc = cell._tc
    tc_pr = tc.get_or_add_tcPr()
    borders = tc_pr.first_child_found_in("w:tcBorders")
    if borders is None:
        borders = OxmlElement("w:tcBorders")
        tc_pr.append(borders)
    for edge in ("top", "left", "bottom", "right", "insideH", "insideV"):
        edge_data = kwargs.get(edge)
        if edge_data:
            tag = "w:{}".format(edge)
            element = borders.find(qn(tag))
            if element is None:
                element = OxmlElement(tag)
                borders.append(element)
            for key, value in edge_data.items():
                element.set(qn("w:{}".format(key)), str(value))


def add_page_number(paragraph):
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = paragraph.add_run()
    fld_char1 = OxmlElement("w:fldChar")
    fld_char1.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = "PAGE"
    fld_char2 = OxmlElement("w:fldChar")
    fld_char2.set(qn("w:fldCharType"), "end")
    run._r.append(fld_char1)
    run._r.append(instr)
    run._r.append(fld_char2)


def style_doc(doc):
    styles = doc.styles
    normal = styles["Normal"]
    normal.font.name = "Times New Roman"
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    normal.font.size = Pt(12)
    normal.paragraph_format.line_spacing = 1.15
    normal.paragraph_format.space_after = Pt(6)
    normal.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY

    for style_name, size, bold, color in [
        ("Title", 18, True, "000000"),
        ("Heading 1", 16, True, "000000"),
        ("Heading 2", 14, True, "000000"),
        ("Heading 3", 12, True, "000000"),
    ]:
        st = styles[style_name]
        st.font.name = "Times New Roman"
        st._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
        st.font.size = Pt(size)
        st.font.bold = bold
        st.font.color.rgb = RGBColor.from_string(color)
        st.paragraph_format.space_before = Pt(8 if style_name != "Heading 1" else 14)
        st.paragraph_format.space_after = Pt(6)

    if "CaptionStyle" not in styles:
        cap = styles.add_style("CaptionStyle", WD_STYLE_TYPE.PARAGRAPH)
        cap.font.name = "Times New Roman"
        cap._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
        cap.font.size = Pt(10)
        cap.font.italic = True
        cap.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.CENTER


def configure_section(section, front=False):
    section.top_margin = Inches(0.75)
    section.bottom_margin = Inches(0.75)
    section.left_margin = Inches(0.9)
    section.right_margin = Inches(0.75)
    section.header_distance = Inches(0.35)
    section.footer_distance = Inches(0.35)
    header = section.header
    footer = section.footer
    if front:
        return
    hp = header.paragraphs[0]
    hp.text = "RentEase: Microservices-Based Property Rental Management System"
    hp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    for r in hp.runs:
        r.font.name = "Times New Roman"
        r.font.size = Pt(10)
    fp = footer.paragraphs[0]
    fp.text = "Presidency School of Computer Science and Engineering, Presidency University "
    fp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    for r in fp.runs:
        r.font.name = "Times New Roman"
        r.font.size = Pt(10)
    add_page_number(fp)


def p(doc, text="", style=None, align=None, bold=False, size=None, before=None, after=None):
    para = doc.add_paragraph(style=style)
    if align is not None:
        para.alignment = align
    run = para.add_run(text)
    run.font.name = "Times New Roman"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "Times New Roman")
    if bold:
        run.bold = True
    if size:
        run.font.size = Pt(size)
    if before is not None:
        para.paragraph_format.space_before = Pt(before)
    if after is not None:
        para.paragraph_format.space_after = Pt(after)
    return para


def heading(doc, text, level=1):
    para = doc.add_heading(text, level=level)
    if level == 1:
        para.alignment = WD_ALIGN_PARAGRAPH.CENTER
    return para


def add_table(doc, headers, rows, widths=None, caption=None):
    if caption:
        p(doc, caption, style="CaptionStyle")
    table = doc.add_table(rows=1, cols=len(headers))
    table.style = "Table Grid"
    table.autofit = True
    hdr = table.rows[0].cells
    for i, h in enumerate(headers):
        hdr[i].text = h
        set_cell_shading(hdr[i], "D9EAF7")
        hdr[i].vertical_alignment = WD_ALIGN_VERTICAL.CENTER
        for para in hdr[i].paragraphs:
            para.alignment = WD_ALIGN_PARAGRAPH.CENTER
            for run in para.runs:
                run.font.name = "Times New Roman"
                run.font.size = Pt(10)
                run.bold = True
    for row in rows:
        cells = table.add_row().cells
        for i, val in enumerate(row):
            cells[i].text = str(val)
            cells[i].vertical_alignment = WD_ALIGN_VERTICAL.CENTER
            for para in cells[i].paragraphs:
                para.alignment = WD_ALIGN_PARAGRAPH.LEFT if len(str(val)) > 25 else WD_ALIGN_PARAGRAPH.CENTER
                para.paragraph_format.space_after = Pt(2)
                for run in para.runs:
                    run.font.name = "Times New Roman"
                    run.font.size = Pt(10)
        for c in cells:
            set_cell_border(c, top={"val": "single", "sz": "4", "color": "A6A6A6"},
                            bottom={"val": "single", "sz": "4", "color": "A6A6A6"},
                            left={"val": "single", "sz": "4", "color": "A6A6A6"},
                            right={"val": "single", "sz": "4", "color": "A6A6A6"})
    if widths:
        for row in table.rows:
            for idx, width in enumerate(widths):
                row.cells[idx].width = Inches(width)
    p(doc, "")
    return table


def placeholder(doc, title, height_lines=4):
    table = doc.add_table(rows=1, cols=1)
    cell = table.cell(0, 0)
    set_cell_shading(cell, "F2F2F2")
    set_cell_border(cell, top={"val": "single", "sz": "8", "color": "808080"},
                    bottom={"val": "single", "sz": "8", "color": "808080"},
                    left={"val": "single", "sz": "8", "color": "808080"},
                    right={"val": "single", "sz": "8", "color": "808080"})
    para = cell.paragraphs[0]
    para.alignment = WD_ALIGN_PARAGRAPH.CENTER
    para.paragraph_format.space_before = Pt(18)
    para.paragraph_format.space_after = Pt(18)
    run = para.add_run(title)
    run.bold = True
    run.font.name = "Times New Roman"
    run.font.size = Pt(12)
    for _ in range(height_lines):
        cell.add_paragraph("")
    p(doc, title.replace("[", "Figure Placeholder: ").replace("]", ""), style="CaptionStyle")


def make_asset(filename, title, boxes, links=None):
    w, h = 1200, 720
    img = Image.new("RGB", (w, h), "white")
    draw = ImageDraw.Draw(img)
    try:
        font_title = ImageFont.truetype("arial.ttf", 36)
        font = ImageFont.truetype("arial.ttf", 24)
        small = ImageFont.truetype("arial.ttf", 20)
    except Exception:
        font_title = font = small = None
    draw.rectangle([20, 20, w - 20, h - 20], outline="#1f4e79", width=4)
    draw.text((40, 35), title, fill="#1f4e79", font=font_title)
    for box in boxes:
        x, y, bw, bh, text, fill = box
        draw.rounded_rectangle([x, y, x + bw, y + bh], radius=18, fill=fill, outline="#1f4e79", width=3)
        lines = text.split("\n")
        yy = y + 18
        for line in lines:
            tw = draw.textlength(line, font=font)
            draw.text((x + (bw - tw) / 2, yy), line, fill="#111111", font=font)
            yy += 30
    if links:
        for x1, y1, x2, y2 in links:
            draw.line([x1, y1, x2, y2], fill="#333333", width=4)
            draw.polygon([(x2, y2), (x2 - 12, y2 - 7), (x2 - 12, y2 + 7)], fill="#333333")
    path = ASSET / filename
    img.save(path)
    return path


def add_picture(doc, path, caption):
    doc.add_picture(str(path), width=Inches(6.3))
    doc.paragraphs[-1].alignment = WD_ALIGN_PARAGRAPH.CENTER
    p(doc, caption, style="CaptionStyle")


def para_set(doc, title, paras):
    heading(doc, title, 2)
    for text in paras:
        p(doc, text)


common_intro = (
    "RentEase was designed as a Java full stack rental platform that brings tenants, owners, and administrators into one controlled digital environment. "
    "The system replaces fragmented property discovery, manual approval communication, and disconnected payment tracking with a structured microservices solution. "
    "The implementation follows a separation of responsibilities in which authentication, user profiles, property listings, bookings, payments, notifications, and frontend dashboards are handled as independent yet coordinated units."
)

micro_para = (
    "The microservices approach is suitable for this project because rental management contains multiple business capabilities that can evolve independently. "
    "For example, the payment service may require gateway-specific changes while the property service may require search and listing improvements. "
    "Keeping these concerns isolated reduces regression risk, improves maintainability, and allows each service to use its own database schema while communicating through gateway-routed REST APIs and service discovery."
)

security_para = (
    "Security was treated as a central design concern because the application stores user identities, owner information, booking records, and payment references. "
    "JWT authentication provides stateless access control, BCrypt protects stored credentials, and role-based checks ensure that tenants, owners, and administrators see only the operations relevant to their responsibilities. "
    "Gateway-level validation also reduces duplication by rejecting unauthorized requests before they reach internal services."
)


def build_doc():
    doc = Document()
    style_doc(doc)
    configure_section(doc.sections[0], front=True)

    # Title page
    p(doc, "RentEase: Microservices-Based Property Rental Management System", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=18, before=60, after=30)
    p(doc, "AN", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=14, before=20)
    p(doc, "INTERNSHIP / PROJECT REPORT", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=16, before=10, after=30)
    p(doc, "Submitted by", align=WD_ALIGN_PARAGRAPH.CENTER, size=12, before=12)
    p(doc, "[Student Name] - [University Roll Number]", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=12)
    p(doc, "Under the Guidance of,", align=WD_ALIGN_PARAGRAPH.CENTER, size=12, before=20)
    p(doc, "[Internal Guide Name]", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=12)
    p(doc, "BACHELOR OF TECHNOLOGY", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=14, before=28)
    p(doc, "IN", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=12)
    p(doc, "COMPUTER SCIENCE AND ENGINEERING", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=14)
    p(doc, "PRESIDENCY SCHOOL OF COMPUTER SCIENCE AND ENGINEERING", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=13, before=24)
    p(doc, "PRESIDENCY UNIVERSITY", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=14)
    p(doc, "BENGALURU", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=13)
    p(doc, "APRIL 2026", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True, size=13, before=20)
    doc.add_page_break()

    # Front matter
    heading(doc, "BONAFIDE CERTIFICATE", 1)
    p(doc, "PRESIDENCY SCHOOL OF COMPUTER SCIENCE AND ENGINEERING", align=WD_ALIGN_PARAGRAPH.CENTER, bold=True)
    p(doc, "Certified that this report titled \"RentEase: Microservices-Based Property Rental Management System\" constitutes bonafide work completed by [Student Name] ([University Roll Number]), who has successfully carried out the internship/project work and submitted this report for partial fulfillment of the requirements for the award of the degree of Bachelor of Technology in Computer Science and Engineering during the academic year 2025-26.")
    p(doc, "The work presented in this report has been carried out under the guidance of the faculty and has been reviewed as part of the prescribed project evaluation process. The report represents the design, development, testing, and documentation of a microservices-based property rental management system using Java, Spring Boot, React, MySQL, Eureka service discovery, JWT security, and Razorpay-ready payment handling.")
    add_table(doc, ["Name", "Designation", "Signature"], [
        ["[Internal Guide Name]", "Internship Guide / Assistant Professor, PSCS", ""],
        ["[Program Coordinator Name]", "Program Internship Coordinator, PSCS", ""],
        ["[School Coordinator Name]", "School Internship Coordinator, PSCS", ""],
        ["[HOD Name]", "Head of the Department, PSCS", ""],
        ["[Dean Name]", "Dean, PSCS", ""],
    ], [2.1, 3.0, 1.5])
    add_table(doc, ["Sl. No.", "Examiner Name", "Signature", "Date"], [["1", "", "", ""], ["2", "", "", ""]], [0.7, 2.5, 1.8, 1.2], "Examiners")
    doc.add_page_break()

    heading(doc, "DECLARATION", 1)
    p(doc, "I, [Student Name] ([University Roll Number]), a final-year student of B.Tech in Computer Science and Engineering at Presidency University, Bengaluru, hereby declare that this internship/project report titled \"RentEase: Microservices-Based Property Rental Management System\" is my original work carried out during the internship/project period from January 2026 to April 2026.")
    p(doc, "The matter embodied in this report has not been submitted previously by me for the award of any degree or diploma in any other institution. The project work reflects my understanding of full stack software development, microservices architecture, database design, security implementation, frontend engineering, payment workflow design, and project documentation. All sources referred to during the preparation of this report have been acknowledged in the bibliography.")
    p(doc, "[Student Name]                                                        [University Roll Number]", before=30)
    p(doc, "PLACE: BENGALURU")
    p(doc, "DATE: ")
    doc.add_page_break()

    heading(doc, "ACKNOWLEDGEMENT", 1)
    ack_paras = [
        "For completing this internship/project work, I have received support and guidance from many individuals whom I would like to mention with a deep sense of gratitude and respect. I extend my sincere thanks to the Chancellor, Pro-Vice Chancellor, Registrar, Dean, Head of the Department, faculty members, and administrative staff of Presidency University for providing an academic environment that encourages practical learning and professional development.",
        "I express my sincere gratitude to my internal guide [Internal Guide Name], Presidency School of Computer Science and Engineering, for providing continuous motivation, valuable suggestions, and timely guidance throughout the project. The guidance helped me understand the importance of requirement analysis, modular system design, secure implementation, careful testing, and clear project documentation.",
        "I am thankful to the internship/project coordinators for arranging review sessions, monitoring progress, and helping maintain the academic direction of the work. I also thank the teaching and non-teaching staff of the Presidency School of Computer Science and Engineering for their cooperation and encouragement during the development and documentation stages.",
        "Finally, I thank my family, friends, and peers for their encouragement and support. Their feedback and motivation helped me complete the RentEase system and prepare this report in a structured, professional, and academic manner.",
    ]
    for x in ack_paras:
        p(doc, x)
    p(doc, "[Student Name]", before=24)
    doc.add_page_break()

    heading(doc, "ABSTRACT", 1)
    for x in [
        "RentEase is a Java full stack property rental management platform developed to simplify the process of discovering rental properties, managing owner approvals, tracking bookings, handling payments, and sending user notifications. In conventional rental processes, tenants often depend on scattered sources such as online advertisements, direct phone calls, informal messages, and manual payment tracking. Owners, on the other hand, face difficulty in maintaining property listings, validating tenant requests, monitoring payment status, and communicating updates in a transparent manner. RentEase addresses these issues by providing a centralized application with dedicated workspaces for tenants, owners, and administrators.",
        "The system is implemented using a microservices architecture with Java 17, Spring Boot 3.3.13, Spring Cloud 2023.0.6, Eureka service discovery, Spring Cloud Gateway, React, Vite, JavaScript, CSS, and MySQL. The backend is divided into service registry, gateway service, authentication service, user service, property service, booking service, payment service, and notification service. JWT authentication, BCrypt password hashing, and role-based authorization provide the security foundation. Payment handling is designed with Razorpay readiness and a simulation fallback so that the academic prototype can demonstrate UPI, card, and EMI-style payment flows without depending on live gateway credentials.",
        "RentEase provides tenant features such as property search, booking creation, payment initiation, notification viewing, and assistant/chat support. Owner features include property listing management, booking confirmation, booking cancellation, completion tracking, and payment monitoring. Admin features include viewing users, monitoring bookings, monitoring payments, and updating payment statuses. The frontend provides role-based dashboards with validation, API handling, and payment workflow support. Testing includes frontend Jest test cases, payment validation tests, authentication tests, API handling tests, and backend JUnit/Mockito testing of controllers, services, repositories, and DTOs.",
        "The project demonstrates the practical application of full stack software engineering principles to a real-world rental management problem. It shows how modular architecture, secure access control, normalized data storage, service discovery, gateway routing, validation, and test-driven verification can be combined to create a maintainable, scalable, and user-focused rental management platform.",
    ]:
        p(doc, x)
    doc.add_page_break()

    heading(doc, "TABLE OF CONTENTS", 1)
    toc_rows = [
        ["", "Bonafide Certificate", "ii"], ["", "Declaration", "iii"], ["", "Acknowledgement", "iv"],
        ["", "Abstract", "v"], ["", "List of Figures", "viii"], ["", "List of Tables", "ix"], ["", "Abbreviations", "x"],
        ["1", "Introduction", "1-6"], ["2", "Literature Review", "7-11"], ["3", "Methodology", "12-16"],
        ["4", "Project Management", "17-20"], ["5", "Analysis and Design", "21-28"], ["6", "Software and Implementation", "29-36"],
        ["7", "Evaluation and Results", "37-40"], ["8", "System Workflows", "41-45"], ["9", "Conclusion", "46-48"],
        ["", "Bibliography", "49"], ["", "Appendix", "50-54"],
    ]
    add_table(doc, ["Sl. No.", "Title", "Page No."], toc_rows, [0.8, 4.8, 1.0])
    doc.add_page_break()

    heading(doc, "LIST OF FIGURES", 1)
    fig_rows = [
        ["1.1", "Sustainable Development Goals Supported by RentEase", "5"],
        ["1.2", "Project Development Timeline", "6"],
        ["2.1", "Microservices Communication Model", "10"],
        ["5.1", "RentEase System Architecture", "23"],
        ["5.2", "Entity Relationship Diagram", "24"],
        ["5.3", "API Request Flow Through Gateway", "26"],
        ["6.1", "Service Registry and Gateway Layout", "30"],
        ["6.2", "Frontend Dashboard Placeholder", "35"],
        ["7.1", "Testing Coverage Summary", "38"],
        ["8.1", "End-to-End Booking and Payment Workflow", "42"],
    ]
    add_table(doc, ["S. No.", "Title", "Page No."], fig_rows, [0.9, 4.8, 1.0])
    doc.add_page_break()

    heading(doc, "LIST OF TABLES", 1)
    table_rows = [
        ["1.1", "Development Statistics", "4"], ["1.2", "Project Timeline", "6"],
        ["3.1", "Methodology Phases", "13"], ["4.1", "Risk Analysis and Mitigation", "18"],
        ["5.1", "Functional Requirements", "21"], ["5.2", "Non-Functional Requirements", "22"],
        ["5.3", "Database Design", "27"], ["6.1", "Development Tools", "29"],
        ["7.1", "Frontend Test Summary", "37"], ["7.2", "Backend Test Summary", "38"],
        ["A.1", "API Endpoint Inventory", "51"],
    ]
    add_table(doc, ["S. No.", "Title", "Page No."], table_rows, [0.9, 4.8, 1.0])
    doc.add_page_break()

    heading(doc, "ABBREVIATIONS", 1)
    add_table(doc, ["Abbreviation", "Expansion"], [
        ["API", "Application Programming Interface"], ["BCrypt", "Blowfish-based Password Hashing Function"],
        ["CRUD", "Create, Read, Update, Delete"], ["DTO", "Data Transfer Object"], ["ER", "Entity Relationship"],
        ["JWT", "JSON Web Token"], ["JPA", "Java Persistence API"], ["REST", "Representational State Transfer"],
        ["SDG", "Sustainable Development Goal"], ["SSE", "Server-Sent Events"], ["UPI", "Unified Payments Interface"],
        ["UI", "User Interface"], ["UX", "User Experience"], ["MVC", "Model View Controller"],
    ], [1.4, 4.8])

    doc.add_section(WD_SECTION.NEW_PAGE)
    configure_section(doc.sections[-1])

    # Assets
    arch = make_asset("architecture.png", "RentEase Microservices Architecture", [
        (80, 150, 220, 90, "React\nFrontend", "#d9ead3"),
        (410, 150, 260, 90, "Spring Cloud\nGateway", "#fff2cc"),
        (780, 90, 240, 80, "Eureka\nRegistry", "#d9eaf7"),
        (90, 360, 180, 90, "Auth\nService", "#eadcf8"),
        (310, 360, 180, 90, "User\nService", "#eadcf8"),
        (530, 360, 180, 90, "Property\nService", "#eadcf8"),
        (750, 360, 180, 90, "Booking\nService", "#eadcf8"),
        (970, 360, 180, 90, "Payment\nService", "#eadcf8"),
        (420, 560, 260, 80, "Notification\nService", "#fce5cd"),
    ], [(300, 195, 410, 195), (670, 195, 780, 130), (540, 240, 180, 360), (540, 240, 400, 360), (540, 240, 620, 360), (540, 240, 840, 360), (540, 240, 1060, 360), (840, 450, 550, 560)])
    flow = make_asset("workflow.png", "Tenant Booking and Payment Workflow", [
        (60, 180, 180, 80, "Login", "#d9ead3"),
        (285, 180, 200, 80, "Search\nProperty", "#d9eaf7"),
        (530, 180, 200, 80, "Create\nBooking", "#fff2cc"),
        (775, 180, 200, 80, "Owner\nApproval", "#fce5cd"),
        (1020, 180, 150, 80, "Payment", "#eadcf8"),
        (430, 420, 260, 90, "Notification and\nStatus Update", "#f4cccc"),
    ], [(240, 220, 285, 220), (485, 220, 530, 220), (730, 220, 775, 220), (975, 220, 1020, 220), (1090, 260, 560, 420)])
    tests = make_asset("testing.png", "Testing and Validation Summary", [
        (80, 160, 260, 100, "Frontend\n19/19 Passing", "#d9ead3"),
        (470, 160, 260, 100, "Backend\nJUnit + Mockito", "#d9eaf7"),
        (860, 160, 260, 100, "API Validation\nGateway Flow", "#fff2cc"),
        (280, 420, 260, 100, "Payment\nValidation", "#eadcf8"),
        (670, 420, 260, 100, "Security\nValidation", "#fce5cd"),
    ], [(340, 210, 470, 210), (730, 210, 860, 210), (550, 260, 410, 420), (600, 260, 800, 420)])

    # Chapters
    heading(doc, "CHAPTER 1", 1)
    heading(doc, "INTRODUCTION", 1)
    chapter1 = [
        ("1.1 Background", [common_intro, "The rental market in urban areas is highly dynamic. Students, working professionals, and families require reliable property information, while property owners require a structured mechanism to publish listings, screen requests, and track rental progress. The absence of a unified workflow often creates communication gaps and weak accountability. A tenant may identify a property through one channel, contact the owner through another, and make payment through a separate banking application. This fragmented process makes it difficult to maintain a traceable history of decisions and transactions.", "RentEase was created to study and implement a more systematic approach to rental management. The project uses the principles of service-oriented design and modern full stack engineering so that each function of the rental domain can be represented as an independent module. The system therefore becomes an academic prototype as well as a practical demonstration of how enterprise-grade architecture can be applied to a common civic and commercial requirement."]),
        ("1.2 Need for System", ["A dedicated rental management system is required because rental interactions involve multiple stakeholders and a sequence of dependent decisions. Tenants need accurate property details, owners need approval control, and administrators need visibility into users, bookings, and payment records. When these activities are handled manually, the process depends heavily on memory, informal messages, and repeated follow-up. This reduces transparency and may lead to missed requests, duplicate bookings, delayed payment confirmation, and weak dispute handling.", "RentEase provides the required structure by connecting search, booking, approval, payment, notification, and monitoring in one platform. It also supports validation at the frontend and backend layers. By introducing role-based dashboards, the platform ensures that the same system serves tenants, owners, and administrators without exposing unnecessary functions to the wrong role."]),
        ("1.3 Problem Statement", ["Finding rental properties, managing owner approvals, tracking payments, and maintaining communication between tenant and owner are usually scattered across different tools. RentEase solves this problem by providing one integrated platform for property listing, booking, approval, payment, notifications, and user management. The system is intended to reduce manual coordination, improve transparency, and create a traceable workflow for rental operations.", "The project problem can also be stated from a software engineering perspective: design and implement a maintainable full stack platform that applies microservices architecture, secure authentication, independent data storage, gateway-based API routing, frontend validation, and payment workflow handling to the property rental domain."]),
        ("1.4 Objectives", ["The main objective of RentEase is to provide role-based access for tenants, owners, and administrators while keeping each role's workflow clear and controlled. Tenants should be able to search properties, make bookings, initiate payments, and receive notifications. Owners should be able to add properties, manage booking requests, confirm or cancel bookings, and track payments. Administrators should be able to monitor users, bookings, and payments and intervene where required.", "Technical objectives include applying Spring Boot microservices, service discovery using Eureka, routing through Spring Cloud Gateway, JWT authentication, BCrypt password hashing, MySQL persistence, React frontend development, Razorpay-ready payment handling, and systematic testing using Jest, JUnit, and Mockito."]),
        ("1.5 Scope", ["The scope of the project includes tenant registration and login, owner registration and login, admin monitoring, property listing management, booking creation and status update, payment creation and status tracking, notification generation, frontend dashboards, and assistant/chat support. The system also includes password reset verification, simulated payment fallback, and database tables for users, user profiles, properties, bookings, payments, and notifications.", "The project is not intended to replace legal rental agreements, physical property verification, or banking settlement processes. Instead, it provides a software platform for managing the digital workflow around property discovery, booking approval, payment tracking, and user communication."]),
        ("1.6 Advantages", ["The major advantages of RentEase are modularity, improved transparency, faster workflow handling, better user experience, and easier maintainability. Since the project is divided into services, each service can be improved or tested independently. Gateway routing gives the system a single external entry point, while internal service boundaries preserve separation of concerns. Notifications improve communication, and payment records improve accountability.", "For academic learning, the project provides exposure to enterprise patterns such as Controller-Service-Repository layering, DTO-based data transfer, JWT token validation, BCrypt password storage, service discovery, REST communication, frontend state management, and automated testing."]),
        ("1.7 Sustainable Development Goals", ["RentEase indirectly supports sustainable urban development by encouraging organized rental access and reducing unnecessary travel for property discovery. The platform supports SDG 11: Sustainable Cities and Communities by improving access to rental information and creating a more transparent property management process. It also supports SDG 9: Industry, Innovation and Infrastructure by demonstrating scalable digital infrastructure for a common urban service.", "The system promotes responsible digital transformation by replacing scattered manual coordination with a structured, traceable, and secure platform. This can reduce paper-based record keeping, improve administrative visibility, and support safer interactions between tenants and owners."]),
        ("1.8 Development Statistics", ["The system includes eight major components: service registry, gateway service, authentication service, user service, property service, booking service, payment service, notification service, and the React frontend. The repository contains dedicated Java modules for backend services and a React application for the user interface. The database layer is organized across service-owned schemas such as auth_db, user_db, property_db, booking_db, payment_db, and notification_db.", "Testing evidence includes frontend tests with 19 out of 19 tests passing and backend unit tests using JUnit and Mockito. The codebase also includes a Postman collection, ER diagram documentation, SQL schema, demo seed data, and CI workflow configuration, which together make the project more complete for demonstration and evaluation."]),
        ("1.9 Timeline", ["The project timeline followed a phased approach from requirement gathering to documentation. Initial weeks focused on understanding the rental domain, identifying roles, defining services, and finalizing the technology stack. Middle weeks focused on backend microservices, database schemas, authentication, frontend dashboards, booking workflows, and payment handling. Final weeks focused on testing, validation, documentation, and report preparation.", "A structured timeline was important because microservices development involves dependencies between services. For example, booking creation depends on property data, user identity, and notification generation. Payment handling depends on confirmed booking details. Planning these dependencies reduced confusion and helped organize the implementation."]),
    ]
    for title, paras in chapter1:
        para_set(doc, title, paras)
    add_table(doc, ["Metric", "Value / Description"], [
        ["Backend services", "Service registry, gateway, auth, user, property, booking, payment, notification"],
        ["Frontend framework", "React with Vite, JavaScript, and CSS"],
        ["Security stack", "JWT authentication, BCrypt hashing, role-based authorization"],
        ["Database", "MySQL with service-owned schemas and indexed tables"],
        ["Payment handling", "Razorpay-ready design with simulation fallback"],
        ["Frontend tests", "19/19 tests passing"],
    ], [2.0, 4.6], "Table 1.1 Development Statistics")
    add_table(doc, ["Phase", "Duration", "Major Activities"], [
        ["Phase 1", "Weeks 1-4", "Requirement study, role analysis, service identification, architecture planning"],
        ["Phase 2", "Weeks 5-8", "Database design, authentication, user and property services"],
        ["Phase 3", "Weeks 9-12", "Booking workflow, payment workflow, notifications, frontend dashboards"],
        ["Phase 4", "Weeks 13-16", "Testing, validation, documentation, report preparation"],
    ], [1.1, 1.3, 4.2], "Table 1.2 Project Timeline")
    placeholder(doc, "[Insert SDG Diagram Here]", 3)

    doc.add_page_break()
    heading(doc, "CHAPTER 2", 1)
    heading(doc, "LITERATURE REVIEW", 1)
    chapter2 = [
        ("2.1 Existing Systems", ["Existing rental systems usually fall into three categories: classified listing websites, broker-managed platforms, and informal communication-based arrangements. Listing websites provide discovery but may not provide structured owner approval, payment tracking, and internal notifications. Broker-managed platforms provide human assistance but often create dependency on intermediaries. Informal communication through messages and calls is convenient initially but becomes difficult to audit when multiple tenants and properties are involved.", "Some platforms support online listing and chat, but the complete academic requirement of role-based dashboards, microservices, gateway routing, independent service databases, JWT authentication, payment simulation, and notification workflow is not always available in one educational implementation. RentEase therefore focuses on the combined engineering problem rather than only the listing problem."]),
        ("2.2 Limitations", ["The main limitations of scattered rental systems include weak booking traceability, lack of centralized user management, duplicate property requests, unclear payment state, and poor administrative monitoring. When payment proof is shared outside the platform, administrators and owners may need to manually verify details. When owner approval is not recorded in a system, disputes may arise about whether a request was accepted, rejected, cancelled, or completed.", "Another limitation is architectural. Monolithic systems can become difficult to maintain when authentication, property management, booking, payment, and notification logic are tightly coupled. A change in one workflow may unexpectedly affect another. Microservices reduce this issue by isolating business capabilities, although they require careful service communication and configuration."]),
        ("2.3 Microservices Architecture", [micro_para, "Microservices architecture organizes an application as a group of independently deployable services. Each service owns a business capability and may own its own database. In RentEase, the authentication service handles login and token generation, the property service handles property data, the booking service handles reservation logic, and the payment service handles transaction records. Service discovery through Eureka allows services to locate each other dynamically, while Spring Cloud Gateway provides a single entry point for frontend requests."]),
        ("2.4 JWT Authentication", [security_para, "JWT is useful in distributed systems because it allows authentication information to travel with each request in a signed token. The gateway can validate token structure and claims before forwarding requests to downstream services. Role claims such as TENANT, OWNER, and ADMIN allow the system to enforce authorization decisions. Since JWT is stateless, backend services do not need to maintain server-side session records for every logged-in user."]),
        ("2.5 React Frontend Architecture", ["React supports component-based frontend development, making it suitable for role-based dashboards. RentEase uses React with Vite to provide a fast development workflow and modular UI structure. Tenant, owner, and admin features can be organized into reusable components, while API handling logic can be separated from presentation logic. Form validation improves user experience by detecting invalid inputs before they reach backend services.", "The frontend also plays an important role in payment flow presentation. Payment options such as UPI, card, and EMI can be shown according to user selection. However, important validation is still repeated on the backend because client-side validation alone cannot be trusted for security or correctness."]),
        ("2.6 Payment Gateway Integration", ["Payment gateway integration is an important component of rental platforms because rent or booking-related payments require transaction references, status tracking, and owner visibility. RentEase is designed with Razorpay readiness so that live gateway order creation, payment verification, and signature validation can be added or enabled with proper credentials. For academic demonstration, a payment simulation fallback is used to show the transaction lifecycle without depending on production gateway access.", "The payment lifecycle includes booking reference validation, amount validation, payment method selection, transaction ID generation, status update, and notification generation. For EMI-style flows, the system can track next payment due dates and reminder status."]),
        ("2.7 Notification Systems", ["Notification systems improve user awareness and reduce manual follow-up. In RentEase, notifications are generated for booking and payment events. Tenants can receive updates about booking status and payment state, while owners can be informed about new requests and completed payments. Administrators can monitor the operational status through dashboard views.", "The notification module may support in-app notification rows, mock email behavior, SMTP configuration, retry attempts, and streaming updates. Even when external email is disabled during local development, stored notifications allow the system to demonstrate the communication workflow."]),
        ("2.8 Related Technologies", ["The related technologies used in the project include Java 17, Spring Boot, Spring Cloud, Netflix Eureka, Spring Cloud Gateway, Spring Security, JJWT, BCrypt, MySQL, React, Vite, Jest, JUnit, Mockito, Maven, Docker Compose, and Postman. Each technology addresses a specific project concern, from backend API creation to frontend testing and database bootstrapping.", "Together these technologies form a practical full stack ecosystem. The choice of stable Spring Boot and Spring Cloud versions supports academic reproducibility, while React and Vite support rapid user interface development. MySQL provides structured relational storage for project entities, and automated testing tools help verify behavior across frontend and backend modules."]),
    ]
    for title, paras in chapter2:
        para_set(doc, title, paras)
    add_picture(doc, arch, "Figure 2.1 Microservices Communication Model")

    doc.add_page_break()
    heading(doc, "CHAPTER 3", 1)
    heading(doc, "METHODOLOGY", 1)
    methods = [
        ("3.1 Requirement Gathering", ["Requirement gathering began by identifying the core stakeholders in a rental process: tenants, owners, and administrators. Tenant requirements included registration, login, property browsing, booking, payment, and notifications. Owner requirements included property creation, listing updates, booking approval, booking cancellation, completion tracking, and payment visibility. Admin requirements included user monitoring, booking monitoring, payment monitoring, and payment status updates.", "The requirements were refined into functional and non-functional expectations. Functional expectations defined what the system should do, while non-functional expectations defined quality attributes such as security, maintainability, scalability, usability, and testability."]),
        ("3.2 Architecture Planning", ["Architecture planning focused on choosing a modular structure that would support independent development of major rental capabilities. Microservices architecture was selected because it separates authentication, user profiles, properties, bookings, payments, and notifications into independent services. Eureka was selected for service discovery, and Spring Cloud Gateway was selected to expose a single controlled API entry point to the frontend.", micro_para]),
        ("3.3 Database Design", ["Database design followed the principle of service-owned data. The authentication service owns the users table in auth_db, the user service owns user_profiles in user_db, the property service owns properties in property_db, the booking service owns bookings in booking_db, the payment service owns payments in payment_db, and the notification service owns notifications in notification_db. This reduces tight coupling and supports the microservices model.", "Indexes were included for common search and lookup operations such as email lookup, role filtering, owner properties, property location, booking status, and payment due dates."]),
        ("3.4 Backend Development", ["Backend development followed Spring Boot conventions with controllers, services, repositories, entities, and DTOs. Controllers expose REST endpoints, service classes implement business logic, repositories perform persistence operations, and DTOs control request and response structures. This layered pattern improves readability and simplifies testing.", "Service communication was required for workflows such as booking creation, where booking service needs property details and may need to update property status. Notification generation is triggered after booking and payment events so that users receive meaningful updates."]),
        ("3.5 Frontend Development", ["Frontend development used React with Vite. The frontend was designed around role-based dashboards so that tenants, owners, and administrators experience different workflows after login. Client-side validation was added to reduce invalid submissions, while API calls were structured to work through the gateway.", "The interface includes property browsing, booking forms, owner management views, payment options, notification displays, and assistant/chat support. The React application also includes tests for authentication, payment validation, and API handling."]),
        ("3.6 Payment Workflow", ["The payment workflow was planned around confirmed booking data. The tenant selects a payment method such as UPI, card, or EMI. The payment request includes user ID, booking ID, property ID, amount, currency, gateway provider, and payment method. The payment service records the transaction and supports status updates such as pending, successful, failed, or updated by admin.", "Razorpay-ready design allows future live integration by adding order creation, checkout, callback handling, and signature verification. Simulation fallback supports academic demonstration without real money movement."]),
        ("3.7 Notification Workflow", ["The notification workflow is event-driven at the application level. When a booking is created, confirmed, cancelled, completed, or paid, the relevant service sends a notification request. The notification service stores the message and makes it available to the recipient. This improves transparency and reduces repeated manual follow-up.", "The design can also support email delivery and streaming updates. The academic implementation focuses on clear data flow and visible notification state for users."]),
        ("3.8 Testing Methodology", ["Testing was divided into frontend and backend verification. Frontend tests used Jest to verify authentication behavior, payment validation, and API handling. Backend tests used JUnit and Mockito to verify services, controllers, repositories, DTOs, and security utilities. Testing helped confirm that major workflows behave correctly and that role restrictions are not accidentally bypassed.", "The testing methodology also included manual API validation through the Postman collection and database checks using schema and seed data."]),
        ("3.9 Deployment Methodology", ["Deployment methodology for the academic prototype is based on local service startup and optional Docker Compose support for dependencies. Services are started in an order that respects dependencies: service registry, gateway, authentication, user, property, booking, payment, notification, and frontend. Environment variables are used for configurable values such as database credentials, SMTP credentials, and external AI/chat settings.", "The deployment method emphasizes reproducibility. Any evaluator can review the schema, run the backend services, start the frontend, and test the API collection through the gateway."]),
    ]
    for title, paras in methods:
        para_set(doc, title, paras)
    add_table(doc, ["Phase", "Input", "Process", "Output"], [
        ["Requirement Analysis", "Problem statement and roles", "Identify tenant, owner, admin workflows", "Functional requirements"],
        ["Design", "Requirements and technology stack", "Define services, schemas, gateway, security", "Architecture and ER design"],
        ["Implementation", "Design artifacts", "Develop backend, frontend, validation, payment, notification", "Working modules"],
        ["Testing", "Implemented modules", "Run Jest, JUnit, Mockito, API checks", "Verified behavior"],
        ["Documentation", "Final implementation", "Prepare report, tables, diagrams, appendix", "University-ready report"],
    ], [1.3, 1.6, 2.2, 1.5], "Table 3.1 Methodology Phases")

    doc.add_page_break()
    heading(doc, "CHAPTER 4", 1)
    heading(doc, "PROJECT MANAGEMENT", 1)
    pm_sections = [
        ("4.1 Timeline", ["The project was managed over a sixteen-week academic internship/project duration. The first four weeks were used for domain study, requirement collection, service identification, and planning. The next four weeks focused on implementing authentication, user, and property foundations. Weeks nine to twelve focused on booking, payment, notification, and frontend integration. The final weeks focused on testing, validation, documentation, and report preparation.", "The timeline was prepared to ensure that dependent modules were not developed in isolation. Authentication had to be stable before role-based dashboards could be tested. Property and user data had to be available before booking workflows could be validated. Booking status had to be available before payment workflow could be demonstrated."]),
        ("4.2 Work Breakdown Structure", ["The work breakdown structure divided the project into analysis, backend development, frontend development, integration, testing, and documentation. Backend development was further divided into service registry, gateway, authentication, user, property, booking, payment, and notification services. Frontend development was divided into tenant dashboard, owner dashboard, admin dashboard, forms, validation, and API handling.", "This structure helped reduce complexity. Each module had clear responsibilities and could be tested independently before integration."]),
        ("4.3 Risk Analysis", ["The project involved risks related to service communication, security configuration, database consistency, frontend-backend mismatch, payment gateway dependency, and testing coverage. These risks were reduced through gateway-based routing, DTO validation, service-level checks, simulation fallback for payments, and unit testing.", "Another risk was report completeness. Since university project reports require detailed academic flow, documentation was planned along with development rather than treated as a final afterthought."]),
        ("4.4 Team Roles", ["The project can be mapped to typical academic team roles even when implemented by an individual student. Roles include requirement analyst, backend developer, frontend developer, database designer, tester, and documentation coordinator. In the RentEase implementation, these roles correspond to activities rather than separate people.", "Role separation is useful because it reflects professional software development practice. It encourages clarity in responsibilities and makes the project easier to explain during review or viva."]),
        ("4.5 Challenges Faced", ["Major challenges included designing service boundaries, keeping role-based access consistent, preventing booking conflicts, aligning frontend forms with backend DTOs, handling payment states without live gateway credentials, and preparing meaningful test cases. Microservices development also required attention to port configuration, Eureka registration, gateway routes, and database connectivity.", "These challenges were addressed through incremental implementation, schema documentation, clear API flow, mock or simulation fallback for external dependencies, and repeated testing."]),
        ("4.6 Outcomes", ["The outcome of the project is a working microservices-based rental management platform with a React frontend and multiple Spring Boot services. The system demonstrates authentication, role-based dashboards, property listing, booking approval, payment handling, notification generation, and admin monitoring.", "The project also produced supporting artifacts such as SQL schema, ER diagram documentation, Postman collection, tests, and this academic report."]),
    ]
    for title, paras in pm_sections:
        para_set(doc, title, paras)
    add_table(doc, ["Risk", "Impact", "Mitigation"], [
        ["Gateway route mismatch", "Frontend requests may fail", "Centralize routes and validate API collection"],
        ["JWT misconfiguration", "Unauthorized access or rejected valid users", "Use consistent secret, claims, and role checks"],
        ["Payment gateway dependency", "Demo may fail without live credentials", "Provide simulation fallback and Razorpay-ready design"],
        ["Duplicate booking", "Same property may be reserved twice", "Check property status and date availability in booking service"],
        ["Database inconsistency", "Records may not align across services", "Use service-owned schemas and reference IDs carefully"],
        ["Frontend validation gap", "Invalid data may reach backend", "Use both client-side and server-side validation"],
    ], [1.6, 2.2, 2.6], "Table 4.1 Risk Analysis and Mitigation")

    doc.add_page_break()
    heading(doc, "CHAPTER 5", 1)
    heading(doc, "ANALYSIS AND DESIGN", 1)
    analysis_sections = [
        ("5.1 Functional Requirements", ["Functional requirements define the services that RentEase must provide. The system must allow registration and login, profile synchronization, property creation, property listing, booking creation, booking approval, payment creation, notification retrieval, admin monitoring, and status updates. Each requirement is associated with a user role and a system module.", "Functional analysis also includes negative conditions. Tenants should not be able to approve bookings, owners should not manage properties owned by another owner, and ordinary users should not access admin monitoring functions."]),
        ("5.2 Non-Functional Requirements", ["Non-functional requirements define system quality. RentEase must be secure, maintainable, testable, scalable, usable, and reliable. Security is addressed through JWT, BCrypt, role checks, and gateway protection. Maintainability is addressed through microservices and layered code structure. Testability is addressed through unit tests and frontend tests.", "Scalability is supported by independent services and service discovery. Usability is supported by role-based dashboards, validation, notification visibility, and simple payment selection."]),
        ("5.3 Use Case Analysis", ["The primary tenant use cases are registration, login, search properties, create booking, pay for booking, view notifications, and chat with owners or assistant. Owner use cases are login, add property, edit property, view booking requests, confirm booking, cancel booking, complete booking, and track payments. Admin use cases are login, view users, monitor bookings, monitor payments, and update payment status.", "Use case analysis ensures that each dashboard is designed according to real user responsibilities. It also helps identify which backend service should own each operation."]),
        ("5.4 ER Diagram Explanation", ["The ER design contains users, user_profiles, properties, bookings, payments, and notifications. The users table supports authentication and password reset information. The user_profiles table stores user identity information for the user service. The properties table stores listing details and booking state. The bookings table stores reservation data and status. The payments table stores transaction state and payment method. The notifications table stores user messages.", "Relationships are represented through reference IDs such as user_id, owner_id, property_id, booking_id, and recipient. In a microservices system, hard foreign key constraints across databases are generally avoided, but logical relationships remain important for workflow correctness."]),
        ("5.5 System Architecture Explanation", [micro_para, "The architecture begins with the React frontend sending requests to Spring Cloud Gateway. Public authentication routes are allowed without a JWT, while protected routes require token validation. The gateway routes requests to the appropriate backend service. Services register with Eureka so that logical service names can be used instead of hard-coded network addresses."]),
        ("5.6 API Flow", ["A typical API flow begins when a user logs in and receives a JWT. The frontend stores the token and sends it in the Authorization header for protected requests. The gateway validates the token and forwards the request to the target service. The service performs role checks, validation, business logic, and database operations. If the action triggers another module, the service communicates with another service or sends a notification request.", "For example, booking creation requires tenant identity, property reference, date information, and owner mapping. The booking service validates availability, creates a booking record, updates property booking status where required, and triggers notification generation."]),
        ("5.7 Module Descriptions", ["The authentication module handles registration, login, password hashing, password reset verification, and token generation. The user management module stores synchronized user profile details. The property management module allows owners to add and manage rental properties and allows tenants to view available listings. The booking module handles reservation creation, status changes, owner approvals, cancellations, completions, and calendar-style availability.", "The payment module handles UPI, card, and EMI-style payment records, transaction IDs, gateway provider details, and payment status. The notification module records booking and payment messages. The frontend dashboard module organizes the user experience for tenants, owners, and administrators."]),
        ("5.8 Database Design", ["The database design uses separate schemas for major services. This supports independent ownership and mirrors the microservices architecture. The auth_db schema stores login credentials and password reset fields. The property_db schema stores property title, location, price, image URL, owner ID, booking state, and current booking references. The booking_db schema stores user ID, owner ID, property ID, date range, duration, rent, total amount, and status.", "The payment_db schema stores booking ID, property ID, amount, currency, gateway provider, payment method, status, transaction ID, provider reference, checkout URL, due date, reminder flag, and timestamps. The notification_db schema stores notification type, recipient, message, and creation time."]),
        ("5.9 Security Design", [security_para, "Security design also includes Razorpay signature verification readiness for live payment integration. Password reset codes are stored with expiry timestamps, and sensitive configuration such as SMTP credentials or external API keys is expected to be provided through environment variables rather than hard-coded values."]),
    ]
    for title, paras in analysis_sections:
        para_set(doc, title, paras)
        if title == "5.5 System Architecture Explanation":
            add_picture(doc, arch, "Figure 5.1 RentEase System Architecture")
        if title == "5.4 ER Diagram Explanation":
            placeholder(doc, "[Insert ER Diagram Here]", 4)
    add_table(doc, ["Requirement", "Role", "Description"], [
        ["Register/Login", "Tenant/Owner/Admin", "Create identity and obtain authenticated access"],
        ["Manage Properties", "Owner", "Add, update, view, and control property listings"],
        ["Search Properties", "Tenant", "View rental listings with relevant details"],
        ["Create Booking", "Tenant", "Request a property booking for selected date or duration"],
        ["Approve Booking", "Owner", "Confirm, cancel, or complete booking requests"],
        ["Monitor System", "Admin", "View users, bookings, payments, and statuses"],
    ], [1.5, 1.4, 3.7], "Table 5.1 Functional Requirements")
    add_table(doc, ["Quality Attribute", "Implementation Approach"], [
        ["Security", "JWT, BCrypt, role-based access, gateway protection"],
        ["Scalability", "Microservices, Eureka discovery, independent modules"],
        ["Maintainability", "Layered code, DTOs, separate repositories"],
        ["Reliability", "Validation, unit tests, fallback payment simulation"],
        ["Usability", "Role-based React dashboards and clear workflows"],
        ["Testability", "Jest, JUnit, Mockito, Postman collection"],
    ], [2.0, 4.5], "Table 5.2 Non-Functional Requirements")
    add_table(doc, ["Table", "Service", "Purpose"], [
        ["users", "Auth Service", "Authentication, password hash, role, reset code"],
        ["user_profiles", "User Service", "Profile mirror for user management"],
        ["properties", "Property Service", "Rental listings and booking state"],
        ["bookings", "Booking Service", "Reservation details and approval status"],
        ["payments", "Payment Service", "Transaction lifecycle and gateway state"],
        ["notifications", "Notification Service", "In-app and event notification records"],
    ], [1.5, 1.6, 3.5], "Table 5.3 Database Design")

    doc.add_page_break()
    heading(doc, "CHAPTER 6", 1)
    heading(doc, "SOFTWARE AND IMPLEMENTATION", 1)
    impl_sections = [
        ("6.1 Development Tools", ["The development environment includes Java 17, Maven, Spring Boot 3.3.13, Spring Cloud 2023.0.6, MySQL, React, Vite, JavaScript, CSS, Postman, JUnit, Mockito, Jest, and optional Docker Compose support. These tools were selected because they are widely used in industry and suitable for full stack academic projects.", "Maven manages backend dependencies and module builds. Vite provides fast frontend development. MySQL stores structured data, and Postman helps validate APIs through the gateway."]),
        ("6.2 Service Registry Implementation", ["The service registry is implemented using Eureka. It runs on port 8761 and allows backend services to register themselves. Service discovery is useful because services can communicate using logical names rather than fixed URLs. This is especially important when services may run on different ports or environments.", "The registry also gives visibility into service availability. During development, it helps confirm that services are running and properly connected."]),
        ("6.3 Gateway Implementation", ["The gateway provides a single external entry point for frontend requests. Authentication routes are public, while other routes are protected by JWT validation. The gateway forwards requests to services such as auth-service, user-service, property-service, booking-service, payment-service, and notification-service.", "Gateway implementation improves security and consistency by centralizing route handling and token validation. It also simplifies frontend configuration because the React application can call one base URL."]),
        ("6.4 Authentication Implementation", ["The authentication service handles user registration, login, password hashing, token generation, and password reset verification. Passwords are hashed using BCrypt before storage. During login, the submitted password is checked against the stored hash. On successful authentication, a JWT containing user identity and role information is returned.", "The service also synchronizes user profile data with the user service so that other modules can access role and profile information without reading authentication credentials."]),
        ("6.5 Property Module Implementation", ["The property module allows owners to add and manage rental properties. A property includes title, location, price, image URL, owner ID, booked flag, current booking ID, and booked-by user ID. Tenants can view available listings, while owners can manage their own listings.", "The property service is important because it is the foundation of the booking workflow. Booking creation depends on valid property data and owner mapping."]),
        ("6.6 Booking Module Implementation", ["The booking module manages tenant booking requests, owner approval, cancellation, completion, and availability checks. A booking record contains user ID, owner ID, property ID, property title, date or date range, duration months, monthly rent, total amount, and status. Status values allow the system to track whether a booking is pending, confirmed, cancelled, completed, or otherwise updated.", "The booking service also communicates with property and notification workflows. It prevents conflicting reservations and publishes updates for dashboards where required."]),
        ("6.7 Payment Module Implementation", ["The payment module handles transaction records for bookings. It supports payment methods such as UPI, card, and EMI-style flows. Each payment stores amount, currency, gateway provider, payment method, status, transaction ID, provider reference, checkout URL, client secret, due date, reminder status, and timestamps.", "Razorpay-ready implementation means the module is structured so live gateway order creation and signature verification can be added with credentials. The simulation fallback allows the project to demonstrate payment behavior during academic evaluation."]),
        ("6.8 Notification Module Implementation", ["The notification module stores messages generated from booking and payment events. Notifications contain a type, recipient, message, and creation timestamp. This module improves communication across the system and allows users to view operational updates inside the application.", "The module can be extended for email delivery, retry logic, and server-sent event streaming. The current report treats it as a core part of user awareness and workflow completion."]),
        ("6.9 Frontend Dashboard Implementation", ["The React frontend contains role-based dashboards for tenants, owners, and administrators. Tenant screens support property search, booking, payment, notifications, and assistant/chat interaction. Owner screens support listing management, booking approvals, and payment tracking. Admin screens support user monitoring, booking monitoring, payment monitoring, and status update operations.", "Validation features in the frontend reduce invalid input and improve usability. API handling includes token usage and error handling so that users receive clearer feedback."]),
        ("6.10 Validation Features", ["Validation is applied at both frontend and backend layers. Frontend validation checks required fields, date selections, payment method inputs, and API response handling. Backend validation checks identity, role, ownership, booking state, payment references, and database constraints. This layered approach improves correctness and security.", "Payment validation tests and authentication tests ensure that critical flows behave as expected."]),
    ]
    for title, paras in impl_sections:
        para_set(doc, title, paras)
        if title == "6.3 Gateway Implementation":
            placeholder(doc, "[Insert Gateway Route Diagram Here]", 3)
        if title == "6.9 Frontend Dashboard Implementation":
            placeholder(doc, "[Insert Dashboard Screenshot Here]", 4)
    add_table(doc, ["Tool", "Use in Project"], [
        ["Java 17", "Backend programming language"],
        ["Spring Boot 3.3.13", "Microservice application development"],
        ["Spring Cloud 2023.0.6", "Gateway and discovery ecosystem"],
        ["React + Vite", "Frontend dashboard development"],
        ["MySQL", "Relational database storage"],
        ["JWT + BCrypt", "Authentication and credential protection"],
        ["Jest", "Frontend testing"],
        ["JUnit + Mockito", "Backend unit testing and mocking"],
    ], [2.0, 4.5], "Table 6.1 Development Tools")

    doc.add_page_break()
    heading(doc, "CHAPTER 7", 1)
    heading(doc, "EVALUATION AND RESULTS", 1)
    eval_sections = [
        ("7.1 Frontend Testing", ["Frontend testing verified authentication behavior, payment validation, and API handling. The project requirement states that 19 out of 19 frontend tests are passing. These tests help confirm that the React application handles important user actions correctly and responds properly to backend data or validation errors.", "Payment validation tests are especially important because payment method selection, amount handling, and required fields must be correct before a transaction is created."]),
        ("7.2 Backend Testing", ["Backend testing used JUnit and Mockito to verify controllers, services, repositories, DTOs, and security utilities. Unit tests validate business logic without requiring full manual testing for every path. Mockito helps isolate dependencies such as repositories or service clients so that service behavior can be tested directly.", "Repository tests and controller tests provide confidence that persistence and API behavior are aligned with expectations."]),
        ("7.3 Test Results", ["The test results indicate that the major modules are suitable for academic demonstration. Frontend tests pass fully, and backend test classes exist across authentication, user, property, booking, payment, gateway, notification, and registry modules. This broad testing footprint supports the claim that the system was developed with verification in mind.", "Manual validation through the Postman collection complements automated testing by checking end-to-end API behavior through the gateway."]),
        ("7.4 Performance Analysis", ["Performance analysis for an academic prototype focuses on response behavior, modular load distribution, and query efficiency. Indexes on email, role, owner ID, property location, booking status, and payment due dates help reduce common lookup cost. Gateway routing adds a small processing layer but improves centralized control.", "Because the project is microservices-based, performance can be improved in future by scaling individual services independently. For example, property search and booking workflows can be scaled separately if traffic patterns differ."]),
        ("7.5 Scalability Analysis", ["RentEase is scalable at the architectural level because each major capability is separated into its own service. The property service can evolve independently from payment service, and notification handling can be improved without rewriting booking logic. Eureka service discovery and gateway routing support dynamic service locations.", "Database scalability can be addressed by indexing, read replicas, caching, and service-specific optimization. The current academic implementation establishes the foundation for these improvements."]),
        ("7.6 Validation Results", ["Validation results show that the system checks user identity, role, ownership, booking status, property availability, payment method, and notification creation. These checks reduce common workflow errors and improve trust in the platform.", "The combination of automated tests, schema design, frontend validation, backend validation, and API documentation gives the project a realistic engineering profile."]),
    ]
    for title, paras in eval_sections:
        para_set(doc, title, paras)
    add_picture(doc, tests, "Figure 7.1 Testing Coverage Summary")
    add_table(doc, ["Frontend Area", "Result"], [
        ["Authentication tests", "Passed"],
        ["Payment validation tests", "Passed"],
        ["API handling tests", "Passed"],
        ["Overall frontend tests", "19/19 passing"],
    ], [3.0, 3.0], "Table 7.1 Frontend Test Summary")
    add_table(doc, ["Backend Area", "Testing Approach"], [
        ["Auth Service", "JUnit and Mockito for auth logic, JWT service, repository, controller"],
        ["User Service", "Profile service, controller, repository, DTO tests"],
        ["Property Service", "Property service, repository, controller, stream update tests"],
        ["Booking Service", "Booking workflow, conflict checking, status update, chat, clients"],
        ["Payment Service", "Payment creation, gateway behavior, repository, reminders"],
        ["Gateway", "JWT filter, route validator, application context tests"],
    ], [2.2, 4.3], "Table 7.2 Backend Test Summary")

    doc.add_page_break()
    heading(doc, "CHAPTER 8", 1)
    heading(doc, "SYSTEM WORKFLOWS", 1)
    workflows = [
        ("8.1 Authentication Workflow", ["The authentication workflow begins when a user registers or logs in through the React frontend. Registration data is sent to the authentication service through the gateway. The service validates input, hashes the password using BCrypt, stores the user, and synchronizes profile data. During login, credentials are verified and a JWT is returned.", "The frontend includes the JWT in later requests. The gateway validates the token before allowing access to protected routes."]),
        ("8.2 Property Workflow", ["The property workflow begins when an owner adds a property with title, location, price, and image details. The property service stores the listing with owner ID. Tenants can view properties and select a listing for booking. If a booking is confirmed, property booking state is updated to reflect the current status.", "This workflow connects owner management with tenant discovery and booking availability."]),
        ("8.3 Booking Workflow", ["The booking workflow begins when a tenant selects a property and submits booking information. The booking service validates tenant identity, property ID, owner ID, and date availability. A pending booking is created and the owner receives a notification. The owner may confirm, cancel, or complete the booking.", "Status changes are important because payment should normally be linked to a valid booking state. Notifications keep both tenant and owner informed."]),
        ("8.4 Payment Workflow", ["The payment workflow begins after a booking is ready for payment. The tenant selects UPI, card, or EMI-style option. The payment service validates amount, booking reference, property reference, and user details. A transaction record is created with gateway provider and payment method information.", "In simulation mode, the payment lifecycle can be completed without live money movement. In Razorpay-ready mode, order creation and signature verification can be connected to live gateway credentials."]),
        ("8.5 Notification Workflow", ["The notification workflow is triggered by booking and payment events. A service sends a notification request with type, recipient, and message. The notification service stores the record and makes it available to the frontend. This workflow reduces manual follow-up and improves user confidence.", "Notifications are also useful for admin monitoring because they provide a chronological trail of important events."]),
        ("8.6 Chat Workflow", ["The chat or assistant workflow supports user guidance inside the application. Tenants may use assistant support to understand booking or payment steps, while owners may use communication features to coordinate with tenants. The chatbot endpoint can use a built-in FAQ fallback when external AI settings are not provided.", "This feature improves usability, especially for first-time users who may not understand the sequence of booking and payment operations."]),
        ("8.7 Admin Monitoring Workflow", ["The admin workflow provides oversight over users, bookings, and payments. Admins can view user records, monitor booking status, monitor payment status, and update payment states where required. This ensures that operational issues can be addressed from a privileged dashboard.", "Admin monitoring is important in any multi-role system because it provides governance and exception handling."]),
        ("8.8 API Communication Flow", ["API communication flows from the React frontend to the Spring Cloud Gateway. The gateway validates requests and forwards them to downstream services. Services use repositories to access their own databases and may call other services for required data or notifications.", "This communication model keeps external access controlled while allowing internal services to cooperate."]),
        ("8.9 Database Transaction Flow", ["Database transaction flow is service-specific. Authentication operations write to auth_db, profile operations write to user_db, property operations write to property_db, booking operations write to booking_db, payment operations write to payment_db, and notification operations write to notification_db. Logical IDs connect workflows across services.", "In future work, distributed transaction concerns can be handled using event-driven architecture or saga patterns. For the current academic prototype, careful sequencing and validation are used."]),
    ]
    for title, paras in workflows:
        para_set(doc, title, paras)
        if title == "8.4 Payment Workflow":
            add_picture(doc, flow, "Figure 8.1 End-to-End Booking and Payment Workflow")

    doc.add_page_break()
    heading(doc, "CHAPTER 9", 1)
    heading(doc, "CONCLUSION", 1)
    concl = [
        ("9.1 Summary", ["RentEase is a complete Java full stack academic project that applies microservices architecture to property rental management. The system supports tenant, owner, and admin roles and includes authentication, user management, property listing, booking, payment, notification, and frontend dashboards. The project addresses the real-world issue of scattered rental workflows by providing a centralized and traceable software platform.", "The implementation uses Java 17, Spring Boot 3.3.13, Spring Cloud 2023.0.6, Eureka, Spring Cloud Gateway, React, Vite, MySQL, JWT, BCrypt, Razorpay-ready payment handling, Jest, JUnit, and Mockito."]),
        ("9.2 Learning Outcomes", ["The project provided learning in requirement analysis, microservices design, REST API development, database schema design, frontend development, authentication, role-based authorization, payment workflow modeling, notification design, testing, and documentation. It also improved understanding of how independent services communicate in a distributed application.", "Preparing this report strengthened the ability to present technical work in a formal academic format."]),
        ("9.3 Technical Achievements", ["Major technical achievements include service discovery, gateway-based routing, JWT-based security, BCrypt password storage, service-owned MySQL schemas, owner and tenant workflows, admin monitoring, payment simulation fallback, notification generation, assistant/chat support, and automated tests.", "The project also includes useful evaluation artifacts such as SQL schema, ER diagram documentation, Postman collection, seed data, and frontend/backend test evidence."]),
        ("9.4 Practical Applications", ["RentEase can be applied in student housing management, apartment rental coordination, paying guest accommodation management, co-living property operations, and small-scale property owner networks. Institutions can also use a similar platform to manage hostel or rental partner listings.", "With production enhancements, the system could support verified property documents, rental agreements, live payment settlements, owner KYC, tenant KYC, map-based search, and maintenance requests."]),
        ("9.5 Limitations", ["The academic implementation has limitations. Live Razorpay production settlement may require credentials and compliance checks. Legal rental agreement generation is outside the current scope. Real property verification, owner KYC, tenant KYC, and physical inspection are not handled directly. Microservices deployment in a production cloud environment would also require advanced monitoring, logging, CI/CD, and security hardening.", "These limitations are acceptable for an academic prototype because the project focuses on architecture, workflow, implementation, and verification."]),
        ("9.6 Future Scope", ["Future enhancements include live Razorpay integration, digital rental agreement generation, e-signature support, map-based property search, image upload storage, advanced admin analytics, chatbot AI integration, owner and tenant KYC, review and rating features, maintenance request handling, event-driven messaging, Docker/Kubernetes deployment, centralized logging, and cloud monitoring.", "The system can also be extended with mobile applications and multilingual support for wider accessibility."]),
        ("9.7 Final Conclusion", ["RentEase successfully demonstrates how a real-world rental management problem can be solved through a secure, modular, and scalable full stack system. The project combines backend microservices, frontend dashboards, relational databases, authentication, payment handling, notification workflow, and testing into one coherent platform. It is therefore suitable as a B.Tech internship/project report and as a practical demonstration of modern Java full stack engineering.", "The completed system and documentation reflect both academic learning and industry-oriented implementation practice."]),
    ]
    for title, paras in concl:
        para_set(doc, title, paras)

    doc.add_page_break()
    heading(doc, "BIBLIOGRAPHY", 1)
    refs = [
        "R. C. Martin, Clean Architecture: A Craftsman's Guide to Software Structure and Design. Boston, MA, USA: Prentice Hall, 2017.",
        "S. Newman, Building Microservices, 2nd ed. Sebastopol, CA, USA: O'Reilly Media, 2021.",
        "C. Richardson, Microservices Patterns. Shelter Island, NY, USA: Manning Publications, 2018.",
        "Spring, \"Spring Boot Reference Documentation,\" Spring.io, 2026. [Online]. Available: https://spring.io/projects/spring-boot",
        "Spring, \"Spring Cloud Reference Documentation,\" Spring.io, 2026. [Online]. Available: https://spring.io/projects/spring-cloud",
        "Netflix, \"Eureka Service Discovery,\" Netflix OSS Documentation, 2026. [Online]. Available: https://github.com/Netflix/eureka",
        "Auth0, \"Introduction to JSON Web Tokens,\" Auth0 Documentation, 2026. [Online]. Available: https://jwt.io/introduction",
        "OWASP Foundation, \"Authentication Cheat Sheet,\" OWASP Cheat Sheet Series, 2026. [Online]. Available: https://cheatsheetseries.owasp.org/",
        "Oracle, \"Java Platform, Standard Edition Documentation,\" Oracle, 2026. [Online]. Available: https://docs.oracle.com/en/java/",
        "Meta Open Source, \"React Documentation,\" React.dev, 2026. [Online]. Available: https://react.dev/",
        "Vite, \"Vite Guide,\" Vite Documentation, 2026. [Online]. Available: https://vite.dev/",
        "MySQL, \"MySQL 8.0 Reference Manual,\" Oracle, 2026. [Online]. Available: https://dev.mysql.com/doc/",
        "Razorpay, \"Razorpay Payment Gateway Documentation,\" Razorpay Docs, 2026. [Online]. Available: https://razorpay.com/docs/",
        "JUnit Team, \"JUnit 5 User Guide,\" JUnit.org, 2026. [Online]. Available: https://junit.org/junit5/docs/current/user-guide/",
        "Mockito, \"Mockito Framework Documentation,\" Mockito.org, 2026. [Online]. Available: https://site.mockito.org/",
        "Jest, \"Jest JavaScript Testing Framework,\" Jest Documentation, 2026. [Online]. Available: https://jestjs.io/docs/getting-started",
        "Postman, \"Postman API Platform Documentation,\" Postman Learning Center, 2026. [Online]. Available: https://learning.postman.com/",
    ]
    for i, ref in enumerate(refs, 1):
        p(doc, f"[{i}] {ref}")

    doc.add_page_break()
    heading(doc, "APPENDIX", 1)
    para_set(doc, "A.1 Project Structure", ["The RentEase project is organized as a multi-module repository. Backend services are placed in separate directories such as service-registry, gateway-service or api-gateway, auth-service, user-service, property-service, booking-service, payment-service, notification-service, and rentease-common. The React frontend is placed under outputs/rentease-react-app. Supporting documentation is stored under docs."])
    add_table(doc, ["Folder / File", "Purpose"], [
        ["service-registry", "Eureka discovery server"],
        ["gateway-service / api-gateway", "Gateway routing and JWT protection"],
        ["auth-service", "Registration, login, password reset, JWT"],
        ["user-service", "User profile management"],
        ["property-service", "Rental property listing management"],
        ["booking-service", "Booking creation and owner approval"],
        ["payment-service", "Payment lifecycle and gateway readiness"],
        ["notification-service", "Notifications and assistant endpoint"],
        ["outputs/rentease-react-app", "React frontend application"],
        ["docs/schema.sql", "Database schema"],
        ["docs/RentEase.postman_collection.json", "API testing collection"],
    ], [2.4, 4.2])
    para_set(doc, "A.2 API Endpoints", ["The API endpoints are accessed through the gateway at localhost port 8080 during local development. Authentication endpoints are public, while user, property, booking, payment, and notification endpoints require JWT authorization. The following table provides a representative endpoint inventory for documentation and evaluation."])
    add_table(doc, ["Module", "Endpoint Pattern", "Purpose"], [
        ["Auth", "/auth/register", "Register tenant, owner, or admin"],
        ["Auth", "/auth/login", "Authenticate and obtain JWT"],
        ["User", "/users", "User profile listing or management"],
        ["Property", "/properties", "Create or view property listings"],
        ["Booking", "/bookings", "Create and manage bookings"],
        ["Booking", "/bookings/{id}/status", "Owner/admin booking status update"],
        ["Payment", "/payments", "Create and view payment records"],
        ["Payment", "/payments/{id}/status", "Payment status update"],
        ["Notification", "/notifications", "View notification messages"],
        ["Notification", "/notifications/chatbot", "Assistant/chat support"],
    ], [1.5, 2.4, 2.6], "Table A.1 API Endpoint Inventory")
    para_set(doc, "A.3 Environment Variables", ["Environment variables keep configurable secrets outside the source code. Database usernames, passwords, SMTP credentials, notification flags, chatbot AI URL, chatbot API key, and payment gateway credentials should be provided through environment configuration in a production setup."])
    add_table(doc, ["Variable", "Description"], [
        ["MYSQL_USERNAME", "MySQL username used by backend services"],
        ["MYSQL_PASSWORD", "MySQL password used by backend services"],
        ["JWT_SECRET", "Secret key used for signing and validating JWTs"],
        ["SMTP_USERNAME", "SMTP username for optional email delivery"],
        ["SMTP_PASSWORD", "SMTP password for optional email delivery"],
        ["NOTIFICATION_EMAIL_ENABLED", "Flag to enable or disable email sending"],
        ["CHATBOT_AI_ENABLED", "Flag to use external AI assistant"],
        ["CHATBOT_AI_URL", "External chatbot service URL"],
        ["RAZORPAY_KEY_ID", "Razorpay key for live gateway mode"],
        ["RAZORPAY_KEY_SECRET", "Razorpay secret for signature verification"],
    ], [2.2, 4.3])
    para_set(doc, "A.4 Run Commands", ["The backend can be built using Maven from the root project. Services should be started in sequence so that discovery and gateway routing are available before business services are accessed. The frontend can be started from the React app folder using npm commands."])
    add_table(doc, ["Step", "Command"], [
        ["Build all backend modules", "mvn clean install"],
        ["Start service registry", "mvn -pl service-registry spring-boot:run"],
        ["Start gateway", "mvn -pl gateway-service spring-boot:run"],
        ["Start auth service", "mvn -pl auth-service spring-boot:run"],
        ["Start user service", "mvn -pl user-service spring-boot:run"],
        ["Start property service", "mvn -pl property-service spring-boot:run"],
        ["Start booking service", "mvn -pl booking-service spring-boot:run"],
        ["Start payment service", "mvn -pl payment-service spring-boot:run"],
        ["Start notification service", "mvn -pl notification-service spring-boot:run"],
        ["Start frontend", "npm run dev"],
        ["Run frontend tests", "npm test -- --watchAll=false"],
    ], [2.1, 4.4])
    para_set(doc, "A.5 Test Case Tables", ["The following sample test case table can be expanded during final submission based on actual screenshots and test reports. It covers the principal validation points expected in a university project report."])
    add_table(doc, ["Test Case", "Expected Result", "Status"], [
        ["Valid tenant login", "JWT returned and tenant dashboard opened", "Pass"],
        ["Invalid password login", "Authentication error displayed", "Pass"],
        ["Owner adds property", "Property saved and visible to owner", "Pass"],
        ["Tenant books available property", "Pending booking created", "Pass"],
        ["Owner confirms booking", "Booking status changes to confirmed", "Pass"],
        ["Tenant initiates UPI payment", "Payment record created", "Pass"],
        ["Admin updates payment status", "Updated status visible in dashboard", "Pass"],
        ["Notification generated", "Recipient can view notification", "Pass"],
    ], [2.2, 3.2, 1.0])
    para_set(doc, "A.6 Sample Screenshots Placeholder Sections", ["The following placeholder sections are provided so that actual application screenshots can be inserted before final print submission. Screenshots should be clear, aligned, and captioned with figure numbers."])
    placeholder(doc, "[Insert Login Screenshot Here]", 3)
    placeholder(doc, "[Insert Tenant Dashboard Screenshot Here]", 3)
    placeholder(doc, "[Insert Owner Dashboard Screenshot Here]", 3)
    placeholder(doc, "[Insert Admin Dashboard Screenshot Here]", 3)
    placeholder(doc, "[Insert Payment Screen Screenshot Here]", 3)
    placeholder(doc, "[Insert Notification Screen Screenshot Here]", 3)

    doc.save(DOCX)
    return DOCX


if __name__ == "__main__":
    path = build_doc()
    print(path.resolve())
