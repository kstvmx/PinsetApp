#!/usr/bin/env python3
"""Генерирует цветные значки категорий res/drawable/ic_cat_<id>.xml (круг + белый символ, 108x108).
Один и тот же ресурс используется и в списке приложения, и в ярлыках на рабочем столе.
Запуск из корня проекта: python3 tools/gen_icons.py"""
import math, pathlib
OUT = pathlib.Path(__file__).resolve().parent.parent / "app/src/main/res/drawable"
W = "#FFFFFF"
def circ(cx, cy, r): return f"M{cx-r:.1f},{cy:.1f}a{r},{r} 0 1,0 {2*r},0a{r},{r} 0 1,0 {-2*r},0Z"
def stroke(d, w=4.5, c=W): return f'<path android:pathData="{d}" android:strokeColor="{c}" android:strokeWidth="{w}" android:strokeLineCap="round" android:strokeLineJoin="round" />'
def fill(d, c=W, sw=0): 
    s = f' android:strokeColor="{c}" android:strokeWidth="{sw}" android:strokeLineJoin="round"' if sw else ""
    return f'<path android:pathData="{d}" android:fillColor="{c}"{s} />'
def arc_up(cx, cy, r, half=45):
    a = math.radians(half); dx, dy = r*math.sin(a), r*math.cos(a)
    return f"M{cx-dx:.1f},{cy-dy:.1f}A{r},{r} 0 0 1 {cx+dx:.1f},{cy-dy:.1f}"
def arc_right(cx, cy, r, half=50):
    a = math.radians(half); dx, dy = r*math.cos(a), r*math.sin(a)
    return f"M{cx+dx:.1f},{cy-dy:.1f}A{r},{r} 0 0 1 {cx+dx:.1f},{cy+dy:.1f}"
def rays(cx, cy, r1, r2, n=8):
    return "".join(f"M{cx+r1*math.cos(2*math.pi*i/n):.1f},{cy+r1*math.sin(2*math.pi*i/n):.1f}L{cx+r2*math.cos(2*math.pi*i/n):.1f},{cy+r2*math.sin(2*math.pi*i/n):.1f}" for i in range(n))

def sq(x, y, s=14): return f"M{x},{y}h{s}v{s}h{-s}Z"
ICONS = {
 "network":  ("#378ADD", [fill(circ(54,68,3.4))] + [stroke(arc_up(54,68,r), 4.5) for r in (13,23,33)]),
 "display":  ("#BA7517", [stroke(circ(54,54,9),4), stroke(rays(54,54,16,22),4)]),
 "sound":    ("#D4537E", [fill("M34,47H43L54,38V70L43,61H34Z", W, 2), stroke(arc_right(57,54,11),4), stroke(arc_right(57,54,20),4)]),
 "battery":  ("#639922", [stroke("M33,43H67V65H33Z",4), fill("M69,50H74V58H69Z"), fill("M39,48H55V60H39Z")]),
 "storage":  ("#6D7B8D", [stroke("M34,44H74V66H34Z",4), fill(circ(65,55,2.8)), stroke("M40,55H52",4.5)]),
 "apps":     ("#D85A30", [fill(sq(x,y), W, 2.5) for x in (36,58) for y in (36,58)]),
 "security": ("#1D9E75", [fill("M38,52H70V74H38Z", W, 3), stroke("M45,52V45A9,9 0 0 1 63,45V52",4.5), fill(circ(54,60.5,3.2),"#1D9E75"), stroke("M54,61V67",3,"#1D9E75")]),
 "accounts": ("#7F77DD", [fill(circ(54,43,9.5)), fill("M35,76A19,17 0 0 1 73,76Z")]),
 "language": ("#185FA5", [stroke(circ(54,54,21),3.5), stroke("M33,54H75",3.5), stroke("M54,33A10,21 0 0 1 54,75A10,21 0 0 1 54,33Z",3.5)]),
 "access":   ("#993556", [fill(circ(54,36,5.5)), stroke("M36,47H72",4.5), stroke("M54,47V62M54,62L45.5,76M54,62L62.5,76",4.5)]),
 "special":  ("#4B4FB0", [stroke(circ(43,54,9),4), stroke("M52,54H78",4.5), stroke("M68,54V63M76,54V61",4.5)]),
 "system":   ("#5F5E5A", [stroke(circ(54,54,21),3.5), fill(circ(54,43.5,2.8)), stroke("M54,52V65",4.5)]),
}
for name, (color, parts) in ICONS.items():
    body = "\n    ".join([fill(circ(54,54,48), color)] + parts)
    (OUT / f"ic_cat_{name}.xml").write_text(
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        '    android:width="108dp" android:height="108dp"\n'
        '    android:viewportWidth="108" android:viewportHeight="108">\n    '
        + body + "\n</vector>\n", encoding="utf-8")
print(len(ICONS), "icons")
