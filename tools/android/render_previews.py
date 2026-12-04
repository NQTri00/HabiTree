"""Render manifest-selected or workspace-wide Compose previews."""

import argparse
from collections import Counter
import json
from pathlib import Path
import re
import subprocess
import sys


MANIFESTS = (
    "docs/bio-parity/preview-jobs.json",
    "docs/localization/preview-jobs-en.json",
    "docs/localization/preview-jobs-vi.json",
    "docs/bio-parity/component-preview-jobs.json",
    "docs/bio-parity/same-file-preview-jobs.json",
)

def read_render_report(report: Path) -> dict:
    try:
        text = report.read_text(encoding="utf-8")
    except UnicodeDecodeError:
        if sys.platform != "win32":
            raise
        text = report.read_text(encoding="mbcs")
    payload = re.search(r'(?m)^\{\s*"success"\s*:', text)
    if not payload:
        raise ValueError(f"Android CLI did not emit a preview result in {report}")
    data, _ = json.JSONDecoder().raw_decode(text, payload.start())
    return data


def preview_methods(root: Path) -> dict[str, int]:
    methods = {}
    for relative_path in MANIFESTS:
        manifest = root / relative_path
        for job in json.loads(manifest.read_text(encoding="utf-8-sig")):
            source = root / job["source"]
            code = source.read_text(encoding="utf-8-sig")
            package = re.search(r"(?m)^\s*package\s+([\w.]+)", code)
            jvm_name = re.search(r'(?m)^\s*@file:JvmName\("([^"]+)"\)', code)
            function = job["preview"]
            declaration = re.search(
                rf"((?:@Preview\([^)]*\)\s*)+)@Composable\s+(?:private\s+)?fun\s+{re.escape(function)}\s*\(",
                code,
            )
            if not package or not declaration:
                raise ValueError(f"Cannot resolve {function} in {source}")
            facade = jvm_name.group(1) if jvm_name else source.stem + "Kt"
            fqn = f"{package.group(1)}.{facade}.{function}"
            if fqn in methods:
                raise ValueError(f"Duplicate preview method {fqn}")
            methods[fqn] = declaration.group(1).count("@Preview(")
    return methods


def run_cli(root: Path, command: list[str], report: Path) -> dict:
    with report.open("w", encoding="utf-8") as stream:
        subprocess.run(command, cwd=root, stdout=stream, check=True)
    data = read_render_report(report)
    if not data.get("success"):
        raise ValueError(f"Android CLI reported failure in {report}")
    return data


def check_images(data: dict, expected: Counter, seen_images: set[Path], parameterized: set[str]) -> None:
    present = Counter()
    for result in data["results"]:
        path = result.get("imagePath")
        if not path:
            raise ValueError(f"Preview has no rendered image: {result}")
        image = Path(path).resolve()
        if image.is_file() and image.stat().st_size and image not in seen_images:
            present[result["methodFqn"]] += 1
            seen_images.add(image)
        else:
            raise ValueError(f"Preview image is missing, empty, or duplicated: {image}")
    extra = (present - expected)
    unexpected = Counter({method: count for method, count in extra.items() if method not in parameterized or method not in expected})
    if expected - present or unexpected:
        raise ValueError(
            f"Compose preview coverage differs. Missing: {expected - present}. Unexpected: {unexpected}."
        )


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--cli", type=Path, required=True)
    parser.add_argument("--sdk", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--discover-all", action="store_true", help="Include previews in workspace dependencies.")
    parser.add_argument("--offline", action="store_true", help="Use Gradle's local caches and one worker.")
    parser.add_argument("--batch-size", type=int, help="Maximum preview methods per render command.")
    args = parser.parse_args()
    if args.batch_size is not None and args.batch_size < 1:
        parser.error("--batch-size must be positive")

    root = Path(__file__).resolve().parents[2]
    output = args.output.resolve()
    output.mkdir(parents=True, exist_ok=False)
    cli = str(args.cli.resolve())
    options = [f"--sdk={args.sdk.resolve()}", f"gradle://{root.as_posix()}?:app", "--format=json"]
    gradle = ["--", "--no-daemon", "--max-workers=1" if args.offline else "--max-workers=2"]
    if args.offline:
        gradle.append("--offline")

    manifest = Counter(preview_methods(root))
    wanted = manifest
    parameterized = set()
    if args.discover_all:
        discovered = run_cli(
            root, [cli, "preview", "list", "--all", *options, *gradle], output / "discovery.json"
        )
        wanted = Counter(item["methodFqn"] for item in discovered["previews"])
        parameterized = {item["methodFqn"] for item in discovered["previews"] if item.get("parameterProvider")}
        if manifest - wanted:
            raise ValueError(f"Manifest previews missing from Android Studio discovery: {manifest - wanted}")
        print(f"Discovered {sum(wanted.values())} variants, including {sum((wanted - manifest).values())} outside manifests.", flush=True)

    methods = sorted(wanted)
    batch_size = args.batch_size or (150 if args.discover_all else len(methods))
    seen_images = set()
    results = []
    for start in range(0, len(methods), batch_size):
        batch = methods[start:start + batch_size]
        batch_output = output if len(methods) <= batch_size else output / f"batch-{start // batch_size:02d}"
        batch_output.mkdir(exist_ok=True)
        command = [
            cli, "preview", "render", *options, f"--output={batch_output / 'png'}",
            *(f"--fqn={method}" for method in batch), *gradle,
        ]
        data = run_cli(root, command, batch_output / "render.json")
        check_images(data, Counter({method: wanted[method] for method in batch}), seen_images, parameterized)
        results.extend(data["results"])
        print(f"Verified {start + len(batch)}/{len(methods)} methods and rendered {len(results)} images.", flush=True)

    if len(methods) > batch_size:
        with (output / "render.json").open("w", encoding="utf-8") as report:
            json.dump({"success": True, "results": results}, report, ensure_ascii=False, indent=2)
    print(f"Rendered all {len(seen_images)} Compose previews from {len(wanted)} methods.")


if __name__ == "__main__":
    main()
