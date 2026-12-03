# Toolkit kecil untuk menggambar ikon bergaya 3D (clay/glossy) dengan PIL + numpy.
import numpy as np, math
from PIL import Image, ImageDraw, ImageFilter, ImageChops
from scipy import ndimage

S = 4            # supersampling
N = 128          # ukuran akhir (px)
W = N * S        # kanvas kerja

def hexc(h):
    h = h.lstrip('#'); return tuple(int(h[i:i+2], 16) for i in (0, 2, 4))

def mix(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))

def lighten(c, t): return mix(c, (255, 255, 255), t)
def darken(c, t): return mix(c, (0, 0, 0), t)

class Icon:
    def __init__(self):
        self.img = Image.new('RGBA', (W, W), (0, 0, 0, 0))

    # ---------- masker ----------
    @staticmethod
    def P(v):  # koordinat 0..128 -> piksel kanvas
        return v * S

    def mask(self, fn):
        m = Image.new('L', (W, W), 0)
        d = ImageDraw.Draw(m)
        fn(d, self.P)
        return m

    def rrect(self, x0, y0, x1, y1, r):
        return self.mask(lambda d, P: d.rounded_rectangle([P(x0), P(y0), P(x1), P(y1)], radius=P(r), fill=255))

    def ellipse(self, x0, y0, x1, y1):
        return self.mask(lambda d, P: d.ellipse([P(x0), P(y0), P(x1), P(y1)], fill=255))

    def poly(self, pts):
        return self.mask(lambda d, P: d.polygon([(P(x), P(y)) for x, y in pts], fill=255))

    def line(self, pts, width, round_caps=True):
        def f(d, P):
            q = [(P(x), P(y)) for x, y in pts]
            d.line(q, fill=255, width=int(P(width)), joint='curve')
            if round_caps:
                r = P(width) / 2
                for (x, y) in (q[0], q[-1]):
                    d.ellipse([x - r, y - r, x + r, y + r], fill=255)
        return self.mask(f)

    def arc(self, box, a0, a1, width):
        def f(d, P):
            d.arc([P(box[0]), P(box[1]), P(box[2]), P(box[3])], a0, a1, fill=255, width=int(P(width)))
        return self.mask(f)

    # ---------- pengisian ----------
    def gradient(self, c0, c1, angle=90.0, box=None):
        # arah gradien dalam derajat (90 = atas -> bawah)
        yy, xx = np.mgrid[0:W, 0:W].astype(np.float32)
        a = math.radians(angle)
        dx, dy = math.cos(a), math.sin(a)
        if box is None:
            box = (0, 0, N, N)
        bx0, by0, bx1, by1 = [v * S for v in box]
        cx, cy = (bx0 + bx1) / 2, (by0 + by1) / 2
        half = (abs(dx) * (bx1 - bx0) + abs(dy) * (by1 - by0)) / 2 + 1e-3
        t = ((xx - cx) * dx + (yy - cy) * dy) / (2 * half) + 0.5
        t = np.clip(t, 0, 1)[..., None]
        a0 = np.array(c0, np.float32); a1 = np.array(c1, np.float32)
        arr = (a0 + (a1 - a0) * t).astype(np.uint8)
        return Image.fromarray(arr, 'RGB')

    def fill(self, m, color_img):
        layer = color_img.convert('RGBA')
        layer.putalpha(m)
        self.img.alpha_composite(layer)

    def shift(self, m, dx, dy):
        return ImageChops.offset(m, int(dx * S), int(dy * S))

    def shadow_under(self, m, dy=4, blur=4, alpha=70, color=(20, 30, 70)):
        sh = self.shift(m, 0, dy).filter(ImageFilter.GaussianBlur(blur * S))
        a = sh.point(lambda v: int(v * alpha / 255))
        layer = Image.new('RGBA', (W, W), color + (0,))
        layer.putalpha(a)
        self.img.alpha_composite(layer)

    # ---------- bentuk 3D ----------
    def solid(self, m, base, depth=3.0, gloss=True, light=0.22, dark=0.26, shadow=False, angle=90):
        """Benda 3D: sisi ekstrusi gelap di bawah + permukaan bergradien + sorot kilap."""
        if shadow:
            self.shadow_under(m, dy=depth + 3, blur=3.5, alpha=75)
        base = tuple(base)
        side = darken(base, 0.38)
        if depth > 0:
            steps = max(2, int(depth * S))
            for k in range(steps, 0, -1):
                mk = ImageChops.offset(m, 0, k)
                # gabungkan dengan mask asli agar tidak bocor
                self.fill(mk, Image.new('RGB', (W, W), mix(side, darken(side, 0.15), k / steps)))
        face = self.gradient(lighten(base, light), darken(base, dark * 0.45), angle)
        self.fill(m, face)
        # bevel: tepi terang di kiri-atas, tepi gelap di kanan-bawah
        k = max(2, int(1.6 * S))
        rim_l = ImageChops.subtract(m, ImageChops.offset(m, k, k))
        rim_d = ImageChops.subtract(m, ImageChops.offset(m, -k, -k))
        self.fill(ImageChops.multiply(rim_l, m), Image.new('RGB', (W, W), lighten(base, 0.55)))
        rd = ImageChops.multiply(rim_d, m).point(lambda v: int(v * 0.55))
        self.fill(rd, Image.new('RGB', (W, W), darken(base, 0.35)))
        if gloss:
            self.gloss(m)
        return m

    def gloss(self, m, strength=70):
        bb = m.getbbox()
        if not bb:
            return
        x0, y0, x1, y1 = bb
        w, h = x1 - x0, y1 - y0
        g = Image.new('L', (W, W), 0)
        d = ImageDraw.Draw(g)
        d.ellipse([x0 - w * 0.15, y0 - h * 0.55, x1 + w * 0.15, y0 + h * 0.46], fill=strength)
        g = g.filter(ImageFilter.GaussianBlur(max(3, w * 0.06)))
        g = ImageChops.multiply(g, m)
        self.fill(g, Image.new('RGB', (W, W), (255, 255, 255)))

    def inset(self, m, color, depth=1.6):
        """Cekungan (lubang/slot) dengan bayangan dalam."""
        self.fill(m, Image.new('RGB', (W, W), darken(color, 0.1)))
        k = max(2, int(depth * S))
        top = ImageChops.subtract(m, ImageChops.offset(m, 0, k))
        self.fill(top, Image.new('RGB', (W, W), darken(color, 0.45)))
        bot = ImageChops.subtract(m, ImageChops.offset(m, 0, -k))
        self.fill(bot.point(lambda v: int(v * 0.6)), Image.new('RGB', (W, W), lighten(color, 0.5)))

    def flat(self, m, color):
        self.fill(m, Image.new('RGB', (W, W), color))

    def halo(self, r=2.6, color=(255, 255, 255)):
        """Garis tepi putih tipis (gaya stiker) supaya ikon tetap jelas di atas tombol berwarna."""
        a = np.array(self.img.split()[3])
        shape = a > 90
        dist = ndimage.distance_transform_edt(~shape)
        ring = (dist <= r * S).astype(np.uint8) * 255
        m = Image.fromarray(ring, 'L').filter(ImageFilter.GaussianBlur(0.7 * S))
        base = Image.new('RGBA', (W, W), color + (0,))
        base.putalpha(m)
        base.alpha_composite(self.img)
        self.img = base

    def save(self, path):
        self.halo()
        out = self.img.resize((N, N), Image.LANCZOS)
        out.save(path, optimize=True)
        return out

def rot(m, angle, cx=64, cy=64):
    return m.rotate(angle, center=(cx * S, cy * S), resample=Image.BICUBIC)

def ring_rrect(ic, x0, y0, x1, y1, r, width):
    outer = ic.rrect(x0, y0, x1, y1, r)
    inner = ic.rrect(x0 + width, y0 + width, x1 - width, y1 - width, max(1, r - width))
    return ImageChops.subtract(outer, inner)
