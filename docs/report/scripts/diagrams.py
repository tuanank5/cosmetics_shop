"""Editable SVG and matching PNG diagrams for the report."""
from collections import defaultdict
from html import escape
from pathlib import Path
from textwrap import wrap

from PIL import Image, ImageDraw, ImageFont


class Diagram:
    ink = "#172230"
    line_color = "#44566b"
    fill = "#eff4fa"

    def __init__(self, path, title, width=1200, height=500):
        self.path = path
        self.title = title
        self.width = width
        self.height = height
        self.image = Image.new("RGB", (width, height), "white")
        self.draw = ImageDraw.Draw(self.image)
        self.elements = []

    def rect(self, x, y, w, h, fill=None, radius=12):
        fill = fill or self.fill
        self.draw.rounded_rectangle((x, y, x + w, y + h), radius, fill, self.line_color, 2)
        self.elements.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{radius}" fill="{fill}" stroke="{self.line_color}" stroke-width="2"/>')

    def ellipse(self, x, y, w, h, fill=None):
        fill = fill or self.fill
        self.draw.ellipse((x, y, x+w, y+h), fill, self.line_color, 2)
        self.elements.append(f'<ellipse cx="{x+w/2}" cy="{y+h/2}" rx="{w/2}" ry="{h/2}" fill="{fill}" stroke="{self.line_color}" stroke-width="2"/>')

    def path_line(self, points, arrow=False, dash=False):
        for (x, y), (a, b) in zip(points, points[1:]):
            if dash and x == a:
                for sy in range(y, b, 12):
                    self.draw.line((x, sy, a, min(sy + 6, b)), fill=self.line_color, width=2)
            else:
                self.draw.line((x, y, a, b), fill=self.line_color, width=2)
        coords = " ".join(f"{x},{y}" for x, y in points)
        options = (' marker-end="url(#arrow)"' if arrow else '') + (' stroke-dasharray="6 6"' if dash else '')
        self.elements.append(f'<polyline points="{coords}" fill="none" stroke="{self.line_color}" stroke-width="2"{options}/>')
        if arrow:
            import math
            x, y = points[-1]
            ax, ay = points[-2]
            theta = math.atan2(y-ay, x-ax)
            shape = [(x, y)] + [(x-12*math.cos(theta+d), y-12*math.sin(theta+d)) for d in (-0.48, 0.48)]
            self.draw.polygon(shape, fill=self.line_color)

    def diamond(self, x, y, width, height):
        pts = [(x, y-height//2), (x+width//2,y), (x,y+height//2), (x-width//2,y)]
        self.draw.polygon(pts, self.fill, self.line_color, width=2)
        coords = " ".join(f"{a},{b}" for a, b in pts)
        self.elements.append(f'<polygon points="{coords}" fill="{self.fill}" stroke="{self.line_color}" stroke-width="2"/>')

    def text(self, x, y, content, size=23, chars=40, bold=False):
        font_path = Path("C:/Windows/Fonts") / ("arialbd.ttf" if bold else "arial.ttf")
        try:
            font = ImageFont.truetype(str(font_path), size)
        except OSError:
            font = ImageFont.truetype("DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf", size)
        lines = [line for part in content.split("\n") for line in (wrap(part, chars) or [""])]
        for i, line in enumerate(lines):
            line_y = y + int((i - (len(lines)-1)/2) * size * 1.18)
            self.draw.text((x, line_y), line, font=font, fill=self.ink, anchor="mm")
            weight = "bold" if bold else "normal"
            self.elements.append(f'<text x="{x}" y="{line_y}" dominant-baseline="central" text-anchor="middle" font-size="{size}" font-weight="{weight}" fill="{self.ink}">{escape(line)}</text>')

    def box(self, x, y, w, h, content, size=23, chars=37, bold=False):
        self.rect(x, y, w, h)
        self.text(x+w//2, y+h//2, content, size, chars, bold)

    def save(self):
        label = escape(self.title)
        slug = self.path.name
        header = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {self.width} {self.height}" role="img" aria-labelledby="{slug}-title {slug}-desc" font-family="Arial, sans-serif">'
        defs = '<defs><marker id="arrow" markerWidth="8" markerHeight="8" refX="7" refY="4" orient="auto"><path d="M0,0 L8,4 L0,8z" fill="#44566b"/></marker></defs>'
        svg = header + f'<title id="{slug}-title">{label}</title><desc id="{slug}-desc">Sơ đồ kỹ thuật BeautyShop, đọc theo chiều mũi tên hoặc nhãn liên kết.</desc>' + defs + '<rect width="100%" height="100%" fill="white"/>' + "".join(self.elements) + "</svg>"
        self.path.with_suffix(".svg").write_text(svg, encoding="utf-8")
        self.image.save(self.path.with_suffix(".png"), optimize=True)


def activity(path, uc):
    d = Diagram(path, "Hoạt động " + uc.name, height=580)
    d.text(295, 25, uc.actor, 26, bold=True)
    d.text(860, 25, "BeautyShop", 26, bold=True)
    d.path_line([(575, 14), (575, 563)], dash=True)
    d.ellipse(285, 50, 22, 22, d.ink)
    d.path_line([(296, 72), (296, 95)], True)
    d.box(80, 95, 432, 70, uc.action1, chars=37)
    d.path_line([(512, 130), (645, 130)], True)
    d.box(645, 95, 480, 70, uc.response1, chars=44)
    d.path_line([(885, 165), (885, 194), (296, 194), (296, 220)], True)
    d.box(80, 220, 432, 70, uc.action2, chars=36)
    d.path_line([(512, 255), (738,255)], True)
    d.diamond(885,255,294,102)
    d.text(885,255,"Đủ điều kiện?",24)
    d.path_line([(885,306),(885,337)], True)
    d.text(926,320,"Có",19)
    d.box(645,337,480,96,uc.response2,chars=43)
    d.path_line([(1032,255),(1155,255),(1155,475),(1125,475)],True)
    d.text(1105,237,"Không",19)
    d.box(645,447,480,80,uc.exception,20,48)
    d.path_line([(842,433),(842,439),(607,439),(607,548),(872,548)],True)
    d.path_line([(885,527),(885,536)], True)
    d.ellipse(872,535,26,26,"white")
    d.ellipse(877,540,16,16,d.ink)
    d.save()


def sequence(path, uc):
    d = Diagram(path, "Tuần tự " + uc.name, height=590)
    columns = [125, 382, 686, 1038]
    labels = [("Tác nhân / trình duyệt", 218), (uc.controller, 255),
              (uc.service.partition(".")[0] if "." in uc.service else uc.service, 286), (uc.store, 290)]
    for pos, (label, width) in zip(columns, labels):
        d.path_line([(pos,80),(pos,560)],dash=True)
        d.box(pos-width//2,7,width,79,label,16,34,True)
    d.rect(20,263,1145,278,"#ffffff",0)
    for pos in columns:
        d.path_line([(pos,264),(pos,540)],dash=True)
    d.text(59,278,"alt",19,bold=True)
    messages = [(0,1,118,uc.action1), (1,0,173,uc.response1), (0,1,225,uc.action2),
                (1,2,322,uc.service), (2,3,370,"Áp dụng điều kiện và truy cập dữ liệu cần thiết"),
                (3,2,412,"Kết quả xử lý"), (2,1,453,"Kết quả nghiệp vụ"), (1,0,485,"Trang, chuyển hướng hoặc phản hồi")]
    for a,b,y,label in messages:
        left,right = columns[a],columns[b]
        d.text((left+right)//2,y-21,label,17,max(24,abs(left-right)//9))
        d.path_line([(left,y),(right,y)],True)
    d.path_line([(20,503),(1165,503)])
    d.text(586,522,"[Lỗi] " + uc.exception,19,110)
    d.save()


def navigation(path, title, initial, levels, transitions):
    d = Diagram(path, title, height=520)
    d.box(340,20,520,70,initial,27,50,True)
    positions = [[(600,20,90)]]
    for y, row in zip((145,270,400),levels):
        width = 1100 // len(row)
        line_positions=[]
        for index, label in enumerate(row):
            left = 50 + width * index
            line_positions.append((left+width//2, y, y+72))
            d.box(left+10,y,width-20,72,label,23,max(24,width//12))
        positions.append(line_positions)
    for level, edges in enumerate(transitions):
        for parent, child in edges:
            sx, _, bottom = positions[level][parent]
            ex, top, _ = positions[level+1][child]
            mid = (top+bottom)//2
            d.path_line([(sx,bottom),(sx,mid),(ex,mid),(ex,top)],True)
    d.save()


def associations(path, title, nodes, links, subtype=False):
    d = Diagram(path,title,height=610)
    boxes = [(42+(i%3)*394, 45+(i//3)*188, 320, 87) for i in range(len(nodes))]
    parents = defaultdict(list)
    if subtype:
        for start,end,label in links:
            if label == "kế thừa":
                parents[end].append(start)
    for parent, children in parents.items():
        x,y,w,_=boxes[parent]
        midpoint=y-35
        for child in children:
            a,b,ww,hh=boxes[child]
            origin=a+ww//2+38
            d.path_line([(origin,b+hh),(origin,midpoint),(x+w//2,midpoint)])
        d.path_line([(x+w//2,midpoint),(x+w//2,y-14)])
        ex=x+w//2
        shape=[(ex,y),(ex-9,y-14),(ex+9,y-14)]
        d.draw.polygon(shape,"white",d.line_color)
        d.elements.append(f'<polygon points="{ex},{y} {ex-9},{y-14} {ex+9},{y-14}" fill="white" stroke="{d.line_color}" stroke-width="2"/>')
    for i,j,label in links:
        if subtype and label == "kế thừa":
            continue
        x,y,w,h=boxes[i]
        a,b,ww,hh=boxes[j]
        if b == y:
            start=(x+w if a>x else x,y+h//2)
            end=(a if a>x else a+ww,b+hh//2)
            if abs(a-x)>450:
                pts=[start,(start[0],y+h+27),(end[0],y+h+27),end]
                d.text((start[0]+end[0])//2,y+h+41,label,16)
            else:
                pts=[start,end]
                d.text((start[0]+end[0])//2,y+22,label,16)
        else:
            start=(x+w//2,y+h if b>y else y)
            end=(a+ww//2,b if b>y else b+hh)
            mid=(start[1]+end[1])//2
            pts=[start,(start[0],mid),(end[0],mid),end]
            d.text((start[0]+end[0])//2,mid-14,label,16)
        d.path_line(pts)
    for (x,y,w,h), node in zip(boxes,nodes):
        d.box(x,y,w,h,node,23,28)
    d.save()


def use_cases(path):
    d = Diagram(path, "Use case tổng quát BeautyShop", height=625)
    d.rect(267,22,680,560,"#ffffff",0)
    d.text(606,55,"BeautyShop",28,bold=True)
    upper=[("Catalog và tư vấn",128),("Xác thực",215),("Tài khoản và giỏ",302),
           ("Đơn hàng và sau mua",389),("Quản trị cửa hàng",476)]
    for label,y in upper:
        d.ellipse(416,y-33,380,66)
        d.text(606,y,label,23)
    people=[(130,146,"Khách truy cập"),(130,355,"Customer"),
            (1070,427,"Admin"),(1070,234,"MoMo")]
    lines=[(0,0),(0,1),(0,2),(1,0),(1,1),(1,2),(1,3),(2,4),(2,1),(3,3)]
    for actor,case in lines:
        x,y,_=people[actor]
        d.path_line([(x+(22 if x<300 else -22),y),(416 if x<300 else 796,upper[case][1])])
    for x,y,label in people:
        d.ellipse(x-11,y-44,22,22,"white")
        d.path_line([(x,y-22),(x,y+14),(x-14,y+31)])
        d.path_line([(x-20,y-10),(x+20,y-10)])
        d.path_line([(x,y+14),(x+14,y+31)])
        d.text(x,y+51,label,23)
    d.save()
