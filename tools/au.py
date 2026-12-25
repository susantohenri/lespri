#!/usr/bin/env python3
"""Minimal Android UI helper for lespri screenshots (adb + uiautomator)."""
import os
import re
import subprocess
import sys
import tempfile
import time
import xml.etree.ElementTree as ET

ADB = ["adb"]


def sh(*args, check=True, input_bytes=None):
    p = subprocess.run(args, input=input_bytes, capture_output=True)
    if check and p.returncode != 0:
        raise RuntimeError(f"{args} failed: {p.stderr.decode(errors='replace')}")
    return p


def shot(path):
    os.makedirs(os.path.dirname(path) or ".", exist_ok=True)
    with open(path, "wb") as f:
        p = subprocess.run(ADB + ["exec-out", "screencap", "-p"], stdout=f)
    if p.returncode != 0:
        raise RuntimeError("screencap failed")
    return path


def ui_xml():
    last = None
    for attempt in range(3):
        sh(*ADB, "shell", "uiautomator", "dump", "/sdcard/ui.xml", check=False)
        data = sh(*ADB, "exec-out", "cat", "/sdcard/ui.xml", check=False).stdout
        if data.strip():
            try:
                root = ET.fromstring(data)
                nodes = []
                for n in root.iter("node"):
                    nodes.append({
                        "text": n.get("text", ""),
                        "desc": n.get("content-desc", ""),
                        "bounds": n.get("bounds", ""),
                        "class": n.get("class", ""),
                        "clickable": n.get("clickable") == "true",
                        "checkable": n.get("checkable") == "true",
                        "checked": n.get("checked") == "true",
                        "selected": n.get("selected") == "true",
                        "enabled": n.get("enabled") == "true",
                        "package": n.get("package", ""),
                    })
                return nodes
            except ET.ParseError as e:
                last = e
        time.sleep(1)
    raise RuntimeError(f"uiautomator dump failed: {last}")


def parse_bounds(b):
    m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", b or "")
    if not m:
        return None
    x1, y1, x2, y2 = map(int, m.groups())
    return x1, y1, x2, y2


def center(n):
    b = parse_bounds(n["bounds"])
    if not b:
        return None
    return (b[0] + b[2]) // 2, (b[1] + b[3]) // 2


def find(text=None, desc=None, exact=True, clickable_only=False):
    nodes = ui_xml()
    out = []
    for n in nodes:
        hay = n["text"] if exact else n["text"]
        if text is not None:
            if exact:
                ok = n["text"].strip() == text.strip()
            else:
                ok = text.lower() in n["text"].lower()
            if not ok:
                continue
        if desc is not None:
            if exact:
                ok = n["desc"].strip() == desc.strip()
            else:
                ok = desc.lower() in n["desc"].lower()
            if not ok:
                continue
        if clickable_only and not n["clickable"]:
            continue
        out.append(n)
    return out


def tap_text(text, idx=0, exact=True, clickable_only=False, timeout=40):
    import time
    deadline = time.time() + timeout
    while time.time() < deadline:
        nodes = find(text, exact=exact, clickable_only=clickable_only)
        if len(nodes) > idx:
            c = center(nodes[idx])
            if c:
                sh(*ADB, "shell", "input", "tap", str(c[0]), str(c[1]))
                return c, len(nodes)
        time.sleep(0.5)
    raise RuntimeError(f"text not found: {text!r} idx={idx} exact={exact}")


def tap_desc(desc, idx=0, exact=True, timeout=40):
    return tap_text(None, idx=idx, exact=exact, clickable_only=False) if False else _tap(desc=desc, idx=idx, exact=exact, timeout=timeout)


def _tap(desc=None, text=None, idx=0, exact=True, clickable_only=False, timeout=40):
    import time
    deadline = time.time() + timeout
    while time.time() < deadline:
        nodes = ui_xml()
        cand = []
        for n in nodes:
            if text is not None:
                ok = n["text"].strip() == text.strip() if exact else text.lower() in n["text"].lower()
            else:
                ok = n["desc"].strip() == desc.strip() if exact else desc.lower() in n["desc"].lower()
            if ok and (not clickable_only or n["clickable"]):
                cand.append(n)
        if len(cand) > idx:
            c = center(cand[idx])
            if c:
                sh(*ADB, "shell", "input", "tap", str(c[0]), str(c[1]))
                return c, len(cand)
        time.sleep(0.5)
    raise RuntimeError(f"not found desc={desc!r} text={text!r} idx={idx}")


def tap_xy(x, y):
    sh(*ADB, "shell", "input", "tap", str(x), str(y))


def back(times=1):
    for _ in range(times):
        sh(*ADB, "shell", "input", "keyevent", "4")


def home():
    sh(*ADB, "shell", "input", "keyevent", "3")


def launch():
    sh(*ADB, "shell", "am", "start", "-n", "com.lespri.app/.MainActivity")


def swipe(x1, y1, x2, y2, dur=300):
    sh(*ADB, "shell", "input", "swipe", str(x1), str(y1), str(x2), str(y2), str(dur))


def text_now():
    return "\n".join(n["text"] for n in ui_xml() if n["text"].strip())


def dump(short=200):
    for n in ui_xml():
        if n["text"].strip() or n["desc"].strip():
            label = n["text"] if n["text"].strip() else n["desc"]
            print(f"{label[:short]!r} {n['bounds']} clickable={n['clickable']} desc={n['desc'][:60]!r}")


if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd == "shot":
        shot(sys.argv[2])
    elif cmd == "dump":
        dump()
    elif cmd == "tap":
        tap_text(sys.argv[2])
    elif cmd == "back":
        back(int(sys.argv[2]) if len(sys.argv) > 2 else 1)
    elif cmd == "home":
        home()
    elif cmd == "swipe":
        swipe(*map(int, sys.argv[2:6]))
    elif cmd == "text":
        print(text_now())