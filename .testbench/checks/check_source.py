"""Read-only source guards for SCUS. Exits 1 and lists the failures."""

import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
STRINGS = ROOT / "composeApp/src/commonMain/composeResources/values/strings.xml"

names = {}
for node in ET.parse(STRINGS).getroot().findall("string"):
    names[node.get("name")] = node.text or ""

sources = [
    path
    for module in ("composeApp", "androidCMP")
    for path in (ROOT / module / "src").rglob("*.kt")
]
errors = [] if sources else ["no Kotlin sources found"]

# "SYSTEM"/"follow_system" may only be coerced inside AppKit, never offered by the app.
follow_system = re.compile(r"Follow System|follow_system|ThemeMode\.SYSTEM|isSystemInDarkTheme")
for path in sources:
    text = path.read_text(encoding="utf-8")
    rel = path.relative_to(ROOT).as_posix()
    if follow_system.search(text):
        errors.append(f"{rel}: follow-system theme reference")
    for key in re.findall(r"Res\.string\.(\w+)", text):
        if key not in names:
            errors.append(f"{rel}: missing string '{key}'")

for key, value in names.items():
    if re.search(r"(?<!%)%[sd]", value):
        errors.append(f"strings.xml: '{key}' uses a non-positional format argument")

print("\n".join(errors) if errors else f"OK: {len(sources)} files, {len(names)} strings")
sys.exit(1 if errors else 0)
