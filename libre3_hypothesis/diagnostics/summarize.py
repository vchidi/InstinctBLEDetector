"""Private, local-only diagnostic summary. No payloads, identifiers, times or values."""
import argparse
import io
import json
import re
import sys
import zipfile
from pathlib import Path

MAX_BYTES = 16 * 1024 * 1024
MAX_MEMBERS = 100
# Only broad transport-event categories; matches are not output.
PATTERNS = {
    "bluetooth_mentioned": r"\b(?:bluetooth|ble|gatt)\b",
    "nfc_mentioned": r"\bnfc\b",
    "connection_mentioned": r"\b(?:connect(?:ed|ion|ing)?|conexi[oó]n|conectad[oa])\b",
    "disconnect_mentioned": r"\b(?:disconnect(?:ed|ion|ing)?|desconexi[oó]n|desconectad[oa])\b",
    "timeout_mentioned": r"\b(?:timeout|timed out|tiempo de espera)\b",
    "retry_mentioned": r"\b(?:retry|retries|reconnect(?:ed|ion|ing)?|reintento|reconexi[oó]n)\b",
    "authorization_mentioned": r"\b(?:authentication|authorization|unauthorized|autenticaci[oó]n|autorizaci[oó]n)\b",
    "backfill_mentioned": r"\b(?:backfill|backfilling|historical data|historial)\b",
    "error_mentioned": r"\b(?:error|failed|failure|fallo|exception)\b",
}
RULES = {k: re.compile(v, re.I) for k,v in PATTERNS.items()}

class Unsupported(Exception):
    pass

def texts(path):
    if path.stat().st_size > MAX_BYTES:
        raise Unsupported()
    with path.open("rb") as f:
        raw = f.read(MAX_BYTES + 1)
    if len(raw) > MAX_BYTES:
        raise Unsupported()
    if zipfile.is_zipfile(io.BytesIO(raw)):
        with zipfile.ZipFile(io.BytesIO(raw)) as z:
            files = [x for x in z.infolist() if not x.is_dir()]
            if len(files) > MAX_MEMBERS or sum(x.file_size for x in files) > MAX_BYTES:
                raise Unsupported()
            for item in files:
                # Do not decrypt, recursively unpack, or use member names as paths.
                if item.flag_bits & 1:
                    yield None
                    continue
                try:
                    with z.open(item) as src:
                        data = src.read(item.file_size+1)
                    if len(data) != item.file_size:
                        raise Unsupported()
                    yield decode(data)
                except (RuntimeError, NotImplementedError, zipfile.BadZipFile):
                    yield None
    else:
        yield decode(raw)

def decode(data):
    try:
        # Restrict to text; never interpret an opaque or encrypted payload.
        s = data.decode("utf-8-sig")
        controls = sum(ord(c)<32 and c not in "\r\n\t" for c in s)
        if controls > 0:
            return None
        return s
    except UnicodeError:
        return None

def summarize(path):
    result = {"format":"diagnostic-counts-v1", "text_items":0, "skipped_items":0,
              "lines":0, "mentions":{k:0 for k in RULES}}
    for s in texts(path):
        if s is None:
            result["skipped_items"] += 1
            continue
        result["text_items"] += 1
        for line in s.splitlines():
            result["lines"] += 1
            for key, pattern in RULES.items():
                if pattern.search(line):
                    result["mentions"][key] += 1
    return result

def main():
    parser = argparse.ArgumentParser(description="Summarize local UTF-8 logs or ZIP; no sensitive text is emitted.")
    parser.add_argument("file", type=Path)
    args = parser.parse_args()
    try:
        print(json.dumps(summarize(args.file), indent=2))
    except (OSError, ValueError, Unsupported, zipfile.BadZipFile):
        # Do not expose paths or raw file content in an error.
        print(json.dumps({"format":"diagnostic-counts-v1", "status":"unsupported_or_unreadable"}))
        return 2
    return 0
if __name__ == "__main__":
    sys.exit(main())
