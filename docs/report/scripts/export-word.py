"""Export the combined BeautyShop Markdown using the formatting stated in the brief."""
from pathlib import Path
import re

from PIL import Image
from docx import Document
from docx.enum.style import WD_STYLE_TYPE
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

report = Path(__file__).resolve().parents[1]
document = Document()
document.core_properties.title = "Báo cáo đồ án BeautyShop"
document.core_properties.subject = "Website bán mỹ phẩm đa thương hiệu"
document.core_properties.author = "Nhóm BeautyShop"
document.core_properties.keywords = "BeautyShop, COD, đồ án"
section = document.sections[0]
section.page_width, section.page_height = Cm(21), Cm(29.7)
section.top_margin, section.bottom_margin = Cm(3), Cm(3)
section.left_margin, section.right_margin = Cm(3.5), Cm(2)
section.header_distance, section.footer_distance = Cm(1.4), Cm(1.4)
section.different_first_page_header_footer = True


def element(owner, tag, value=None):
    item = OxmlElement(tag)
    if value is not None:
        item.set(qn("w:val"), str(value))
    owner.append(item)
    return item


def format_style(style, size, bold=False):
    style.font.name = "Times New Roman"
    style.font.size = Pt(size)
    style.font.bold = bold
    style.font.color.rgb = RGBColor.from_string("111111")
    fonts = style.element.get_or_add_rPr().rFonts
    for attr in ("ascii","hAnsi","cs","eastAsia"):
        fonts.set(qn("w:"+attr), "Times New Roman")


normal = document.styles["Normal"]
format_style(normal, 13)
normal.paragraph_format.line_spacing = 1.25
normal.paragraph_format.space_after = Pt(6)
normal.paragraph_format.widow_control = True
for level, size in enumerate((17,15,14,13),1):
    style = document.styles[f"Heading {level}"]
    format_style(style,size,True)
    style.paragraph_format.space_before=Pt(12)
    style.paragraph_format.space_after=Pt(6)
    style.paragraph_format.keep_with_next=True
    style.paragraph_format.keep_together=True
for title,size,bold,before,after in (
        ("Report Figure",11,False,2,6),("Report Table",11,True,8,3),
        ("Report Cell",10.5,False,0,0),("Report Index",11,False,0,1),
        ("Cover Title",23,True,0,14),("Cover Subtitle",17,True,0,16),
        ("Report UC",14,True,12,6),("Report Screen",14,True,12,6),
        ("Report Detail",13,True,10,5)):
    style=document.styles.add_style(title,WD_STYLE_TYPE.PARAGRAPH)
    style.base_style=normal
    format_style(style,size,bold)
    fmt=style.paragraph_format
    fmt.space_before,fmt.space_after=Pt(before),Pt(after)
    fmt.line_spacing=1.1
    if title in ("Report Table","Report UC","Report Screen","Report Detail"):
        fmt.keep_with_next=True
    if title in ("Report UC","Report Screen","Report Detail"):
        element(style.element.get_or_add_pPr(),"w:outlineLvl",2 if title!="Report Detail" else 3)


def field(p, instruction, visible=""):
    element(p.add_run()._r,"w:fldChar").set(qn("w:fldCharType"),"begin")
    command=element(p.add_run()._r,"w:instrText")
    command.set(qn("xml:space"),"preserve")
    command.text=" "+instruction+" "
    element(p.add_run()._r,"w:fldChar").set(qn("w:fldCharType"),"separate")
    if visible:
        p.add_run(visible)
    element(p.add_run()._r,"w:fldChar").set(qn("w:fldCharType"),"end")


footer=section.footer.paragraphs[0]
footer.alignment=WD_ALIGN_PARAGRAPH.CENTER
field(footer,"PAGE")
element(document.settings.element,"w:updateFields","true")


def inline(p, contents):
    for token in re.split(r"(\*\*[^*]+\*\*|`[^`]+`|(?<!\*)\*[^*]+\*)",contents):
        if token.startswith("**") and token.endswith("**"):
            p.add_run(token[2:-2]).bold=True
        elif token.startswith("`") and token.endswith("`"):
            p.add_run(token[1:-1])
        elif token.startswith("*") and token.endswith("*"):
            p.add_run(token[1:-1]).italic=True
        elif token:
            p.add_run(token)
    return p


def paragraph(text, style=None):
    return inline(document.add_paragraph(style=style),text)


def table_row(line):
    return [s.strip().replace(r"\|","|") for s in re.split(r"(?<!\\)\|",line[1:-1])]


def word_table(raw):
    rows=[table_row(r) for i,r in enumerate(raw) if i!=1]
    columns=len(rows[0])
    table=document.add_table(rows=0,cols=columns)
    table.style="Table Grid"
    table.autofit=False
    weights={
        ("Bước",3):[0.12,0.43,0.45],
        ("Trường",2):[0.28,0.72],
        ("Cột",6):[0.20,0.15,0.10,0.14,0.23,0.18],
        ("Tên",5):[0.21,0.15,0.15,0.23,0.26],
        ("UC",4):[0.12,0.39,0.33,0.16],
        ("FR",5):[0.11,0.10,0.25,0.29,0.25],
        ("Mã",6):[0.11,0.15,0.15,0.12,0.23,0.24],
        ("Mã",5):[0.12,0.21,0.19,0.20,0.28],
    }.get((rows[0][0],columns),[1/columns]*columns)
    for j,w in enumerate(weights):
        table.columns[j].width=Cm(15.5*w)
    for i, values in enumerate(rows):
        row=table.add_row()
        props=row._tr.get_or_add_trPr()
        element(props,"w:cantSplit")
        if i==0:
            element(props,"w:tblHeader")
        for j,(cell,value) in enumerate(zip(row.cells,values)):
            cell.width=Cm(15.5*weights[j])
            p=cell.paragraphs[0]
            p.style="Report Cell"
            if i==0:
                shade=element(cell._tc.get_or_add_tcPr(),"w:shd")
                shade.set(qn("w:fill"),"E8EEF5")
            inline(p,value)
            if i==0:
                for run in p.runs:
                    run.bold=True


def figure(caption, relative):
    path=report/relative
    p=document.add_paragraph()
    p.alignment=WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.keep_with_next=True
    p.paragraph_format.space_before=Pt(4)
    p.paragraph_format.space_after=Pt(0)
    with Image.open(path) as bitmap:
        w,h=bitmap.size
        width=min(15.1, 9.7*w/h) if "screenshots/" in relative else min(15.1, 8.5*w/h)
    image=p.add_run().add_picture(str(path),width=Cm(width))
    image._inline.docPr.set("descr",caption)
    cap=paragraph(caption,"Report Figure")
    cap.alignment=WD_ALIGN_PARAGRAPH.CENTER


lines=(report/"BAO_CAO_TONG_HOP.md").read_text(encoding="utf-8").splitlines()
start=lines.index("# LỜI MỞ ĐẦU")
cover=document.add_paragraph(lines[0][2:],style="Cover Title")
cover.alignment=WD_ALIGN_PARAGRAPH.CENTER
cover.paragraph_format.space_before=Pt(150)
subtitle=document.add_paragraph(lines[2][3:],style="Cover Subtitle")
subtitle.alignment=WD_ALIGN_PARAGRAPH.CENTER
for line in lines[4:lines.index("# MỤC LỤC")]:
    if line:
        p=paragraph(line)
        p.alignment=WD_ALIGN_PARAGRAPH.CENTER

instructions={
    "MỤC LỤC":'TOC \\o "1-4" \\h \\z',
    "DANH MỤC CÁC HÌNH VẼ":'TOC \\t "Report Figure,1" \\h',
    "DANH MỤC CÁC BẢNG BIỂU":'TOC \\t "Report Table,1" \\h',
}
for name,command in instructions.items():
    i=lines.index("# "+name)
    c=paragraph(name,"Cover Subtitle")
    c.paragraph_format.page_break_before=True
    items=[]
    for line in lines[i+1:start]:
        if line.startswith("# "):
            break
        if line.startswith("- "):
            items.append(line[2:])
    # The field has a visible cached list until Word paginates and replaces it.
    first=document.add_paragraph(style="Report Index")
    begin=element(first.add_run()._r,"w:fldChar")
    begin.set(qn("w:fldCharType"),"begin")
    inst=element(first.add_run()._r,"w:instrText")
    inst.set(qn("xml:space"),"preserve")
    inst.text=" "+command+" "
    element(first.add_run()._r,"w:fldChar").set(qn("w:fldCharType"),"separate")
    for index,item in enumerate(items):
        paragraph_item=first if index==0 else document.add_paragraph(style="Report Index")
        paragraph_item.add_run(item)
    element(paragraph_item.add_run()._r,"w:fldChar").set(qn("w:fldCharType"),"end")

i=start
while i<len(lines):
    line=lines[i]
    if not line:
        i+=1
        continue
    if line.startswith("|"):
        j=i
        while i<len(lines) and lines[i].startswith("|"):
            i+=1
        word_table(lines[j:i])
        continue
    image=re.fullmatch(r"!\[([^\]]+)\]\(([^)]+)\)",line)
    heading=re.match(r"^(#{1,4}) (.*)",line)
    if image:
        figure(*image.groups())
    elif heading:
        level=len(heading[1])
        name=heading[2]
        sty = ("Report UC" if name.startswith("UC-") else
               "Report Screen" if name.startswith("MH-") else
               "Report Detail" if level==4 and not re.match(r"3\.5\.1\.[12] ",name) else f"Heading {level}")
        p=paragraph(name,sty)
        if level==1:
            p.paragraph_format.page_break_before=True
    elif line.startswith("**Bảng ") and line.endswith("**"):
        paragraph(line[2:-2],"Report Table")
    elif line.startswith("- "):
        paragraph("• "+line[2:])
    else:
        paragraph(line)
    i+=1

document.save(report/"BAO_CAO_TONG_HOP.docx")
print(f"DOCX: {len(document.paragraphs)} paragraphs, {len(document.tables)} tables, {len(document.inline_shapes)} figures")
