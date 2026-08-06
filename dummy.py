from pptx import Presentation
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE
from pptx.enum.text import PP_ALIGN
from pptx.util import Inches, Pt

# Initialize presentation
prs = Presentation()
prs.slide_width = Inches(13.333)
prs.slide_height = Inches(7.5)

blank_layout = prs.slide_layouts[6]


def create_header(slide, title_text):
    # Header container box
    header_box = slide.shapes.add_textbox(
        Inches(0.5), Inches(0.3), Inches(12.333), Inches(1.0)
    )
    tf = header_box.text_frame
    tf.word_wrap = True

    p0 = tf.paragraphs[0]
    p0.text = "Vidyavardhini’s College of Engineering and Technology, Vasai"
    p0.font.bold = True
    p0.font.size = Pt(18)
    p0.font.color.rgb = RGBColor(0, 51, 102)

    p1 = tf.add_paragraph()
    p1.text = "Department of Computer Science & Engineering (Data Science)"
    p1.font.size = Pt(14)
    p1.font.color.rgb = RGBColor(100, 100, 100)

    p2 = tf.add_paragraph()
    p2.text = title_text
    p2.font.bold = True
    p2.font.size = Pt(20)
    p2.font.color.rgb = RGBColor(180, 0, 0)


# SLIDE 1: Title Slide
slide1 = prs.slides.add_slide(blank_layout)
create_header(slide1, "PROJECT PROPOSALS PRESENTATION (MAJOR PROJECT)")

# Authors Box
authors_box = slide1.shapes.add_textbox(
    Inches(1.0), Inches(2.0), Inches(11.333), Inches(4.5)
)
tf1 = authors_box.text_frame

p = tf1.paragraphs[0]
p.text = (
    "Siddhanth Shetty (Roll No: 34)    |    Sarvesh Tendolkar (Roll No: 44)"
)
p.font.size = Pt(16)

p = tf1.add_paragraph()
p.text = (
    "Piyush Vishwakarma (Roll No: 56)  |    Mohit Waskar (Roll No: 58)"
)
p.font.size = Pt(16)

p = tf1.add_paragraph()
p.text = "\nDate: 30/07/2026"
p.font.size = Pt(14)
p.font.italic = True


# SLIDE 2: Contents
slide2 = prs.slides.add_slide(blank_layout)
create_header(slide2, "CONTENTS")
tb2 = slide2.shapes.add_textbox(
    Inches(1.0), Inches(2.0), Inches(11.0), Inches(4.5)
)
tf2 = tb2.text_frame
contents = [
    "1. Introduction",
    "2. Problem Statement",
    "3. Literature Survey",
    "4. Proposed System",
    "5. Novelty",
    "6. References",
]
for c in contents:
    p = tf2.add_paragraph()
    p.text = c
    p.font.size = Pt(18)
    p.space_after = Pt(10)


# SLIDE 3: Introduction
slide3 = prs.slides.add_slide(blank_layout)
create_header(slide3, "INTRODUCTION")
tb3 = slide3.shapes.add_textbox(
    Inches(0.8), Inches(1.8), Inches(11.5), Inches(5.0)
)
tf3 = tb3.text_frame
tf3.word_wrap = True

intro_bullets = [
    (
        "Idea 1: Smart Bug Tracker using Agentic AI",
        [
            (
                "Traditional bug tracking relies on manual triage, leading to"
                " duplicate reports and delayed debugging."
            ),
            (
                "Combining Agentic AI with dense vector embeddings enables"
                " automated deduplication and root-cause suggestions."
            ),
        ],
    ),
    (
        "Idea 2: Responsible Enterprise AI (Guardrail Evaluator)",
        [
            (
                "Enterprise AI chatbots may produce unsafe, biased, or"
                " hallucinated responses before live deployment."
            ),
            (
                "An automated evaluator tests LLM outputs against safety"
                " guardrails with risk scoring and remediation guidance."
            ),
        ],
    ),
    (
        "Idea 3: Deep Learning-based Network Intrusion Detection System"
        " (NIDS)",
        [
            (
                "Cybersecurity teams deal with massive, complex network"
                " traffic containing dynamic threat vectors."
            ),
            (
                "Deep learning models automate the detection of normal vs."
                " malicious traffic by learning non-linear flow patterns."
            ),
        ],
    ),
]

for title, bullets in intro_bullets:
    p = tf3.add_paragraph()
    p.text = title
    p.font.bold = True
    p.font.size = Pt(16)
    p.font.color.rgb = RGBColor(0, 51, 102)
    for b in bullets:
        p2 = tf3.add_paragraph()
        p2.text = f"• {b}"
        p2.font.size = Pt(14)
        p2.level = 1


# SLIDE 4: Problem Statement
slide4 = prs.slides.add_slide(blank_layout)
create_header(slide4, "PROBLEM STATEMENT")
tb4 = slide4.shapes.add_textbox(
    Inches(0.8), Inches(1.8), Inches(11.5), Inches(5.0)
)
tf4 = tb4.text_frame
tf4.word_wrap = True

ps_bullets = [
    (
        "Idea 1: Smart Bug Tracker using Agentic AI",
        (
            "Software teams waste hours dealing with duplicate bug reports,"
            " messy update logs, and slow manual debugging across tools."
        ),
    ),
    (
        "Idea 2: Responsible Enterprise AI (Guardrail Evaluator)",
        (
            "Chatbots produce unsafe, biased, confidential, or unsupported"
            " responses. Developers lack lightweight tools to classify risks"
            " before deployment."
        ),
    ),
    (
        "Idea 3: Deep Learning-based Network Intrusion Detection",
        (
            "Signature-based IDS fails to detect novel zero-day threats and"
            " complex payload anomalies in high-frequency network flows."
        ),
    ),
]

for title, desc in ps_bullets:
    p = tf4.add_paragraph()
    p.text = title
    p.font.bold = True
    p.font.size = Pt(16)
    p.font.color.rgb = RGBColor(0, 51, 102)

    p2 = tf4.add_paragraph()
    p2.text = f"• {desc}"
    p2.font.size = Pt(14)
    p2.level = 1


# Helper function to populate tables
def add_custom_table(slide, rows_data, headers):
    rows = len(rows_data) + 1
    cols = len(headers)
    table_shape = slide.shapes.add_table(
        rows,
        cols,
        Inches(0.5),
        Inches(1.8),
        Inches(12.333),
        Inches(4.8),
    )
    table = table_shape.table

    for i, h in enumerate(headers):
        cell = table.cell(0, i)
        cell.text = h
        cell.fill.solid()
        cell.fill.fore_color.rgb = RGBColor(220, 220, 220)
        for p in cell.text_frame.paragraphs:
            p.font.bold = True
            p.font.size = Pt(12)

    for r_idx, row in enumerate(rows_data):
        for c_idx, val in enumerate(row):
            cell = table.cell(r_idx + 1, c_idx)
            cell.text = str(val)
            for p in cell.text_frame.paragraphs:
                p.font.size = Pt(11)


# SLIDE 5: Literature Survey - Idea 1
slide5 = prs.slides.add_slide(blank_layout)
create_header(
    slide5, "LITERATURE SURVEY — IDEA 1 (SMART BUG TRACKER)"
)
headers1 = [
    "SrNo.",
    "Title of the Paper",
    "Year",
    "Advantages",
    "Disadvantages",
    "Gap Identified",
]
rows1 = [
    [
        "1",
        "Deep Learning for Bug Deduplication",
        "2020",
        "CNNs for text feature extraction; outperforms TF-IDF.",
        "Text-only model; ignores logs and attachments.",
        "Fails on multimodal bug data.",
    ],
    [
        "2",
        "Amalgamated Sparse & Dense Retrievals",
        "2024",
        "Combines dense LLM embeddings with BM25 matching.",
        "High computational latency during DB scans.",
        "Lacks real-time in-flight interception.",
    ],
    [
        "3",
        "Two-Stage Hybrid Architecture for Bug Deduplication",
        "2025",
        "Vector search + XGBoost for quick filtering.",
        "Requires continual retraining as codebase grows.",
        "Passive approach; no proactive agentic warnings.",
    ],
    [
        "4",
        "Instruction-Tuned LLM Bug Triage",
        "2025",
        "High top-k hit rate (up to 75%).",
        "Top-1 exact accuracy remains low (~15%).",
        "Assumes static lists; misses dynamic workload.",
    ],
]
add_custom_table(slide5, rows1, headers1)


# SLIDE 6: Literature Survey - Ideas 2 & 3
slide6 = prs.slides.add_slide(blank_layout)
create_header(slide6, "LITERATURE SURVEY — IDEAS 2 & 3")
rows2 = [
    [
        "5",
        "Innovative Guardrails for Generative AI",
        "2025",
        "Reduces prompt injection and toxicity by >75%.",
        "Introduces latency into response processing.",
        "Focuses on API filtering without remediation.",
    ],
    [
        "6",
        "Understanding AI Guardrails: Concepts & Methods",
        "2025",
        "Categorizes risk domains (PII, bias, hallucination).",
        "High compute cost for multi-step evaluations.",
        "Lacks automated safer response rewriting.",
    ],
    [
        "7",
        "Intrusion Detection System Using Deep Learning",
        "2025",
        "High classification accuracy across CNN/LSTM.",
        "High training complexity on large network traces.",
        "Struggles with real-time zero-day detection.",
    ],
    [
        "8",
        "Deep Learning-based Intrusion Detection: Survey",
        "2025",
        "Detailed mapping from raw packets to attack classes.",
        "High false positive rate on benign traffic.",
        "Limited explainability for SOC analysts.",
    ],
]
add_custom_table(slide6, rows2, headers1)


# SLIDE 7: Proposed System - Idea 1
slide7 = prs.slides.add_slide(blank_layout)
create_header(
    slide7, "PROPOSED SYSTEM — SMART BUG TRACKER USING AGENTIC AI"
)
tb7 = slide7.shapes.add_textbox(
    Inches(0.8), Inches(1.8), Inches(11.5), Inches(5.0)
)
tf7 = tb7.text_frame
tf7.word_wrap = True

prop1 = [
    (
        "In-Flight Duplicate Interception",
        (
            "Checks dense vector embeddings against open tickets while"
            " authoring to warn users before submission."
        ),
    ),
    (
        "Dynamic Agentic Triage",
        (
            "Routes tickets autonomously by analyzing developer"
            " workload, shift schedules, and past commits."
        ),
    ),
    (
        "3-Bullet AI Summary",
        (
            "Condenses long comment threads, technical discussions, and log"
            " stack traces into 3 bullet points."
        ),
    ),
    (
        "RAG Debugging Assistant",
        (
            "Scans source code repositories to suggest probable root causes"
            " and candidate code fixes inline."
        ),
    ),
]

for title, desc in prop1:
    p = tf7.add_paragraph()
    p.text = f"• {title}: {desc}"
    p.font.size = Pt(14)
    p.space_after = Pt(12)


# SLIDE 8: Proposed System - Ideas 2 & 3
slide8 = prs.slides.add_slide(blank_layout)
create_header(slide8, "PROPOSED SYSTEM — IDEAS 2 & 3")
tb8 = slide8.shapes.add_textbox(
    Inches(0.8), Inches(1.8), Inches(11.5), Inches(5.0)
)
tf8 = tb8.text_frame
tf8.word_wrap = True

p = tf8.add_paragraph()
p.text = "Idea 2: Responsible Enterprise AI (Guardrail Evaluator)"
p.font.bold = True
p.font.size = Pt(16)
p.font.color.rgb = RGBColor(0, 51, 102)

p2 = tf8.add_paragraph()
p2.text = (
    "• Evaluates prompts & responses for unsafe content, bias, leaks, and"
    " hallucinations.\n• Outputs Pass/Fail status, risk score, highlighted text"
    " phrases, and safer response rewrites."
)
p2.font.size = Pt(14)

p = tf8.add_paragraph()
p.text = (
    "\nIdea 3: Deep Learning-based Network Intrusion Detection System"
)
p.font.bold = True
p.font.size = Pt(16)
p.font.color.rgb = RGBColor(0, 51, 102)

p2 = tf8.add_paragraph()
p2.text = (
    "• Processes NetFlow logs using sequential deep architectures"
    " (CNN-LSTM).\n• Classifies traffic into normal vs. attack categories"
    " (DDoS, Probe, Malware) with zero-day detection."
)
p2.font.size = Pt(14)


# SLIDE 9: Novelty
slide9 = prs.slides.add_slide(blank_layout)
create_header(slide9, "NOVELTY")
tb9 = slide9.shapes.add_textbox(
    Inches(0.8), Inches(1.8), Inches(11.5), Inches(5.0)
)
tf9 = tb9.text_frame
tf9.word_wrap = True

novelty = [
    (
        "Idea 1 (Smart Bug Tracker)",
        (
            "Proactive, in-flight duplicate interception and multi-agent"
            " collaboration with RAG-grounded patch generation."
        ),
    ),
    (
        "Idea 2 (Responsible AI Evaluator)",
        (
            "Active remediation engine that auto-generates safer rewritten"
            " responses rather than simply flagging outputs."
        ),
    ),
    (
        "Idea 3 (Deep Learning NIDS)",
        (
            "Dynamic temporal pattern learning reduces false alarms and flags"
            " zero-day threats without static rules."
        ),
    ),
]

for title, desc in novelty:
    p = tf9.add_paragraph()
    p.text = title
    p.font.bold = True
    p.font.size = Pt(16)
    p.font.color.rgb = RGBColor(0, 51, 102)

    p2 = tf9.add_paragraph()
    p2.text = f"• {desc}"
    p2.font.size = Pt(14)


# SLIDE 10: References
slide10 = prs.slides.add_slide(blank_layout)
create_header(slide10, "REFERENCES")
tb10 = slide10.shapes.add_textbox(
    Inches(0.8), Inches(1.8), Inches(11.5), Inches(5.0)
)
tf10 = tb10.text_frame
tf10.word_wrap = True

refs = [
    (
        "1. Anvik, J., Hiew, L., & Murphy, G. C. (2006). Who should fix this"
        " bug? ICSE, 361–370."
    ),
    (
        "2. Kukkar, A., et al. (2020). A deep learning approach for duplicate"
        " bug report detection. IEEE Access, 8, 17312-17325."
    ),
    (
        "3. Pikh, M. (2025). Two-Stage Hybrid Architecture for Real-Time"
        " Duplicate Bug Detection Using Dense Vector Embeddings. JSS."
    ),
    (
        "4. Kiashemshaki, M., et al. (2025). Instruction-Tuned Language Models"
        " for Constrained Automated Bug Triage. ACM TOSEM."
    ),
    (
        "5. MDPI Applied Sciences (2025). Innovative Guardrails for Generative"
        " AI: Designing an Intelligent Filter for Safe LLM Deployment."
    ),
    (
        "6. arXiv:2505.05810 (2025). Intrusion Detection System Using Deep"
        " Learning for Network Security."
    ),
]

for r in refs:
    p = tf10.add_paragraph()
    p.text = r
    p.font.size = Pt(12)
    p.space_after = Pt(6)


# SLIDE 11: Thank You
slide11 = prs.slides.add_slide(blank_layout)
tb11 = slide11.shapes.add_textbox(
    Inches(1.0), Inches(2.5), Inches(11.333), Inches(2.5)
)
tf11 = tb11.text_frame
p = tf11.paragraphs[0]
p.text = "Thank You"
p.font.bold = True
p.font.size = Pt(44)
p.alignment = PP_ALIGN.CENTER
p.font.color.rgb = RGBColor(0, 51, 102)

# Save presentation file
prs.save("Major_Project_Proposals.pptx")
print("Successfully generated Major_Project_Proposals.pptx!")