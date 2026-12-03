import math, os
from kit import *
from PIL import ImageFont, ImageDraw

BLUE=hexc('2F6BFF'); NAVY=hexc('3B4668'); GREEN=hexc('22B35A'); RED=hexc('F0463C')
ORANGE=hexc('FF9A1F'); YELLOW=hexc('FFC93C'); PURPLE=hexc('7A5CFA'); PAPER=hexc('F2F5FC')
GRAY=hexc('9AA5BD'); TEAL=hexc('18B8C8'); BROWN=hexc('C8742E'); PINK=hexc('FF5C93'); SKY=hexc('4FB6FF')
WHITE=(255,255,255)

def glyph(ic, m, base, dy=1.6):
    ic.fill(ic.shift(m,0,dy), Image.new('RGB',(W,W),darken(base,0.45)))
    ic.flat(m, WHITE)

def disc(ic, cx, cy, r, color, shadow=True, depth=3):
    m = ic.ellipse(cx-r, cy-r, cx+r, cy+r)
    ic.solid(m, color, depth=depth, shadow=shadow)
    return m

def paper_sheet(ic, x0,y0,x1,y1, r=5, base=PAPER, depth=2.5, shadow=True):
    m = ic.rrect(x0,y0,x1,y1,r); ic.solid(m, base, depth=depth, shadow=shadow, light=0.3, dark=0.12); return m

def text_lines(ic, x0, x1, ys, color=hexc('8D9BC0'), w=3.4):
    for y in ys:
        ic.flat(ic.line([(x0,y),(x1,y)], w), color)

def font(sz, bold=True):
    for p in ['/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',
              '/usr/share/fonts/opentype/inter/Inter-Bold.otf',
              '/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf']:
        if os.path.exists(p): return ImageFont.truetype(p, int(sz*S))
    return ImageFont.load_default()

def text_mask(ic, txt, cx, cy, sz, sx=1.0, sy=1.0):
    f = font(sz)
    t = Image.new('L',(W,W),0); d=ImageDraw.Draw(t)
    d.text((cx*S, cy*S), txt, font=f, fill=255, anchor='mm')
    if sx!=1.0 or sy!=1.0:
        bb=t.getbbox()
        if bb:
            crop=t.crop(bb); nw=int(crop.width*sx); nh=int(crop.height*sy)
            crop=crop.resize((max(1,nw),max(1,nh)),Image.LANCZOS)
            t=Image.new('L',(W,W),0)
            t.paste(crop,(int(cx*S-nw/2),int(cy*S-nh/2)))
    return t

ICONS = {}
def icon(fn): ICONS[fn.__name__] = fn; return fn

# ------------------------------------------------------------------ navigasi / aksi
@icon
def back(ic):
    disc(ic,64,62,50,hexc('EAF1FF'),depth=4)
    m = ic.poly([(78,30),(40,62),(78,94),(78,76),(62,62),(78,48)])
    m = ic.line([(76,34),(46,62),(76,90)],20)
    ic.solid(m, BLUE, depth=3, gloss=True)

@icon
def chevron_right(ic):
    m = ic.line([(46,24),(86,64),(46,104)],26)
    ic.solid(m, BLUE, depth=4, shadow=True)

@icon
def refresh(ic):
    a = ic.arc((22,22,106,106), 200, 330, 16); ic.solid(a, GREEN, depth=3, shadow=True)
    b = ic.arc((22,22,106,106), 20, 150, 16); ic.solid(b, SKY, depth=3)
    h1 = ic.poly([(98,22),(112,60),(74,58)]); ic.solid(h1, GREEN, depth=2, gloss=False)
    h2 = ic.poly([(30,106),(16,68),(54,70)]); ic.solid(h2, SKY, depth=2, gloss=False)

@icon
def close(ic):
    disc(ic,64,62,48,RED)
    m = ic.line([(44,42),(84,82)],13); n = ic.line([(84,42),(44,82)],13)
    glyph(ic, m, RED); glyph(ic, n, RED)

@icon
def check(ic):
    disc(ic,64,62,48,GREEN)
    m = ic.line([(40,64),(57,81),(90,45)],14); glyph(ic,m,GREEN)

@icon
def plus(ic):
    disc(ic,64,62,48,BLUE)
    glyph(ic, ic.line([(64,38),(64,86)],14), BLUE); glyph(ic, ic.line([(40,62),(88,62)],14), BLUE)

@icon
def minus(ic):
    disc(ic,64,62,48,ORANGE)
    glyph(ic, ic.line([(40,62),(88,62)],14), ORANGE)

@icon
def trash(ic):
    lid = ic.rrect(26,26,102,40,6); body = ic.rrect(34,38,94,110,9)
    ic.solid(body, RED, depth=3, shadow=True)
    for x in (52,64,76):
        ic.inset(ic.rrect(x-3,52,x+3,96,3), RED)
    ic.solid(lid, hexc('FF7A6B'), depth=3)
    ic.solid(ic.rrect(50,16,78,30,6), hexc('FF7A6B'), depth=2, gloss=False)
    ic.inset(ic.rrect(57,21,71,26,2.5), hexc('FF7A6B'))

@icon
def edit(ic):
    # pensil diagonal
    body = ic.poly([(86,18),(108,40),(52,96),(30,74)])
    ic.solid(body, YELLOW, depth=3, shadow=True)
    cap = ic.poly([(92,12),(114,34),(106,42),(84,20)]); ic.solid(cap, PINK, depth=2)
    tip = ic.poly([(30,74),(52,96),(20,108)]); ic.solid(tip, hexc('F6D9B0'), depth=2, gloss=False)
    ic.flat(ic.poly([(24,100),(20,108),(29,104)]), hexc('3B4668'))
    ic.flat(ic.line([(46,62),(74,34)],3.2), ORANGE)

@icon
def save(ic):
    body = ic.rrect(18,18,110,110,12); ic.solid(body, BLUE, depth=4, shadow=True)
    ic.solid(ic.rrect(36,18,92,54,4), hexc('E8EEFF'), depth=1.5, gloss=False, light=.2, dark=.1)
    ic.flat(ic.rrect(76,24,86,46,2), BLUE)
    ic.solid(ic.rrect(32,66,96,110,6), hexc('F2F5FC'), depth=1.5, gloss=False, light=.1, dark=.1)
    text_lines(ic,42,86,[80,92],w=3.4)

@icon
def search(ic):
    h = ic.line([(82,82),(108,108)],18); ic.solid(h, hexc('3B4668'), depth=3, shadow=True)
    ring = ic.arc((14,14,90,90),0,360,13); ic.solid(ring, BLUE, depth=3, shadow=False)
    glass = ic.ellipse(26,26,78,78); ic.fill(glass, Image.new('RGB',(W,W),hexc('DCEBFF')))
    ic.gloss(glass, 150)

@icon
def eye(ic):
    m = ic.mask(lambda d,P: d.ellipse([P(8),P(30),P(120),P(98)],fill=255))
    # bentuk mata (lensa)
    m = ic.poly([(8,64),(30,40),(64,28),(98,40),(120,64),(98,88),(64,100),(30,88)])
    m2 = ic.ellipse(8,30,120,98)
    ic.solid(m2, hexc('F2F5FC'), depth=3, shadow=True, light=.2, dark=.1)
    disc(ic,64,64,26,BLUE,shadow=False,depth=2)
    ic.flat(ic.ellipse(54,54,74,74), hexc('15244F'))
    ic.flat(ic.ellipse(56,54,64,62), WHITE)

@icon
def download(ic):
    tray = ic.rrect(20,84,108,108,8); ic.solid(tray, hexc('3B4668'), depth=3, shadow=True)
    ar = ic.poly([(50,16),(78,16),(78,50),(98,50),(64,88),(30,50),(50,50)])
    ic.solid(ar, GREEN, depth=3, shadow=True)

@icon
def upload(ic):
    tray = ic.rrect(20,84,108,108,8); ic.solid(tray, hexc('3B4668'), depth=3, shadow=True)
    ar = ic.poly([(50,88),(78,88),(78,54),(98,54),(64,16),(30,54),(50,54)])
    ic.solid(ar, ORANGE, depth=3, shadow=True)

@icon
def send(ic):
    wing = ic.poly([(10,60),(118,12),(88,112),(62,84),(48,100),(44,76)])
    ic.solid(wing, SKY, depth=3, shadow=True)
    ic.solid(ic.poly([(44,76),(118,12),(62,84),(48,100)]), hexc('2A86E8'), depth=1, gloss=False)
    ic.flat(ic.poly([(44,76),(118,12),(58,80)]), hexc('E6F3FF'))

@icon
def link(ic):
    l1 = rot(ring_rrect(ic, 6,44,70,84,20,13), -45, 64, 64)
    l2 = rot(ring_rrect(ic, 58,44,122,84,20,13), -45, 64, 64)
    ic.solid(l1, BLUE, depth=3, shadow=True)
    ic.solid(l2, PURPLE, depth=3, shadow=True)
    seg = ImageChops.multiply(l1, rot(ic.rrect(30,44,64,84,0),-45,64,64))
    ic.solid(l1, BLUE, depth=3, gloss=False)

@icon
def gear(ic):
    cx=cy=64
    pts=[]
    for i in range(16):
        a0=i*2*math.pi/8-math.pi/16*0
        for k,(rr,da) in enumerate([(50,-.17),(50,.17),(38,.24),(38,.62)]): pass
    teeth=[]
    n=8
    for i in range(n):
        a=i*2*math.pi/n
        for da,rr in [(-0.20,38),(-0.14,52),(0.14,52),(0.20,38)]:
            teeth.append((cx+rr*math.cos(a+da), cy+rr*math.sin(a+da)))
    body = ic.poly(teeth)
    disc_m = ic.ellipse(cx-40,cy-40,cx+40,cy+40)
    ic.shadow_under(body, dy=6, blur=3.5, alpha=75)
    ic.solid(body, hexc('8FA0C4'), depth=3, shadow=False)
    ic.solid(disc_m, hexc('A9B8D8'), depth=2, gloss=True, shadow=False)
    hole = ic.ellipse(cx-17,cy-17,cx+17,cy+17); ic.inset(hole, hexc('6C7AA0'), depth=2.2)

@icon
def lock(ic):
    sh = ic.arc((34,14,94,80), 180,360,13); ic.solid(sh, hexc('B8C3DA'), depth=2, shadow=True)
    ic.solid(ic.rrect(34,36,44,58,3), hexc('B8C3DA'), depth=1, gloss=False)
    ic.solid(ic.rrect(84,36,94,58,3), hexc('B8C3DA'), depth=1, gloss=False)
    body = ic.rrect(18,52,110,114,14); ic.solid(body, YELLOW, depth=4, shadow=True)
    ic.inset(ic.ellipse(55,68,73,86), hexc('FFC93C'))
    ic.flat(ic.ellipse(56,69,72,85), hexc('3B2A12'))
    ic.flat(ic.poly([(60,80),(68,80),(71,100),(57,100)]), hexc('3B2A12'))

# ------------------------------------------------------------------ perangkat & cetak
@icon
def print_(ic):
    sheet = paper_sheet(ic, 36,10,92,58, r=4, shadow=False, depth=1.5)
    text_lines(ic, 45,83,[22,32,42], w=3.2)
    body = ic.rrect(10,46,118,100,16); ic.solid(body, NAVY, depth=4, shadow=True)
    ic.inset(ic.rrect(22,56,106,64,4), hexc('2A3250'))
    tray = paper_sheet(ic, 36,82,92,120, r=4, shadow=False, depth=1.5)
    text_lines(ic, 45,83,[94,104,112], w=3.2)
    ic.flat(ic.ellipse(94,70,104,80), hexc('4FD1FF')); ic.gloss(ic.ellipse(94,70,104,80),110)

@icon
def bluetooth(ic):
    body = ic.rrect(12,12,116,116,28); ic.solid(body, BLUE, depth=4, shadow=True)
    m = ic.line([(44,44),(88,82),(64,104),(64,22),(88,44),(44,82)], 9)
    glyph(ic, m, BLUE)

def _receipt_roll(ic, x0, x1, label):
    top = ic.rrect(x0-4,8,x1+4,26,8); ic.solid(top, hexc('DDE5F5'), depth=2, shadow=True, light=.2, dark=.1)
    sheet = ic.rrect(x0,18,x1,112,6); ic.solid(sheet, PAPER, depth=3, light=.2, dark=.1, gloss=False)
    text_lines(ic, x0+8, x1-8, [36,48,60], w=3.2)
    pill = ic.rrect(x0+4, 82, x1-4, 106, 10); ic.solid(pill, BLUE, depth=2, gloss=True)
    t = text_mask(ic, label, (x0+x1)/2, 94.5, 19); glyph(ic, t, BLUE, dy=1)

@icon
def paper58(ic): _receipt_roll(ic, 38, 90, '58')
@icon
def paper80(ic): _receipt_roll(ic, 16, 112, '80')

@icon
def qr(ic):
    body = ic.rrect(10,10,118,118,18); ic.solid(body, hexc('2D3A66'), depth=4, shadow=True)
    def finder(x,y):
        ic.flat(ic.rrect(x,y,x+32,y+32,6), WHITE)
        ic.flat(ic.rrect(x+6,y+6,x+26,y+26,3), hexc('2D3A66'))
        ic.flat(ic.rrect(x+11,y+11,x+21,y+21,2), WHITE)
    finder(20,20); finder(76,20); finder(20,76)
    for (x,y) in [(60,24),(60,36),(56,52),(76,60),(92,60),(108-6,62),(60,76),(76,76),(92,80),(60,92),(76,98),(92,98),(100,86)]:
        ic.flat(ic.rrect(x,y,x+9,y+9,2), WHITE)

def _bars(ic, pattern, x0, y0, y1, unit):
    x = x0
    for k, wd in enumerate(pattern):
        if k % 2 == 0:
            ic.flat(ic.rrect(x, y0, x + wd*unit, y1, 0.8), hexc('1F2A4D'))
        x += wd*unit
    return x

@icon
def barcode(ic):
    paper_sheet(ic, 8,18,120,110, r=12, shadow=True)
    pat=[2,1,1,2,3,1,1,1,2,2,1,3,2,1,1,2,1,1,3,1,2,1,1,2,1]
    unit=2.2; tot=sum(pat)*unit
    _bars(ic, pat, 64-tot/2, 32, 96, unit)

@icon
def ean13(ic):
    paper_sheet(ic, 8,14,120,114, r=12, shadow=True)
    pat=[1,1,1,2,1,3,2,1,1,2,1,1,1,1,3,1,2,1,1,1,2,2,1,1,1,3,1,2,1,1,1,1,1]
    unit=1.9; tot=sum(pat)*unit; x0=64-tot/2
    _bars(ic, pat, x0, 26, 88, unit)
    for k in range(7):
        ic.flat(ic.rrect(x0+k*(tot/7)+3, 94, x0+k*(tot/7)+8, 104, 1), hexc('4A5680'))

def _page(ic, x0=22, y0=10, x1=106, y1=118):
    return paper_sheet(ic, x0,y0,x1,y1, r=10, shadow=True)

@icon
def col1(ic):
    _page(ic)
    ic.solid(ic.rrect(34,24,94,36,5), BLUE, depth=1.5, gloss=False)
    text_lines(ic, 34, 94, [52,64,76,88,100], w=4)

@icon
def col2(ic):
    _page(ic)
    ic.solid(ic.rrect(34,24,94,36,5), BLUE, depth=1.5, gloss=False)
    text_lines(ic, 34, 58, [52,64,76,88,100], w=4)
    text_lines(ic, 70, 94, [52,64,76,88,100], w=4)
    ic.flat(ic.rrect(63,48,65,104,1), hexc('C9D2E8'))

@icon
def user(ic):
    sh = ic.mask(lambda d,P: d.pieslice([P(14),P(66),P(114),P(166)], 180, 360, fill=255))
    ic.solid(sh, BLUE, depth=3, shadow=True)
    head = ic.ellipse(36,10,92,66); ic.solid(head, hexc('4FA3FF'), depth=3, shadow=True)

@icon
def user_add(ic):
    sh = ic.mask(lambda d,P: d.pieslice([P(6),P(62),P(90),P(146)], 180, 360, fill=255))
    ic.solid(sh, BLUE, depth=3, shadow=True)
    head = ic.ellipse(22,12,74,64); ic.solid(head, hexc('4FA3FF'), depth=3, shadow=True)
    disc(ic, 94, 88, 26, GREEN, depth=3)
    glyph(ic, ic.line([(94,76),(94,100)],8), GREEN, dy=1); glyph(ic, ic.line([(82,88),(106,88)],8), GREEN, dy=1)

@icon
def money(ic):
    note = rot(ic.rrect(8,34,108,94,10), -12, 58, 64)
    ic.solid(note, GREEN, depth=3, shadow=True)
    ring = rot(ic.ellipse(34,42,80,86), -12, 58, 64)
    ic.flat(ring, lighten(GREEN,0.35))
    t = rot(text_mask(ic,'$',57,64,38), -12, 58, 64); glyph(ic, t, GREEN, dy=1)
    c = disc(ic, 96, 92, 24, YELLOW, depth=3)
    ic.flat(ic.ellipse(84,80,108,104), hexc('FFE08A'))
    t2 = text_mask(ic,'$',96,92,22); ic.flat(t2, hexc('C98A00'))

@icon
def filter_(ic):
    f = ic.poly([(8,16),(120,16),(78,62),(78,112),(50,98),(50,62)])
    ic.solid(f, ORANGE, depth=4, shadow=True)
    ic.flat(ic.rrect(14,20,114,28,4), hexc('FFC266'))

@icon
def file(ic):
    pg = ic.poly([(24,10),(76,10),(104,38),(104,118),(24,118)])
    ic.solid(pg, PAPER, depth=3, shadow=True, light=.2, dark=.1)
    fold = ic.poly([(76,10),(76,38),(104,38)]); ic.solid(fold, BLUE, depth=1.5, gloss=False)
    text_lines(ic, 36, 92, [58,72,86,100], w=4.4)

@icon
def calendar(ic):
    body = ic.rrect(12,22,116,118,14); ic.solid(body, PAPER, depth=4, shadow=True, light=.15, dark=.1)
    top = ic.rrect(12,22,116,52,14); ic.solid(top, RED, depth=0, gloss=False)
    ic.flat(ic.rrect(12,38,116,52,0), RED)
    for x in (38,90):
        ic.solid(ic.rrect(x-6,10,x+6,34,6), hexc('7B88AB'), depth=2, gloss=False)
    for r_ in range(2):
        for c_ in range(4):
            col = BLUE if (r_,c_) != (1,2) else ORANGE
            ic.flat(ic.rrect(24+c_*21, 62+r_*24, 38+c_*21, 76+r_*24, 3.5), col)

@icon
def photo(ic):
    fr = ic.rrect(8,18,120,110,12); ic.solid(fr, PAPER, depth=3, shadow=True, light=.2, dark=.1)
    inner = ic.rrect(16,26,112,102,6); ic.fill(inner, ic.gradient(hexc('8FD3FF'), hexc('D9F1FF'), 90))
    ic.flat(ic.ellipse(78,34,100,56), YELLOW)
    m1 = ImageChops.multiply(ic.poly([(16,102),(46,56),(76,102)]), inner); ic.solid(m1, GREEN, depth=0, gloss=False)
    m2 = ImageChops.multiply(ic.poly([(50,102),(80,66),(112,102)]), inner); ic.solid(m2, hexc('2FC76B'), depth=0, gloss=False)

@icon
def badge(ic):
    pts=[]
    for i in range(24):
        a=i*math.pi/12-math.pi/2; r=54 if i%2==0 else 46
        pts.append((64+r*math.cos(a), 62+r*math.sin(a)))
    m = ic.poly(pts); ic.solid(m, ORANGE, depth=4, shadow=True)
    d_ = ic.ellipse(26,24,102,100); ic.solid(d_, YELLOW, depth=2, gloss=True)
    glyph(ic, ic.line([(44,62),(58,76),(84,46)],11), ORANGE, dy=1.4)

@icon
def box(ic):
    body = ic.rrect(14,40,114,112,10); ic.solid(body, BROWN, depth=4, shadow=True)
    lid = ic.rrect(8,24,120,50,8); ic.solid(lid, hexc('DE8A3C'), depth=3, gloss=True)
    ic.flat(ic.rrect(52,24,76,50,0), hexc('F6D9B0')); ic.flat(ic.rrect(52,50,76,70,0), hexc('E9B879'))
    ic.flat(ic.rrect(24,82,52,90,3), hexc('F6D9B0'))

@icon
def box_add(ic):
    body = ic.rrect(8,38,96,108,10); ic.solid(body, BROWN, depth=4, shadow=True)
    lid = ic.rrect(4,22,100,48,8); ic.solid(lid, hexc('DE8A3C'), depth=3)
    ic.flat(ic.rrect(40,22,64,48,0), hexc('F6D9B0')); ic.flat(ic.rrect(40,48,64,66,0), hexc('E9B879'))
    disc(ic, 94, 92, 28, GREEN, depth=3)
    glyph(ic, ic.line([(94,78),(94,106)],9), GREEN, dy=1); glyph(ic, ic.line([(80,92),(108,92)],9), GREEN, dy=1)

@icon
def scan(ic):
    c = BLUE
    for pts in [[(10,38),(10,12),(36,12)], [(92,12),(118,12),(118,38)], [(10,90),(10,116),(36,116)], [(92,116),(118,116),(118,90)]]:
        ic.solid(ic.line(pts, 13), c, depth=3, shadow=True)
    for k,x in enumerate((32,42,52,66,76,88)):
        ic.flat(ic.rrect(x,34,x+(5 if k%2 else 8),94,1.5), hexc('55618A'))
    ic.solid(ic.rrect(14,60,114,69,4), RED, depth=1.5, gloss=False)
    ic.flat(ic.rrect(20,62,108,65,1.5), hexc('FF9A91'))

@icon
def pdf(ic):
    pg = ic.poly([(24,8),(78,8),(106,36),(106,120),(24,120)])
    ic.solid(pg, PAPER, depth=3, shadow=True, light=.2, dark=.1)
    ic.solid(ic.poly([(78,8),(78,36),(106,36)]), hexc('FFB0A8'), depth=1.5, gloss=False)
    band = ic.rrect(10,56,96,94,8); ic.solid(band, RED, depth=3, shadow=True)
    t = text_mask(ic,'PDF',53,76,25); glyph(ic, t, RED, dy=1)
    text_lines(ic, 36, 92, [106], w=4)

@icon
def wallet(ic):
    bills = ic.rrect(26,12,98,60,6); ic.solid(bills, hexc('3FD27A'), depth=2, shadow=True)
    ic.flat(ic.rrect(34,20,90,26,3), hexc('B8F3CF'))
    body = ic.rrect(8,34,112,104,14); ic.solid(body, BROWN, depth=4, shadow=True)
    flap = ic.rrect(70,56,120,86,12); ic.solid(flap, hexc('DE8A3C'), depth=3)
    ic.flat(ic.ellipse(84,65,98,79), YELLOW)
    coin = disc(ic, 40, 104, 18, YELLOW, depth=3); ic.flat(ic.ellipse(31,95,49,113), hexc('FFE08A'))

@icon
def sun(ic):
    for k in range(8):
        a=k*math.pi/4
        ln = ic.line([(64+38*math.cos(a),62+38*math.sin(a)),(64+54*math.cos(a),62+54*math.sin(a))],11)
        ic.solid(ln, ORANGE, depth=2, gloss=False)
    disc(ic,64,62,32,YELLOW,depth=4)

@icon
def moon(ic):
    full = ic.ellipse(18,14,110,106)
    cut = ic.ellipse(46,2,128,84)
    cres = ImageChops.subtract(full, cut)
    ic.solid(cres, PURPLE, depth=4, shadow=True)
    for (x,y,r) in [(86,76,5),(100,50,4),(76,100,3.5)]:
        ic.flat(ic.ellipse(x-r,y-r,x+r,y+r), hexc('FFE08A'))

@icon
def phone(ic):
    b = ic.rrect(30,6,98,122,14); ic.solid(b, NAVY, depth=4, shadow=True)
    scr = ic.rrect(36,18,92,106,6); ic.fill(scr, ic.gradient(hexc('59B7FF'), hexc('2F6BFF'), 90))
    ic.gloss(scr, 60)
    ic.flat(ic.ellipse(52,38,76,62), YELLOW)
    ic.flat(ic.rrect(54,11,74,14,1.5), hexc('1F2842'))

def _align(ic, kind):
    _page(ic, 14,10,114,118)
    lens=[70,52,64,44,58]
    for k,L in enumerate(lens):
        y=28+k*18
        if kind=='l': x0=26
        elif kind=='c': x0=64-L/2
        else: x0=102-L
        ic.solid(ic.rrect(x0,y-4,x0+L,y+4,4), BLUE if k%2==0 else SKY, depth=1.2, gloss=False)

@icon
def align_l(ic): _align(ic,'l')
@icon
def align_c(ic): _align(ic,'c')
@icon
def align_r(ic): _align(ic,'r')

def _size_tile(ic, sx, sy, sz):
    t = ic.rrect(10,10,118,118,22); ic.solid(t, PAPER, depth=4, shadow=True, light=.15, dark=.1)
    g = text_mask(ic,'A',64,64,sz,sx,sy); ic.solid(g, BLUE, depth=2.5, gloss=False)

@icon
def size_n(ic): _size_tile(ic, 1.0, 1.0, 54)
@icon
def size_t(ic): _size_tile(ic, 0.85, 1.55, 54)
@icon
def size_l(ic): _size_tile(ic, 1.45, 1.55, 54)

def _cloud(ic, color):
    parts=[ic.ellipse(8,56,60,108), ic.ellipse(34,26,94,86), ic.ellipse(66,48,120,104), ic.rrect(32,70,96,108,18)]
    m = parts[0]
    for p in parts[1:]: m = ImageChops.lighter(m,p)
    ic.solid(m, color, depth=4, shadow=True)

@icon
def cloud_on(ic):
    _cloud(ic, SKY)
    disc(ic, 92, 92, 22, GREEN, depth=2.5)
    glyph(ic, ic.line([(81,92),(90,101),(104,84)],7), GREEN, dy=1)

@icon
def cloud_off(ic):
    _cloud(ic, hexc('A8B3CC'))
    sl = ic.line([(26,28),(104,106)],11); ic.shadow_under(sl, dy=2, blur=1.5, alpha=90)
    ic.solid(sl, RED, depth=2, gloss=False)

@icon
def camera(ic):
    ic.solid(ic.rrect(38,16,90,40,8), hexc('596285'), depth=2, gloss=False)
    body = ic.rrect(8,30,120,108,16); ic.solid(body, hexc('4A5680'), depth=4, shadow=True)
    ic.flat(ic.rrect(14,38,114,52,6), hexc('FF6B5E'))
    disc(ic,64,74,28,hexc('2A3250'),shadow=False,depth=2)
    disc(ic,64,74,19,hexc('3E8BFF'),shadow=False,depth=1.5)
    ic.flat(ic.ellipse(54,62,66,74), hexc('BFE0FF'))
    ic.flat(ic.ellipse(98,40,108,48), YELLOW)

@icon
def receipt(ic):
    zig=[(24,10),(104,10),(104,114)]
    n=8; xs=[104-(80/n)*k for k in range(n+1)]
    for k,x in enumerate(xs[1:],1):
        zig.append((x+ (80/n)/2 if False else x, 114 if k%2==0 else 104))
    zig.append((24,114))
    m = ic.poly([(24,10),(104,10),(104,112),(94,104),(84,112),(74,104),(64,112),(54,104),(44,112),(34,104),(24,112)])
    ic.solid(m, PAPER, depth=3, shadow=True, light=.2, dark=.1)
    text_lines(ic, 36, 92, [28,42,56], w=4)
    ic.solid(ic.rrect(36,70,92,86,5), GREEN, depth=1.5, gloss=False)

@icon
def report(ic):
    pg = ic.rrect(16,8,112,120,12); ic.solid(pg, PAPER, depth=3, shadow=True, light=.2, dark=.1)
    for (x,h,c) in [(30,26,BLUE),(52,40,GREEN),(74,54,ORANGE)]:
        ic.solid(ic.rrect(x,66-h+0,x+16,66,3), c, depth=1.5, gloss=False)
    text_lines(ic, 28, 70, [82,94,106], w=4)
    ic.solid(ic.ellipse(78,80,106,108), BLUE, depth=1.5, gloss=False)
    ic.flat(ic.poly([(92,94),(92,80),(106,94)]), ORANGE)

@icon
def home(ic):
    body = ic.rrect(22,54,106,116,8); ic.solid(body, PAPER, depth=4, shadow=True, light=.15, dark=.1)
    roof = ic.poly([(8,60),(64,10),(120,60),(106,60),(64,24),(22,60)]); ic.solid(roof, hexc('3B4668'), depth=0, gloss=False)
    roof2 = ic.poly([(4,62),(64,8),(124,62),(112,70),(64,28),(16,70)]); ic.solid(roof2, RED, depth=3, shadow=False)
    ic.solid(ic.rrect(52,76,76,116,5), ORANGE, depth=2, gloss=False)

@icon
def cart(ic):
    h = ic.line([(8,16),(26,16),(44,78),(104,78)],9); ic.solid(h, NAVY, depth=2, gloss=False)
    bk = ic.poly([(28,30),(120,30),(106,72),(42,72)]); ic.solid(bk, ORANGE, depth=4, shadow=True)
    for x in (50,64,78,92):
        ic.flat(ic.rrect(x-2,38,x+2,64,2), hexc('FFC266'))
    disc(ic,52,100,11,NAVY,depth=2); disc(ic,96,100,11,NAVY,depth=2)

@icon
def more(ic):
    for (x,y,c) in [(10,10,BLUE),(68,10,GREEN),(10,68,ORANGE),(68,68,PURPLE)]:
        ic.solid(ic.rrect(x,y,x+50,y+50,14), c, depth=3, shadow=True)
