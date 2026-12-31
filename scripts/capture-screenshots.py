#!/usr/bin/env python3
"""Capture the screenshots used by the README and the website.

.github/workflows/screenshots.yml boots an emulator, installs the release APK,
seeds a small music library and runs this script. Shots are written to the
directory given as the first argument (default: screenshots/), together with the
accessibility dump taken right before each shot, so a run that misses a screen
shows exactly what was on it.

Navigation reads the accessibility tree: a shot is only taken when the screen it
belongs to was actually reached, and a step that cannot find its target is
reported and skipped instead of producing a wrong picture.
"""

import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PKG = "com.abdullah4xx.audix"
ACTIVITY = "com.abdullah4xx.audix.MainActivity"
OUT = Path(sys.argv[1] if len(sys.argv) > 1 else "screenshots")
OUT.mkdir(parents=True, exist_ok=True)

captured, skipped = [], []


def adb(*args, binary=False):
    return subprocess.run(["adb", *args], capture_output=True, text=not binary)


def tree():
    for _ in range(4):
        adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
        raw = adb("shell", "cat", "/sdcard/ui.xml").stdout.strip()
        if raw.startswith("<?xml"):
            try:
                return ET.fromstring(raw)
            except ET.ParseError:
                pass
        time.sleep(1)
    return None


def label(node):
    parts = ((node.get("text") or ""), (node.get("content-desc") or ""))
    return " ".join(p for p in parts if p).strip()


def labels(root):
    seen = []
    if root is None:
        return seen
    for node in root.iter("node"):
        text = label(node)
        if text and text not in seen:
            seen.append(text)
    return seen


def sig(root):
    return "|".join(labels(root))


def bounds(node):
    match = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", node.get("bounds") or "")
    if not match:
        return None
    x1, y1, x2, y2 = (int(v) for v in match.groups())
    return x1, y1, x2, y2


def centre(node):
    box = bounds(node)
    if not box:
        return None
    x1, y1, x2, y2 = box
    return (x1 + x2) // 2, (y1 + y2) // 2


def clickable_centre(root, node):
    """Tap the nearest clickable ancestor: Compose keeps the label on a child."""
    parent = {child: par for par in root.iter() for child in par}
    current = node
    while current is not None:
        if current.get("clickable") == "true" and centre(current):
            return centre(current)
        current = parent.get(current)
    return centre(node)


def find(root, wanted, exact=False):
    if root is None:
        return None
    needle = wanted.lower()
    for node in root.iter("node"):
        text = label(node).lower()
        if not text:
            continue
        if (text == needle) if exact else (needle in text):
            if centre(node):
                return node
    return None


def find_last(root, wanted):
    """Lowest matching node on screen: the player bar sits under the list."""
    if root is None:
        return None
    needle = wanted.lower()
    hit = None
    for node in root.iter("node"):
        if needle in label(node).lower() and centre(node):
            hit = node
    return hit


def tap_at(x, y):
    adb("shell", "input", "tap", str(x), str(y))


def tap(wanted, exact=False, scrolls=2, settle=1.6, tries=3):
    """Tap a labelled control, retrying until the screen actually changes.

    The node's own centre is tried first: icon buttons in the dock carry their
    label on a child whose bounds are the real hit area, and walking up to a
    clickable ancestor there lands on the whole menu instead of the button.
    """
    found = False
    for attempt in range(scrolls + 1):
        root = tree()
        node = find(root, wanted, exact)
        if node is None:
            if attempt < scrolls:
                adb("shell", "input", "swipe", "540", "1600", "540", "900", "250")
                time.sleep(0.9)
            continue
        found = True
        before = sig(root)
        own = centre(node)
        ancestor = clickable_centre(root, node)
        points = [own] + ([ancestor] if ancestor and ancestor != own else []) + [own]
        for x, y in points * tries:
            tap_at(x, y)
            time.sleep(settle)
            now = tree()
            if now is not None and sig(now) != before:
                return True
        return False
    return False


def shot(name, root=None):
    root = root if root is not None else tree()
    if root is not None:
        (OUT / (name + ".xml")).write_text(ET.tostring(root, encoding="unicode"), encoding="utf-8")
    (OUT / (name + ".png")).write_bytes(adb("exec-out", "screencap", "-p", binary=True).stdout)
    captured.append(name)
    print("captured " + name)


def step(name, reached, root=None):
    if reached:
        shot(name, root)
    else:
        skipped.append(name)
        print("skipped " + name)


def on_tour(root):
    return root is not None and any("Welcome to " in text for text in labels(root))


def dismiss_tour():
    root = tree()
    if not on_tour(root):
        return root
    print("onboarding visible, dismissing")
    tap("Skip", scrolls=0, settle=2.0)
    root = tree()
    if on_tour(root):
        # BackHandler on the first tour page finishes the tour.
        adb("shell", "input", "keyevent", "4")
        time.sleep(2.0)
        root = tree()
    if on_tour(root):
        adb("shell", "input", "keyevent", "4")
        time.sleep(2.0)
        root = tree()
    return root


def clear_dialogs(root=None, rounds=4):
    """Dismiss the runtime-permission dialogs the app raises on first run.

    The library asks for nearby-device access on Android 12+; the dialog sits
    over the list and every later step would be skipped while it is up.
    """
    for _ in range(rounds):
        root = root if root is not None else tree()
        if root is None:
            return None
        texts = labels(root)
        if any(t.strip().lower() == "allow" for t in texts):
            print("permission dialog, allowing")
            tap("Allow", exact=True, scrolls=0, settle=1.8)
            root = tree()
            continue
        break
    return root


# The shots must show one known look, whatever the build's default is.
CAPTURE_STYLE = "INKLET"   # Ink & paper
CAPTURE_THEME = "DARK"

PREF_FILE = "audix_install_state.xml"
DATASTORE_FILE = "auxio_settings.preferences_pb"


def _varint(value):
    out = bytearray()
    while True:
        byte = value & 0x7F
        value >>= 7
        out.append(byte | (0x80 if value else 0))
        if not value:
            return bytes(out)


def _pb_string(field, text):
    data = text.encode()
    return bytes([(field << 3) | 2]) + _varint(len(data)) + data


def _preferences_pb(pairs):
    """Encode androidx.datastore PreferencesProto: map<string, Value{string}>."""
    out = bytearray()
    for key, value in pairs:
        value_msg = _pb_string(5, value)
        entry = _pb_string(1, key) + bytes([0x12]) + _varint(len(value_msg)) + value_msg
        out += bytes([0x0A]) + _varint(len(entry)) + entry
    return bytes(out)


def seed_look(style=CAPTURE_STYLE, theme=CAPTURE_THEME):
    """Write the appearance the shots should show before the app is started.

    The appearance lives in two places: the install snapshot (SharedPreferences,
    read as the very first value) and the DataStore flow that replaces it a
    moment later. Both are written, so the look is the same on every launch and
    the onboarding tour does not appear.
    """
    prefs = (
        "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n"
        "<map>\n"
        f"    <string name=\"snap_theme_mode\">{theme}</string>\n"
        f"    <string name=\"snap_visual_style\">{style}</string>\n"
        "    <boolean name=\"first_install_onboarding_done\" value=\"true\" />\n"
        "</map>\n"
    )
    Path("/tmp/" + PREF_FILE).write_text(prefs, encoding="utf-8")
    Path("/tmp/" + DATASTORE_FILE).write_bytes(
        _preferences_pb([("theme_mode", theme), ("visual_style", style)])
    )

    adb("root")
    adb("wait-for-device")
    time.sleep(2)
    adb("shell", "am", "force-stop", PKG)
    for local, remote in (
        (PREF_FILE, "shared_prefs/" + PREF_FILE),
        (DATASTORE_FILE, "files/datastore/" + DATASTORE_FILE),
    ):
        adb("push", "/tmp/" + local, "/data/local/tmp/" + local)
        adb("shell", "mkdir", "-p", os.path.dirname("/data/data/" + PKG + "/" + remote))
        adb("shell", "cp", "/data/local/tmp/" + local, "/data/data/" + PKG + "/" + remote)
        target = "/data/data/" + PKG + "/" + remote
        owner = adb("shell", "stat", "-c", "%u:%g", "/data/data/" + PKG).stdout.strip()
        adb("shell", "chown", owner, target)
    out = adb("shell", "cat", "/data/data/" + PKG + "/files/datastore/" + DATASTORE_FILE, binary=True)
    print("seeded look:", style, theme, "datastore bytes:", len(out.stdout or b""))


def wait_for_songs(timeout=60):
    deadline = time.time() + timeout
    root = tree()
    nudges = 0
    while time.time() < deadline:
        root = tree()
        if find(root, "Amber Light") or find(root, "Slow Tide"):
            return root
        if nudges < 4 and (find(root, "No songs found") or find(root, "Reload library")):
            # the app rescans MediaStore; give the scan a moment between nudges
            tap("Reload library", scrolls=0, settle=3.0)
            nudges += 1
        time.sleep(3)
    return root


def on_settings_screen(root):
    if root is None:
        return False
    return (find(root, "Customize") is not None or find(root, "About") is not None) and find(root, "Close menu") is None


def open_settings():
    """FAB -> fan-out -> gear -> quick actions -> All settings.

    Each step is a single tap and the whole walk is retried: tapping the gear
    only springs out its quick actions, and repeated taps in a retry loop just
    toggle the menu open and shut.
    """
    for _ in range(3):
        root = tree()
        if find(root, "Close menu") is not None:
            tap("Close menu", scrolls=0, settle=1.2, tries=1)
        if not tap("Open menu", scrolls=0, settle=1.8, tries=1):
            continue
        if tap("Settings", exact=True, scrolls=0, settle=2.2, tries=1):
            if on_settings_screen(tree()):
                return True
        if tap("All settings", scrolls=0, settle=2.2, tries=1):
            if on_settings_screen(tree()):
                return True
        time.sleep(1.0)
    return False


def capture_all(prefix=""):
    """Walk the app and capture the four screens, named with this pass's prefix."""
    root = dismiss_tour()
    root = clear_dialogs(root)
    root = wait_for_songs()
    print(prefix or "phone", "library:", " | ".join(labels(root)[:25]))
    step(prefix + "01-library", find(root, "Amber Light") is not None, root)

    # Now playing: start the seeded track, then open it from the player bar.
    started = tap("Amber Light", scrolls=0, settle=2.6)
    root = tree()
    bar = find_last(root, "Nour Ensemble") if root is not None else None
    if bar is not None:
        x, y = clickable_centre(root, bar)
        tap_at(x, y)
        time.sleep(2.2)
    root = tree()
    reached = started and any(
        find(root, word) is not None for word in ("Details", "Queue", "Shuffle")
    )
    step(prefix + "02-now-playing", reached, root)

    # Queue / playlist screen.
    queued = tap("Queue", scrolls=0, settle=2.0)
    root = tree()
    reached = queued and (find(root, "Slow Tide") is not None or find(root, "Night Walk") is not None)
    step(prefix + "03-queue", reached, root)

    adb("shell", "input", "keyevent", "4")
    time.sleep(1.2)
    adb("shell", "input", "keyevent", "4")
    time.sleep(1.5)

    opened = open_settings()
    root = tree()
    step(prefix + "04-settings", opened and on_settings_screen(root), root)


def main():
    print("display:", adb("shell", "wm", "size").stdout.strip(), adb("shell", "wm", "density").stdout.strip())
    seed_look()
    adb("shell", "am", "force-stop", PKG)
    adb("shell", "pm", "grant", PKG, "android.permission.READ_MEDIA_AUDIO")
    adb("shell", "pm", "grant", PKG, "android.permission.POST_NOTIFICATIONS")
    for permission in (
        "android.permission.BLUETOOTH_CONNECT",
        "android.permission.BLUETOOTH_SCAN",
    ):
        adb("shell", "pm", "grant", PKG, permission)
    started = adb("shell", "am", "start", "-W", "-n", PKG + "/" + ACTIVITY)
    print("am start:", started.stdout.strip() or started.stderr.strip())
    time.sleep(8)

    first = tree()
    if first is not None:
        (OUT / "00-launch.xml").write_text(ET.tostring(first, encoding="unicode"), encoding="utf-8")
        print("on screen:", " | ".join(labels(first)[:25]))

    capture_all("phone-")

    # Same walk again in a tablet window: 2560x1600 at 320dpi is a 1280x800dp
    # expanded window, which is what a tablet reports to the app.
    print("")
    print("--- tablet window ---")
    adb("shell", "wm", "size", "2560x1600")
    adb("shell", "wm", "density", "320")
    adb("shell", "am", "force-stop", PKG)
    time.sleep(2)
    adb("shell", "am", "start", "-W", "-n", PKG + "/" + ACTIVITY)
    time.sleep(10)
    capture_all("tablet-")
    adb("shell", "wm", "size", "reset")
    adb("shell", "wm", "density", "reset")

    print("")
    print("captured: " + str(len(captured)) + " -> " + ", ".join(captured))
    if skipped:
        print("skipped: " + ", ".join(skipped))
    print("files:")
    for path in sorted(OUT.iterdir()):
        print("  " + path.name + " " + str(path.stat().st_size))


if __name__ == "__main__":
    main()
