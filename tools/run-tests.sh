#!/usr/bin/env bash
# Çekirdek (Android'den bağımsız) mantığın birim testlerini JVM'de çalıştırır.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$(mktemp -d)"
trap 'rm -rf "$OUT"' EXIT
JSON=/usr/share/java/json-android.jar
if [ ! -f "$JSON" ]; then echo "org.json kütüphanesi bulunamadı (apt: libandroid-json-org-java)"; exit 2; fi
javac -encoding UTF-8 -cp "$JSON" -d "$OUT" "$ROOT"/app/src/main/java/org/gizlilikmerkezi/core/*.java "$ROOT"/tests/org/gizlilikmerkezi/*.java
java -Dfile.encoding=UTF-8 -cp "$OUT:$JSON" org.gizlilikmerkezi.CoreTests
