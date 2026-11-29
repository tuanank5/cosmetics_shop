"""Paginated fallback using the same report source when Word automation is unavailable."""
from html import escape
from pathlib import Path
import re
import sys

from PIL import Image as PILImage
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import cm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (
    Image, KeepTogether, LongTable, PageBreak, Paragraph, SimpleDocTemplate, Spacer, TableStyle,
)
from reportlab.platypus.tableofcontents import TableOfContents

report = Path(__file__).resolve().parents[1]
output = Path(sys.argv[1]) if len(sys.argv)>1 else report/"BAO_CAO_TONG_HOP.pdf"
font_dir = Path("C:/Windows/Fonts")
for alias,name in (("TNR","times.ttf"),("TNR-bold","timesbd.ttf"),
                   ("TNR-italic","timesi.ttf"),("TNR-bolditalic","timesbi.ttf")):
    pdfmetrics.registerFont(TTFont(alias,str(font_dir/name)))
pdfmetrics.registerFontFamily("TNR",normal="TNR",bold="TNR-bold",italic="TNR-italic",boldItalic="TNR-bolditalic")
width = 15.2*cm


class Report(SimpleDocTemplate):
    def afterFlowable(self, flowable):
        key = getattr(flowable,"kind",None)
        if key:
            self.notify(key, (flowable.toc_level, escape(flowable.getPlainText()), self.page))


def style(name,size,leading=None,bold=False,space=5,**kwargs):
    return ParagraphStyle(
        name,fontName="TNR-bold" if bold else "TNR",fontSize=size,leading=leading or size*1.25,
        spaceAfter=space, **kwargs,
    )


body=style("Body",12.8)
cell=style("Cell",10,12,space=0,splitLongWords=True)
header=style("Header cell",10,12,bold=True,space=0)
figure_style=style("Figure caption",11,13,alignment=TA_CENTER)
table_caption=style("Table caption",11,13,bold=True,keepWithNext=True,spaceBefore=5,space=3)
heading_styles={n:style("Heading "+str(n),size,bold=True,space=5,spaceBefore=10,keepWithNext=True)
                for n,size in enumerate((17,15,14,13),1)}


def markdown_inline(text):
    safe=escape(text)
    safe=re.sub(r"\*\*([^*]+)\*\*",r"<b>\1</b>",safe)
    safe=re.sub(r"`([^`]+)`",r"\1",safe)
    safe=re.sub(r"(?<!\*)\*([^*]+)\*(?!\*)",r"<i>\1</i>",safe)
    return safe


def para(text,sty=body,key=None,level=0):
    p=Paragraph(markdown_inline(text),sty)
    p.kind=key
    p.toc_level=level
    return p


def cells(statement):
    return [c.strip().replace(r"\|","|") for c in re.split(r"(?<!\\)\|",statement[1:-1])]


def build_table(lines):
    rows=[cells(line) for i,line in enumerate(lines) if i!=1]
    count=len(rows[0])
    weights={
        ("Bước",3):[.12,.43,.45],
        ("Trường",2):[.26,.74],
        ("Cột",6):[.20,.15,.10,.14,.23,.18],
        ("Tên",5):[.21,.15,.15,.23,.26],
        ("UC",4):[.12,.39,.33,.16],
        ("FR",5):[.11,.10,.25,.29,.25],
        ("Mã",6):[.11,.15,.15,.12,.23,.24],
        ("Mã",5):[.12,.21,.19,.20,.28],
    }.get((rows[0][0],count),[1/count]*count)
    styled=[[para(value,header if i==0 else cell) for value in row] for i,row in enumerate(rows)]
    table=LongTable(styled,colWidths=[width*w for w in weights],repeatRows=1,hAlign="CENTER")
    table.setStyle(TableStyle([
        ("BACKGROUND",(0,0),(-1,0),colors.HexColor("#e8eef5")),
        ("VALIGN",(0,0),(-1,-1),"TOP"),
        ("GRID",(0,0),(-1,-1),.35,colors.HexColor("#8795a2")),
        ("LEFTPADDING",(0,0),(-1,-1),4),("RIGHTPADDING",(0,0),(-1,-1),4),
        ("TOPPADDING",(0,0),(-1,-1),3),("BOTTOMPADDING",(0,0),(-1,-1),3),
    ]))
    return table


class Contents(TableOfContents):
    def __init__(self, which):
        super().__init__()
        self.which=which
        self.levelStyles=[style("Index"+str(i),11,14,space=2,leftIndent=i*12)
                          for i in range(4)]
    def notify(self,kind,stuff):
        if kind==self.which:
            self.addEntry(*stuff)


def page_number(canvas,doc):
    if doc.page>1:
        canvas.setFont("TNR",11)
        canvas.drawCentredString(A4[0]/2,1.45*cm,str(doc.page))


lines=(report/"BAO_CAO_TONG_HOP.md").read_text(encoding="utf-8").splitlines()
start=lines.index("# LỜI MỞ ĐẦU")
story=[Spacer(1,145),para(lines[0][2:],style("Cover",23,bold=True,alignment=TA_CENTER,space=15)),
       para(lines[2][3:],style("Title",17,bold=True,alignment=TA_CENTER,space=16))]
for line in lines[4:lines.index("# MỤC LỤC")]:
    if line:
        story.append(para(line,style("Cover detail",13,alignment=TA_CENTER)))
for name,key in (("MỤC LỤC","Headings"),("DANH MỤC CÁC HÌNH VẼ","Figures"),("DANH MỤC CÁC BẢNG BIỂU","Tables")):
    story.extend([PageBreak(),para(name,heading_styles[1]),Contents(key)])

i=start
while i<len(lines):
    line=lines[i]
    if not line:
        i+=1
        continue
    if line.startswith("|"):
        begin=i
        while i<len(lines) and lines[i].startswith("|"):
            i+=1
        story.extend([build_table(lines[begin:i]),Spacer(1,5)])
        continue
    img=re.fullmatch(r"!\[([^\]]+)\]\(([^)]+)\)",line)
    heading=re.match(r"^(#{1,4}) (.*)",line)
    if img:
        path=report/img[2]
        with PILImage.open(path) as bitmap:
            w,h=bitmap.size
        iw=min(width, (9.7 if "screenshots/" in img[2] else 8.5)*cm*w/h)
        story.append(KeepTogether([Image(str(path),width=iw,height=iw*h/w),para(img[1],figure_style,"Figures")]))
    elif heading:
        level=len(heading[1])
        title=heading[2]
        if level==1:
            story.append(PageBreak())
        in_toc=not re.match(r"^(UC-|MH-|TC-)",title) and (level<4 or title.startswith("3.5.1."))
        story.append(para(title,heading_styles[level],"Headings" if in_toc else None,level-1))
    elif line.startswith("**Bảng ") and line.endswith("**"):
        story.append(para(line[2:-2],table_caption,"Tables"))
    elif line.startswith("- "):
        story.append(para("• "+line[2:]))
    else:
        story.append(para(line))
    i+=1

doc=Report(str(output),pagesize=A4,leftMargin=3.5*cm,rightMargin=2*cm,topMargin=3*cm,bottomMargin=3*cm,
           title="Báo cáo đồ án BeautyShop",author="Nhóm BeautyShop",pageCompression=True)
doc.multiBuild(story,onFirstPage=page_number,onLaterPages=page_number)
print(f"PDF {doc.page} pages: {output.name}")
