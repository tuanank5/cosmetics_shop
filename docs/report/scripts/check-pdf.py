"""Verify PDF pagination, searchable headings and the rasterized page set."""
import json
from pathlib import Path
import re
import sys

from PIL import Image, ImageChops, ImageDraw, ImageOps
from pypdf import PdfReader

report = Path(__file__).resolve().parents[1]
repo = report.parents[1]
qa = repo / "docs/qa/REPORT-01"
pdf = Path(sys.argv[1]) if len(sys.argv)>1 else report / "BAO_CAO_TONG_HOP.pdf"
rasters = Path(sys.argv[2]) if len(sys.argv)>2 else repo / "target/report-01-layout"
doc = PdfReader(pdf)
images = sorted(rasters.glob("page-*.png"))
assert len(doc.pages)==len(images)
text = [page.extract_text() for page in doc.pages]
for label in ("MỤC LỤC","DANH MỤC CÁC HÌNH VẼ","DANH MỤC CÁC BẢNG BIỂU",
              "3.5.1.1 Phần cứng","UC-041","TC-057","PHỤ LỤC"):
    assert any(label in page for page in text), label
assert not any("Error! Bookmark not defined" in page for page in text)
blank = []
at_edges = []
for i,path in enumerate(images,1):
    with Image.open(path) as original:
        image=original.convert("L")
        body=image.crop((0,0,image.width,int(image.height*.93)))
        ink=ImageChops.invert(body).point(lambda n:255 if n>50 else 0)
        box=ink.getbbox()
        if not box:
            blank.append(i)
        elif box[0]<image.width*.11 or box[2]>image.width*.94 or box[1]<image.height*.07:
            at_edges.append(i)

def starts(term):
    return next(i for i,page in enumerate(text) if any(l.startswith(term) for l in page.splitlines()))

def contains(term):
    return max(i for i,page in enumerate(text) if term in page)

selected = list(dict.fromkeys([
    0, starts("MỤC LỤC"), starts("DANH MỤC CÁC HÌNH VẼ"), starts("DANH MỤC CÁC BẢNG BIỂU"),
    contains("Hình 2.2."), contains("Chi tiết TC-017"), contains("Hình 3.9."),
    max(i for i,page in enumerate(text) if "3.5.1.2 Phần mềm" in page),
    len(text)-1,
]))
sheet=Image.new("RGB",(1152,1632),"#eceff4")
pen=ImageDraw.Draw(sheet)
for tile,index in enumerate(selected):
    with Image.open(images[index]) as image:
        thumb=ImageOps.contain(image.convert("RGB"),(352,512))
    x=tile%3*384+16
    y=tile//3*544+6
    sheet.paste(thumb,(x,y))
    pen.text((x,y+514),f"p. {index+1}",fill="black")
sheet.save(qa/"pdf-layout-contact.png",optimize=True)
findings={"pages":len(text), "rendered":len(images), "sample_pages":[i+1 for i in selected],
          "blank_pages":blank,"ink_near_edge":at_edges, "heading_text_check":"PASS"}
(qa/"pdf-layout.json").write_text(json.dumps(findings,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
assert not blank and not at_edges, findings
print(findings)
