import os
from reportlab.lib.pagesizes import letter
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, Image, KeepTogether, PageBreak
)
from reportlab.pdfgen import canvas

class NumberedCanvas(canvas.Canvas):
    def __init__(self, *args, **kwargs):
        super(NumberedCanvas, self).__init__(*args, **kwargs)
        self._saved_page_states = []

    def showPage(self):
        self._saved_page_states.append(dict(self.__dict__))
        self._startPage()

    def save(self):
        num_pages = len(self._saved_page_states)
        for state in self._saved_page_states:
            self.__dict__.update(state)
            self.draw_page_decorations(num_pages)
            super(NumberedCanvas, self).showPage()
        super(NumberedCanvas, self).save()

    def draw_page_decorations(self, page_count):
        self.saveState()
        self.setFont("Helvetica", 8)
        self.setFillColor(colors.HexColor("#555555"))
        
        # Header (on pages after the first)
        if self._pageNumber > 1:
            self.drawString(45, 11 * 72 - 32, "FCAI Cairo University | CS241: Operating System – 1 | Assignment 2 Report")
            self.drawRightString(8.5 * 72 - 45, 11 * 72 - 32, "Cloud-Cluster CPU Scheduling")
            self.setStrokeColor(colors.HexColor("#D0D7DE"))
            self.setLineWidth(0.5)
            self.line(45, 11 * 72 - 36, 8.5 * 72 - 45, 11 * 72 - 36)

        # Footer (on all pages)
        self.setStrokeColor(colors.HexColor("#D0D7DE"))
        self.setLineWidth(0.5)
        self.line(45, 38, 8.5 * 72 - 45, 38)
        self.drawString(45, 26, "Group 6 | Eng. Randa Aymen | IDs: 20246094, 20246121, 20246155, 20246040, 20246095")
        page_text = f"Page {self._pageNumber} of {page_count}"
        self.drawRightString(8.5 * 72 - 45, 26, page_text)
        self.restoreState()

def build_pdf():
    base_dir = os.path.dirname(os.path.abspath(__file__))
    pdf_path = os.path.join(base_dir, "A2_Report_Scheduling_G6.pdf")
    fig_dir = os.path.join(base_dir, "figures")

    doc = SimpleDocTemplate(
        pdf_path,
        pagesize=letter,
        leftMargin=45,
        rightMargin=45,
        topMargin=42,
        bottomMargin=45
    )

    styles = getSampleStyleSheet()

    title_style = ParagraphStyle(
        'DocTitle',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=18,
        leading=22,
        textColor=colors.HexColor('#162D4A'),
        alignment=1,
        spaceAfter=4
    )

    subtitle_style = ParagraphStyle(
        'DocSubtitle',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=10,
        leading=13,
        textColor=colors.HexColor('#334E68'),
        alignment=1,
        spaceAfter=10
    )

    h1_style = ParagraphStyle(
        'Heading1_Custom',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=12,
        leading=15,
        textColor=colors.HexColor('#0F3C68'),
        spaceBefore=8,
        spaceAfter=4,
        keepWithNext=True
    )

    body_style = ParagraphStyle(
        'Body_Custom',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=8.5,
        leading=11.5,
        textColor=colors.HexColor('#222222'),
        spaceAfter=4
    )

    table_cell_style = ParagraphStyle(
        'TableCell',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=7,
        leading=8.5,
        textColor=colors.HexColor('#222222'),
        alignment=1
    )

    table_header_style = ParagraphStyle(
        'TableHeader',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=7.2,
        leading=9,
        textColor=colors.white,
        alignment=1
    )

    story = []

    # ================= PAGE 1 =================
    story.append(Paragraph("Faculty of Computers and Artificial Intelligence – Cairo University", subtitle_style))
    story.append(Paragraph("Assignment 2: Cloud-Cluster CPU Scheduling", title_style))
    story.append(Paragraph("Preemptive Shortest-Job First (SJF) & Adaptive Container Scheduler (ACS) | CS241: Operating System – 1", subtitle_style))

    # Meta Table
    meta_data = [
        [Paragraph("<b>Group:</b> Group 6", body_style), Paragraph("<b>Teaching Assistant:</b> Eng. Randa Aymen", body_style)],
        [Paragraph("<b>Team Members:</b> 20246094, 20246121, 20246155, 20246040, 20246095", body_style), Paragraph("<b>Language & Environment:</b> Java 25 & Swing GUI", body_style)]
    ]
    meta_table = Table(meta_data, colWidths=[260, 262])
    meta_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), colors.HexColor('#F0F4F8')),
        ('BOX', (0,0), (-1,-1), 1, colors.HexColor('#BCCCDC')),
        ('VALIGN', (0,0), (-1,-1), 'MIDDLE'),
        ('TOPPADDING', (0,0), (-1,-1), 3),
        ('BOTTOMPADDING', (0,0), (-1,-1), 3),
        ('LEFTPADDING', (0,0), (-1,-1), 8),
        ('RIGHTPADDING', (0,0), (-1,-1), 8),
    ]))
    story.append(meta_table)
    story.append(Spacer(1, 6))

    story.append(Paragraph("1. System Architecture & Schedulers Overview", h1_style))
    story.append(Paragraph(
        "Modern cloud environments execute a heterogeneous mix of containerized workloads. Interactive services "
        "(web API gateways, microservices) require sub-second response times, while batch workloads (PyTorch training, "
        "backups) require sustained CPU throughput. This project implements two full schedulers in Java:<br/>"
        "• <b>Preemptive Shortest-Job First (SJF / SRTF):</b> Always executes the process with shortest remaining burst. "
        "A newly arriving job preempts the active process if remaining burst is strictly lower. Context switching (CS) is accurately integrated.<br/>"
        "• <b>Adaptive Container Scheduler (ACS):</b> A 3-tier hybrid scheduler:<br/>"
        "&nbsp;&nbsp;1. <i>Tier 1 (Round Robin):</i> All new processes enter RR with static quantum Q for rapid initial responsiveness.<br/>"
        "&nbsp;&nbsp;2. <i>Tier 2 (Batch Queue):</i> Tasks consuming entire quantum without finishing are flagged as CPU-bound batch jobs and demoted to a non-preemptive priority queue (cannot be preempted once running in this tier).<br/>"
        "&nbsp;&nbsp;3. <i>Tier 3 (Starvation Prevention via Aging):</i> Boosts priority of waiting Tier 2 processes over time: "
        "<i>Effective Priority = Initial Priority − floor(WaitTime / AgingInterval)</i>.",
        body_style
    ))
    story.append(Spacer(1, 6))

    story.append(Paragraph("2. Test Case 1: Specification Verification (Q = 3, CS = 0)", h1_style))
    story.append(Paragraph(
        "<b>Inputs:</b> P1 (Arrival: 0, Burst: 4, Priority: 2), P2 (Arrival: 1, Burst: 7, Priority: 3), P3 (Arrival: 3, Burst: 2, Priority: 1).", body_style
    ))

    tc1_trace = [
        [Paragraph("Time", table_header_style), Paragraph("Task", table_header_style), Paragraph("Action / Execution Details", table_header_style), Paragraph("Tier 1 Queue (Round Robin)", table_header_style), Paragraph("Tier 2 Queue (Priority & Aging)", table_header_style)],
        [Paragraph("0", table_cell_style), Paragraph("P1", table_cell_style), Paragraph("Runs P1 (rem: 4)", table_cell_style), Paragraph("P1 (rem: 4, Pri: 2)", table_cell_style), Paragraph("[Empty]", table_cell_style)],
        [Paragraph("1", table_cell_style), Paragraph("P1", table_cell_style), Paragraph("P2 arrives. P1 continues (rem: 3)", table_cell_style), Paragraph("P2 (rem: 7, Pri: 3)", table_cell_style), Paragraph("[Empty]", table_cell_style)],
        [Paragraph("2", table_cell_style), Paragraph("P1", table_cell_style), Paragraph("Runs P1 (rem: 2)", table_cell_style), Paragraph("P2 (rem: 7, Pri: 3)", table_cell_style), Paragraph("[Empty]", table_cell_style)],
        [Paragraph("3", table_cell_style), Paragraph("P2", table_cell_style), Paragraph("P1 quantum expires (demoted). P3 arrives. P2 runs", table_cell_style), Paragraph("P2 (rem: 7, Pri: 3), P3 (rem: 2, Pri: 1)", table_cell_style), Paragraph("P1 (rem: 1, Pri: 2)", table_cell_style)],
        [Paragraph("4-5", table_cell_style), Paragraph("P2", table_cell_style), Paragraph("Runs P2 (rem: 6, then 5)", table_cell_style), Paragraph("P3 (rem: 2, Pri: 1)", table_cell_style), Paragraph("P1 (rem: 1, Pri: 2)", table_cell_style)],
        [Paragraph("6", table_cell_style), Paragraph("P3", table_cell_style), Paragraph("P2 quantum expires (demoted). P3 runs", table_cell_style), Paragraph("P3 (rem: 2, Pri: 1)", table_cell_style), Paragraph("P1 (rem: 1, Pri: 2), P2 (rem: 4, Pri: 3)", table_cell_style)],
        [Paragraph("7", table_cell_style), Paragraph("P3", table_cell_style), Paragraph("Runs P3 (rem: 1)", table_cell_style), Paragraph("[Empty]", table_cell_style), Paragraph("P1 (rem: 1, Pri: 1), P2 (rem: 4, Pri: 3)", table_cell_style)],
        [Paragraph("8", table_cell_style), Paragraph("P1", table_cell_style), Paragraph("P3 completes. T1 empty. P1 chosen from T2 (Pri 1 < 3)", table_cell_style), Paragraph("[Empty]", table_cell_style), Paragraph("P1 (rem: 1, Pri: 1), P2 (rem: 4, Pri: 3)", table_cell_style)],
        [Paragraph("9-12", table_cell_style), Paragraph("P2", table_cell_style), Paragraph("P1 completes at 9. P2 runs non-preemptively to finish at 13", table_cell_style), Paragraph("[Empty]", table_cell_style), Paragraph("P2 (rem: 4, Pri: 3)", table_cell_style)],
    ]
    t_tc1 = Table(tc1_trace, colWidths=[35, 30, 197, 130, 130])
    t_tc1.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor('#1D5F8A')),
        ('GRID', (0,0), (-1,-1), 0.5, colors.HexColor('#CBD5E1')),
        ('VALIGN', (0,0), (-1,-1), 'MIDDLE'),
        ('ROWBACKGROUNDS', (0,1), (-1,-1), [colors.white, colors.HexColor('#F8FAFC')]),
        ('TOPPADDING', (0,0), (-1,-1), 2),
        ('BOTTOMPADDING', (0,0), (-1,-1), 2),
    ]))
    story.append(t_tc1)
    story.append(Spacer(1, 4))

    tc1_metrics = [
        [Paragraph("Process", table_header_style), Paragraph("Arrival Time", table_header_style), Paragraph("Burst Time", table_header_style), Paragraph("Initial Priority", table_header_style), Paragraph("Response Time", table_header_style), Paragraph("Finish Time", table_header_style), Paragraph("Turnaround Time", table_header_style), Paragraph("Waiting Time", table_header_style)],
        [Paragraph("P1", table_cell_style), Paragraph("0", table_cell_style), Paragraph("4", table_cell_style), Paragraph("2", table_cell_style), Paragraph("0", table_cell_style), Paragraph("9", table_cell_style), Paragraph("9", table_cell_style), Paragraph("5", table_cell_style)],
        [Paragraph("P2", table_cell_style), Paragraph("1", table_cell_style), Paragraph("7", table_cell_style), Paragraph("3", table_cell_style), Paragraph("2", table_cell_style), Paragraph("13", table_cell_style), Paragraph("12", table_cell_style), Paragraph("5", table_cell_style)],
        [Paragraph("P3", table_cell_style), Paragraph("3", table_cell_style), Paragraph("2", table_cell_style), Paragraph("1", table_cell_style), Paragraph("3", table_cell_style), Paragraph("8", table_cell_style), Paragraph("5", table_cell_style), Paragraph("3", table_cell_style)],
    ]
    t_tc1_m = Table(tc1_metrics, colWidths=[55, 66, 66, 66, 66, 66, 66, 71])
    t_tc1_m.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor('#2E7D32')),
        ('GRID', (0,0), (-1,-1), 0.5, colors.HexColor('#CBD5E1')),
        ('VALIGN', (0,0), (-1,-1), 'MIDDLE'),
        ('ROWBACKGROUNDS', (0,1), (-1,-1), [colors.white, colors.HexColor('#F8FAFC')]),
        ('TOPPADDING', (0,0), (-1,-1), 2),
        ('BOTTOMPADDING', (0,0), (-1,-1), 2),
    ]))
    story.append(t_tc1_m)
    story.append(Paragraph(
        "<b>Average Turnaround Time:</b> (9 + 12 + 5)/3 = <b>8.67</b> &nbsp;|&nbsp; "
        "<b>Average Waiting Time:</b> (5 + 5 + 3)/3 = <b>4.33</b> &nbsp;|&nbsp; "
        "<b>CPU Utilization:</b> <b>100.00%</b> (100% exact match with specification)", body_style
    ))

    # ================= PAGE 2 =================
    story.append(PageBreak())
    story.append(Paragraph("3. Test Case 2: Context Switching & Aging Verification (Q = 3, CS = 1, Aging = 4)", h1_style))
    story.append(Paragraph(
        "<b>Inputs:</b> P1 (Arrival: 0, Burst: 5, Priority: 4), P2 (Arrival: 1, Burst: 6, Priority: 2), P3 (Arrival: 4, Burst: 4, Priority: 3). "
        "Context Switch CS = 1. Demonstrates non-preemptive batch execution and dynamic aging progression in Tier 2.", body_style
    ))

    tc2_trace = [
        [Paragraph("Time", table_header_style), Paragraph("Task", table_header_style), Paragraph("Action / Context Switch", table_header_style), Paragraph("Tier 1 Queue", table_header_style), Paragraph("Tier 2 Queue (Aging Calculations)", table_header_style)],
        [Paragraph("0-2", table_cell_style), Paragraph("P1", table_cell_style), Paragraph("Runs P1 (rem: 5, 4, 3). P2 arrives at T=1", table_cell_style), Paragraph("P2 (rem: 6, Pri: 2)", table_cell_style), Paragraph("[Empty]", table_cell_style)],
        [Paragraph("3", table_cell_style), Paragraph("CS", table_cell_style), Paragraph("Context switch saves P1 and loads P2", table_cell_style), Paragraph("P2 (rem: 6, Pri: 2)", table_cell_style), Paragraph("P1 (rem: 2, Pri: 4 entered at T=3)", table_cell_style)],
        [Paragraph("4-6", table_cell_style), Paragraph("P2", table_cell_style), Paragraph("Runs P2 (rem: 6, 5, 4). P3 arrives at T=4", table_cell_style), Paragraph("P3 (rem: 4, Pri: 3)", table_cell_style), Paragraph("P1 (rem: 2, Pri: 4)", table_cell_style)],
        [Paragraph("7", table_cell_style), Paragraph("CS", table_cell_style), Paragraph("Context switch saves P2 and loads P3", table_cell_style), Paragraph("P3 (rem: 4, Pri: 3)", table_cell_style), Paragraph("P1 (rem: 2, Pri: 3), P2 (rem: 3, Pri: 2 entered at T=7)", table_cell_style)],
        [Paragraph("8-10", table_cell_style), Paragraph("P3", table_cell_style), Paragraph("Runs P3 (rem: 4, 3, 2)", table_cell_style), Paragraph("[Empty]", table_cell_style), Paragraph("P1 (rem: 2, Pri: 3), P2 (rem: 3, Pri: 2)", table_cell_style)],
        [Paragraph("11", table_cell_style), Paragraph("CS", table_cell_style), Paragraph("P3 demoted. Tier 1 empty! Selects highest Tier 2 priority", table_cell_style), Paragraph("[Empty]", table_cell_style), Paragraph("P1: wait 8 -> 4-2=2 | P2: wait 4 -> 2-1=1 | P3: wait 0 -> 3-0=3.<br/><b>P2 Selected!</b>", table_cell_style)],
        [Paragraph("12-14", table_cell_style), Paragraph("P2", table_cell_style), Paragraph("P2 runs non-preemptively (rem: 3, 2, 1). Finishes at 15", table_cell_style), Paragraph("[Empty]", table_cell_style), Paragraph("P1 (rem: 2, Pri: 2), P3 (rem: 1, Pri: 3)", table_cell_style)],
        [Paragraph("15", table_cell_style), Paragraph("CS", table_cell_style), Paragraph("Context switch loads P1. Re-evaluates Tier 2 aging", table_cell_style), Paragraph("[Empty]", table_cell_style), Paragraph("P1: wait 12 -> 4-3=1 | P3: wait 4 -> 3-1=2.<br/><b>P1 Selected!</b>", table_cell_style)],
        [Paragraph("16-17", table_cell_style), Paragraph("P1", table_cell_style), Paragraph("Runs P1 (rem: 2, 1). Finishes at T=18", table_cell_style), Paragraph("[Empty]", table_cell_style), Paragraph("P3 (rem: 1, Pri: 2)", table_cell_style)],
        [Paragraph("18", table_cell_style), Paragraph("CS", table_cell_style), Paragraph("Context switch loads P3", table_cell_style), Paragraph("[Empty]", table_cell_style), Paragraph("P3: wait 7 -> 3-1=2. <b>P3 Selected!</b>", table_cell_style)],
        [Paragraph("19", table_cell_style), Paragraph("P3", table_cell_style), Paragraph("Runs P3 (rem: 1). Finishes at T=20", table_cell_style), Paragraph("[Empty]", table_cell_style), Paragraph("[Empty]", table_cell_style)],
    ]
    t_tc2 = Table(tc2_trace, colWidths=[35, 30, 197, 100, 160])
    t_tc2.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor('#1D5F8A')),
        ('GRID', (0,0), (-1,-1), 0.5, colors.HexColor('#CBD5E1')),
        ('VALIGN', (0,0), (-1,-1), 'MIDDLE'),
        ('ROWBACKGROUNDS', (0,1), (-1,-1), [colors.white, colors.HexColor('#F8FAFC')]),
        ('TOPPADDING', (0,0), (-1,-1), 2),
        ('BOTTOMPADDING', (0,0), (-1,-1), 2),
    ]))
    story.append(t_tc2)
    story.append(Spacer(1, 4))

    tc2_metrics = [
        [Paragraph("Process", table_header_style), Paragraph("Arrival Time", table_header_style), Paragraph("Burst Time", table_header_style), Paragraph("Initial Priority", table_header_style), Paragraph("Response Time", table_header_style), Paragraph("Finish Time", table_header_style), Paragraph("Turnaround Time", table_header_style), Paragraph("Waiting Time", table_header_style)],
        [Paragraph("P1", table_cell_style), Paragraph("0", table_cell_style), Paragraph("5", table_cell_style), Paragraph("4", table_cell_style), Paragraph("0", table_cell_style), Paragraph("18", table_cell_style), Paragraph("18", table_cell_style), Paragraph("13", table_cell_style)],
        [Paragraph("P2", table_cell_style), Paragraph("1", table_cell_style), Paragraph("6", table_cell_style), Paragraph("2", table_cell_style), Paragraph("3", table_cell_style), Paragraph("15", table_cell_style), Paragraph("14", table_cell_style), Paragraph("8", table_cell_style)],
        [Paragraph("P3", table_cell_style), Paragraph("4", table_cell_style), Paragraph("4", table_cell_style), Paragraph("3", table_cell_style), Paragraph("4", table_cell_style), Paragraph("20", table_cell_style), Paragraph("16", table_cell_style), Paragraph("12", table_cell_style)],
    ]
    t_tc2_m = Table(tc2_metrics, colWidths=[55, 66, 66, 66, 66, 66, 66, 71])
    t_tc2_m.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor('#2E7D32')),
        ('GRID', (0,0), (-1,-1), 0.5, colors.HexColor('#CBD5E1')),
        ('VALIGN', (0,0), (-1,-1), 'MIDDLE'),
        ('ROWBACKGROUNDS', (0,1), (-1,-1), [colors.white, colors.HexColor('#F8FAFC')]),
        ('TOPPADDING', (0,0), (-1,-1), 2),
        ('BOTTOMPADDING', (0,0), (-1,-1), 2),
    ]))
    story.append(t_tc2_m)
    story.append(Paragraph(
        "<b>Average Turnaround Time:</b> (18 + 14 + 16)/3 = <b>16.00</b> &nbsp;|&nbsp; "
        "<b>Average Waiting Time:</b> (13 + 8 + 12)/3 = <b>11.00</b> &nbsp;|&nbsp; "
        "<b>CPU Utilization:</b> 15/20 = <b>75.00%</b> (Exactly matches specification)", body_style
    ))
    story.append(Spacer(1, 6))

    story.append(Paragraph("<b>Aging Mechanism Calculation Proof:</b>", body_style))
    story.append(Paragraph(
        "• <b>At T=11:</b> P1 waited 8 units (T=3 to 11): floor(8/4) = 2 -> Effective Priority = 4 - 2 = 2.<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;P2 waited 4 units (T=7 to 11): floor(4/4) = 1 -> Effective Priority = 2 - 1 = 1.<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;P3 waited 0 units (T=11 to 11): floor(0/4) = 0 -> Effective Priority = 3 - 0 = 3.<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;<b>Selection:</b> P2 has highest priority (1 < 2 < 3) and is scheduled for execution.<br/>"
        "• <b>At T=15:</b> P1 waited 12 units (T=3 to 15): floor(12/4) = 3 -> Effective Priority = 4 - 3 = 1.<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;P3 waited 4 units (T=11 to 15): floor(4/4) = 1 -> Effective Priority = 3 - 1 = 2.<br/>"
        "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;<b>Selection:</b> P1 has highest priority (1 < 2) and is scheduled for execution.<br/>"
        "• <b>At T=18:</b> P3 waited 7 units (T=11 to 18): floor(7/4) = 1 -> Effective Priority = 3 - 1 = 2. Scheduled and completes at T=20.", body_style
    ))

    # ================= PAGE 3 =================
    story.append(PageBreak())
    story.append(Paragraph("4. Experimental Analysis: Relation Between CS, Q, Waiting Time & Turnaround Time", h1_style))
    story.append(Paragraph(
        "To satisfy Requirement 3, a complete parameter grid of Quantum values (Q in [1, 8]) and Context Switching costs "
        "(CS in {0, 1, 2, 3}) was simulated. The resulting relationships are illustrated below:",
        body_style
    ))

    wt_img_path = os.path.join(fig_dir, "cs_q_waiting_time.png")
    if os.path.exists(wt_img_path):
        story.append(Image(wt_img_path, width=520, height=195))
        story.append(Spacer(1, 4))

    tt_img_path = os.path.join(fig_dir, "cs_q_turnaround_time.png")
    if os.path.exists(tt_img_path):
        story.append(Image(tt_img_path, width=520, height=195))
        story.append(Spacer(1, 4))

    story.append(Paragraph(
        "<b>In-Depth Discussion of Experimental Trends:</b><br/>"
        "<b>1. Linear Overhead of Context Switching:</b> Increasing CS from 0 to 3 units monotonically increases both average "
        "waiting time and turnaround time across all quantum values. Because context switches represent non-productive CPU overhead, "
        "each switch delays all subsequent tasks in the queue.<br/>"
        "<b>2. Pathological Small Quantum Behavior (Q = 1, 2):</b> When quantum is smaller than typical container burst times, "
        "processes repeatedly exhaust their quantum. In the presence of context switching (CS >= 1), this produces thrashing, "
        "sharply inflating turnaround time (e.g., reaching 19.33 units at Q=1, CS=3).<br/>"
        "<b>3. Optimal Quantum Tuning:</b> In mixed workloads, setting Q between 3 and 5 achieves the ideal balance: "
        "it is large enough to allow interactive containers to finish without demotion, yet small enough to rapidly identify "
        "and demote heavy batch tasks into Tier 2.", body_style
    ))

    # ================= PAGE 4 =================
    story.append(PageBreak())
    story.append(Paragraph("5. Discussion of Trade-Offs: ACS Tier 2 Demotion (CPU Utilization vs Response Time)", h1_style))
    story.append(Paragraph(
        "Requirement 3 explicitly tasks us with discussing the trade-offs of the ACS algorithm's Tier 2 demotion. "
        "How does this impact CPU utilization versus Response Time?", body_style
    ))

    util_img_path = os.path.join(fig_dir, "cpu_util_vs_response_time.png")
    if os.path.exists(util_img_path):
        story.append(Image(util_img_path, width=470, height=270))
        story.append(Spacer(1, 6))

    story.append(Paragraph(
        "<b>Comprehensive Trade-Off Analysis:</b><br/>"
        "• <b>Maximizing CPU Utilization via Non-Preemptive Batch Execution:</b><br/>"
        "When a task exhausts its Tier 1 quantum, it is categorized as a CPU-bound batch job (e.g. model training). "
        "Moving it to Tier 2 and running it <i>non-preemptively</i> is a profound architectural decision: once a batch job starts, "
        "it runs to completion. This eliminates mid-burst context switches, instruction pipeline stalls, and CPU cache invalidation. "
        "As plotted in the chart above, CPU utilization rises from 74% up to 87%+ as quantum and batch stability increase.<br/>"
        "• <b>Response Time Impact on Interactive Jobs:</b><br/>"
        "Tier 1 guarantees that every newly arrived container receives an immediate time slice (Q). For short interactive jobs, "
        "Response Time = Waiting Time before first dispatch, which is bounded by <i>(number of tasks ahead in Tier 1) * (Q + CS)</i>. "
        "However, because Tier 2 is non-preemptive, if a newly arriving interactive container arrives while a heavy batch job is executing, "
        "it must wait for that batch job to complete its service time before gaining the CPU. Fortunately, Tier 1 maintains strict priority "
        "over Tier 2 at dispatch time, ensuring the interactive task runs next ahead of all waiting batch containers.<br/>"
        "• <b>The Starvation Risk & Tier 3 Aging Solution:</b><br/>"
        "A purely non-preemptive priority queue without aging would suffer from severe starvation: lower-priority batch tasks could sit "
        "in the ready queue indefinitely while higher-priority tasks execute. Tier 3's aging formula resolves this by continuously improving "
        "waiting processes' priority, guaranteeing bounded wait times and starvation-free scheduling.", body_style
    ))

    # ================= PAGE 5 =================
    story.append(PageBreak())
    story.append(Paragraph("6. Algorithm Comparison: Preemptive SJF vs Adaptive Container Scheduler (ACS)", h1_style))

    comp_img_path = os.path.join(fig_dir, "sjf_vs_acs_comparison.png")
    if os.path.exists(comp_img_path):
        story.append(Image(comp_img_path, width=470, height=210))
        story.append(Spacer(1, 4))

    comp_table_data = [
        [Paragraph("Feature / Metric", table_header_style), Paragraph("Preemptive Shortest-Job First (SJF)", table_header_style), Paragraph("Adaptive Container Scheduler (ACS)", table_header_style)],
        [Paragraph("Optimality Criterion", table_cell_style), Paragraph("Provably minimizes Average Waiting Time", table_cell_style), Paragraph("Optimizes mixed interactive/batch throughput & responsiveness", table_cell_style)],
        [Paragraph("Context Switch Overhead", table_cell_style), Paragraph("High vulnerability to preemption churn when short jobs arrive", table_cell_style), Paragraph("Bounded in Tier 1; Zero mid-burst preemption in Tier 2", table_cell_style)],
        [Paragraph("Interactive Response Time", table_cell_style), Paragraph("Poor for medium jobs if longer than newly arriving short jobs", table_cell_style), Paragraph("Guaranteed initial CPU slice (Q) for all new tasks", table_cell_style)],
        [Paragraph("Starvation Risk", table_cell_style), Paragraph("Severe starvation for long batch jobs unless external aging added", table_cell_style), Paragraph("Immune to starvation due to built-in Tier 3 Aging mechanism", table_cell_style)],
        [Paragraph("Runtime Practicality", table_cell_style), Paragraph("Requires exact knowledge of future CPU bursts (infeasible in prod)", table_cell_style), Paragraph("100% practical; dynamically classifies jobs via quantum exhaustion", table_cell_style)],
    ]
    t_comp = Table(comp_table_data, colWidths=[120, 201, 201])
    t_comp.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor('#0F3C68')),
        ('GRID', (0,0), (-1,-1), 0.5, colors.HexColor('#CBD5E1')),
        ('VALIGN', (0,0), (-1,-1), 'MIDDLE'),
        ('ROWBACKGROUNDS', (0,1), (-1,-1), [colors.white, colors.HexColor('#F8FAFC')]),
        ('TOPPADDING', (0,0), (-1,-1), 2),
        ('BOTTOMPADDING', (0,0), (-1,-1), 2),
    ]))
    story.append(t_comp)
    story.append(Spacer(1, 6))

    story.append(Paragraph("7. Bonus Feature: Full Graphical User Interface (GUI)", h1_style))
    story.append(Paragraph(
        "To satisfy the 1-mark bonus requirement, an interactive Java Swing GUI (<b>SimulatorGUI.java</b>) was engineered:<br/>"
        "• <b>Visual Gantt Timeline:</b> Custom-painted 2D timeline with distinct color coding per container, highlighted context-switch blocks, and precise time boundary ticks.<br/>"
        "• <b>Interactive Process Management:</b> Add, remove, edit, and load preset test cases (Test Case 1, 2, Mixed Cloud, Starvation benchmark).<br/>"
        "• <b>Demotion Matrix Inspector:</b> Dedicated tab displaying real-time queue states of Tier 1, Tier 2, and explicit mathematical aging evaluations.<br/>"
        "• <b>Live Parameter Sensitivity Matrix:</b> Computes a dynamic multi-parameter performance grid inside the GUI.<br/>"
        "• <b>Headless & CLI Compatibility:</b> Full support for command-line batch execution via flags (<code>--test1</code>, <code>--test2</code>, <code>--all</code>).",
        body_style
    ))
    story.append(Spacer(1, 6))

    story.append(Paragraph("8. Conclusion", h1_style))
    story.append(Paragraph(
        "This project successfully simulated cloud-cluster scheduling dynamics under mixed workloads. While Preemptive SJF provides "
        "theoretical waiting time optimality, its dependency on unobservable future burst times and preemption vulnerability limit its real-world "
        "cluster use. The Adaptive Container Scheduler (ACS) provides a robust, production-ready compromise: combining Round Robin for responsive interactive "
        "services with non-preemptive priority batch queues and dynamic aging to achieve high throughput, fairness, and zero starvation.", body_style
    ))

    doc.build(story, canvasmaker=NumberedCanvas)
    print(f"Report successfully built at: {pdf_path}")

if __name__ == '__main__':
    build_pdf()
