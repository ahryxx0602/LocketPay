#!/usr/bin/env python3
"""LocketPay Documentation Coordinate, Pure-GFM Anchor & Traceability Auditor."""
import json
import re
import sys
import unicodedata
from pathlib import Path

ROOT = Path(__file__).resolve().parents[4]


def gfm_slug(heading_text: str) -> str:
    text = re.sub(r'\[([^\]]+)\]\([^)]+\)', r'\1', heading_text)
    text = text.strip().lower()
    out = []
    for ch in text:
        cat = unicodedata.category(ch)
        if cat.startswith('L') or cat.startswith('N') or ch in ('_', '-'):
            out.append(ch)
        elif ch.isspace():
            out.append('-')
    return ''.join(out)


def extract_headings(md_path: Path) -> set[str]:
    slugs = set()
    counts = {}
    in_code = False
    for line in md_path.read_text(encoding='utf-8').splitlines():
        if line.strip().startswith('```'):
            in_code = not in_code
            continue
        if in_code:
            continue
        m = re.match(r'^(#{1,6})\s+(.+)$', line)
        if m:
            base = gfm_slug(m.group(2))
            if base in counts:
                counts[base] += 1
                slugs.add(f"{base}-{counts[base]}")
            else:
                counts[base] = 0
                slugs.add(base)
    return slugs


def main() -> int:
    md_files = [
        p for p in [ROOT / "README.md", ROOT / "AGENTS.md"] if p.is_file()
    ]
    if (ROOT / "plans").is_dir():
        md_files.extend(sorted((ROOT / "plans").glob("*.md")))
    md_files.extend(
        sorted(p for p in (ROOT / "docs").rglob("*.md") if "/en/" not in p.as_posix())
    )

    heading_cache = {p.resolve(): extract_headings(p) for p in md_files}
    broken_files = []
    broken_anchors = []
    total_links = 0
    total_anchor_links = 0

    link_re = re.compile(r'(?<!\!)\[([^\]]+)\]\(([^)]+)\)')

    for md in md_files:
        in_code = False
        for lineno, line in enumerate(md.read_text(encoding='utf-8').splitlines(), 1):
            if line.strip().startswith('```'):
                in_code = not in_code
                continue
            if in_code:
                continue
            for m in link_re.finditer(line):
                label, target = m.group(1), m.group(2).strip()
                if target.startswith(('http://', 'https://', 'mailto:', 'conversation://', 'file://')):
                    continue
                total_links += 1
                if '#' in target:
                    rel_path, anchor = target.split('#', 1)
                    total_anchor_links += 1
                else:
                    rel_path, anchor = target, None
                target_file = (md.parent / rel_path).resolve() if rel_path else md.resolve()
                if not target_file.exists():
                    broken_files.append((md.relative_to(ROOT), lineno, label, target))
                    continue
                if anchor:
                    if target_file not in heading_cache and target_file.suffix == '.md':
                        heading_cache[target_file] = extract_headings(target_file)
                    valid_slugs = heading_cache.get(target_file, set())
                    if anchor not in valid_slugs:
                        broken_anchors.append((md.relative_to(ROOT), lineno, label, target))

    print(f"=== Audited {len(md_files)} Vietnamese Markdown files ({total_links} links, {total_anchor_links} #anchor links) ===")
    print(f"[1] Broken file paths: {len(broken_files)}")
    for f, ln, lbl, tgt in broken_files:
        print(f"  - {f}:{ln} [{lbl}]({tgt})")

    print(f"[2] Broken pure-GFM #anchors: {len(broken_anchors)}")
    for f, ln, lbl, tgt in broken_anchors:
        print(f"  - {f}:{ln} [{lbl}]({tgt})")

    id_re = re.compile(
        r'\b(GOAL-\d{2}|ACTOR-[A-Z-]+|REQ-[A-Z]+-\d{2}|AC-[A-Z]+-\d{2}|AGG-[A-Z-]+|EVT-\d{2}|'
        r'TBL-[A-Z-]+|V-OCR-EVAL-SANITIZED|REDIS-[A-Z-]+|API-[A-Z]+-\d{2}|TRN-\d{2}|'
        r'FE-(?:ARCH|DS|SCR|STATE|QA)-\d{2})\b'
    )

    all_ids = {}
    for md in md_files:
        if md.name == "04.master-traceability-matrix.md":
            continue
        for m in id_re.finditer(md.read_text(encoding='utf-8')):
            all_ids.setdefault(m.group(1), set()).add(str(md.relative_to(ROOT)))

    matrix_path = ROOT / "docs/05-architecture-fsm/04.master-traceability-matrix.md"
    matrix_ids = set(id_re.findall(matrix_path.read_text(encoding='utf-8')))
    missing_in_matrix = sorted(set(all_ids.keys()) - matrix_ids)

    print(f"[3] Total unique IDs across docs: {len(all_ids)} | Missing in 04.master-traceability-matrix.md: {len(missing_in_matrix)}")
    for mid in missing_in_matrix:
        print(f"  - {mid} (seen in: {sorted(all_ids[mid])[:3]})")

    postman_path = ROOT / "docs/locketpay-postman-collection.json"
    if not postman_path.is_file():
        print("[4] Postman Collection: MISSING (docs/locketpay-postman-collection.json)")
        return 1
    pm_data = json.loads(postman_path.read_text(encoding='utf-8'))
    pm_items = sum(len(folder.get("item", [])) for folder in pm_data.get("item", []))
    print(f"[4] Postman Collection valid JSON: YES ({pm_items} public REST endpoints)")

    if broken_files or broken_anchors or missing_in_matrix:
        print("=== [FAIL] Structural Documentation Audit: FAIL. Fix issues above. ===")
        return 1

    print("=== [PASS] Structural Documentation Audit: PASS ===")
    print("Note: Script verifies file links, GFM #anchors, Matrix ID coverage, and Postman JSON syntax/count.")
    print("      Semantic alignment (Postman payloads vs API spec, FSM vs DB checks, AC coverage) requires human/AI review.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
