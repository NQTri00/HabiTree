"""Pair the reviewed phone-reference screenshots with a local Android render report."""

import argparse
import csv
from html import escape
import json
from pathlib import Path
import re
import struct

from render_previews import read_render_report


LOCALES = {
    "Default": ("docs/bio-parity/preview-jobs.json", None),
    "English": ("docs/localization/preview-jobs-en.json", None),
    # The browser archive is Vietnamese. localization-review contains Compose renders.
    "Vietnamese": ("docs/localization/preview-jobs-vi.json", "evidence/visual-review"),
}


def png_dimensions(path: Path) -> tuple[int, int]:
    with path.open("rb") as image:
        header = image.read(24)
    if header[:16] != b"\x89PNG\r\n\x1a\n\x00\x00\x00\rIHDR":
        raise ValueError(f"Invalid PNG header: {path}")
    return struct.unpack(">II", header[16:])


def comparison_rows(
    root: Path,
    web: Path,
    images: dict[str, list[Path]],
    references: dict[tuple[str, str], Path],
) -> list[dict]:
    rows = []
    for locale, (manifest, archive) in LOCALES.items():
        for job in json.loads((root / manifest).read_text(encoding="utf-8-sig")):
            source = root / job["source"]
            code = source.read_text(encoding="utf-8-sig")
            package = re.search(r"(?m)^\s*package\s+([\w.]+)", code).group(1)
            jvm_name = re.search(r'(?m)^\s*@file:JvmName\("([^"]+)"\)', code)
            facade = jvm_name.group(1) if jvm_name else source.stem + "Kt"
            method = f"{package}.{facade}.{job['preview']}"
            paths = images.get(method, [])
            if len(paths) != 1:
                raise ValueError(f"Expected one image per screen or popup scenario: {method}")
            path = paths[0]
            override = references.pop((locale, job["name"]), None)
            archived = web / archive / job["web"] if archive and job.get("web") and not job.get("nativeOnly") else None
            reference = override or archived
            android_size = png_dimensions(path)
            web_size = png_dimensions(reference) if reference and reference.is_file() else None
            if reference is None:
                status = "Android only"
            elif web_size is None:
                status = "Missing archive image"
            else:
                status = "Same canvas" if web_size == android_size else "Different canvas"
            rows.append({
                "locale": locale, "scenario": job["name"], "status": status,
                "android_size": "%d × %d" % android_size,
                "web_size": "%d × %d" % web_size if web_size else "",
                "android": str(path), "web": str(reference) if reference else "",
                "web_source": "Supplied web capture" if override else "Archived web" if archived else "",
            })
    if references:
        raise ValueError(f"Unknown reference overrides: {sorted(references)}")
    return rows


def figure(label: str, path: str, size: str) -> str:
    url = escape(Path(path).as_uri(), quote=True)
    return (
        f'<figure><figcaption>{escape(label)} · {escape(size)}</figcaption>'
        f'<a href="{url}"><img loading="lazy" src="{url}" alt="{escape(label)}"></a></figure>'
    )


def gallery(rows: list[dict], revision: str) -> str:
    sections = []
    for locale in LOCALES:
        cards = []
        for row in rows:
            if row["locale"] != locale:
                continue
            android = figure("Android Compose", row["android"], row["android_size"])
            web = figure(row["web_source"], row["web"], row["web_size"]) if row["web_size"] else ""
            cards.append(
                f'<details><summary>{escape(row["scenario"])} · {escape(row["status"])}</summary>'
                f'<div class="pair">{web}{android}</div></details>'
            )
        sections.append(f'<section id="{locale.lower()}"><h2>{locale}</h2>{"".join(cards)}</section>')
    nav = " · ".join(f'<a href="#{locale.lower()}">{locale}</a>' for locale in LOCALES)
    return (
        '<!doctype html><html lang="en"><meta charset="utf-8">'
        '<meta name="viewport" content="width=device-width,initial-scale=1">'
        '<title>HabiTree Android and web comparison</title>'
        '<style>body{margin:24px;color:#23382b;background:#f7f8f2;font:16px system-ui}'
        'nav{position:sticky;top:0;background:#f7f8f2;padding:12px 0}'
        'details{border-bottom:1px solid #d8dfd3;padding:10px 0}summary{cursor:pointer}'
        '.pair{display:flex;gap:18px;overflow:auto;align-items:start;margin-top:12px}'
        'figure{margin:0}figcaption{margin-bottom:8px}img{display:block}</style>'
        f'<h1>HabiTree Android and web comparison</h1><p>Android revision {escape(revision)}. '
        'Archived web captures can predate branding and layout revisions. Images appear at native dimensions.</p>'
        f'<nav>{nav}</nav>{"".join(sections)}</html>'
    )


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--render", type=Path, required=True)
    parser.add_argument("--web", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--revision", required=True)
    parser.add_argument("--references", type=Path, help="CSV of locale, scenario and web image overrides.")
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[2]
    report = read_render_report(args.render)
    if not report.get("success"):
        raise ValueError("Compose render failed")
    images = {}
    for item in report["results"]:
        if not item.get("imagePath"):
            raise ValueError(f"Preview has no image: {item['methodFqn']}")
        images.setdefault(item["methodFqn"], []).append(Path(item["imagePath"]).resolve())

    references = {}
    if args.references:
        with args.references.open(encoding="utf-8-sig", newline="") as stream:
            for row in csv.DictReader(stream):
                key = (row["locale"], row["scenario"])
                if key in references:
                    raise ValueError(f"Duplicate reference override: {key}")
                reference = (args.references.resolve().parent / row["web"]).resolve(strict=True)
                if reference.is_relative_to(args.web.resolve() / "localization-review"):
                    raise ValueError(f"Compose archive cannot supply a web reference: {reference}")
                png_dimensions(reference)
                references[key] = reference
    rows = comparison_rows(root, args.web.resolve(), images, references)
    output = args.output.resolve()
    output.mkdir(parents=True, exist_ok=False)
    with (output / "comparison.csv").open("w", encoding="utf-8", newline="") as stream:
        writer = csv.DictWriter(stream, fieldnames=list(rows[0]))
        writer.writeheader()
        writer.writerows(rows)
    (output / "index.html").write_text(gallery(rows, args.revision), encoding="utf-8")
    print(f"Wrote {len(rows)} preview scenarios to {output}")


if __name__ == "__main__":
    main()
