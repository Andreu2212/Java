#!/usr/bin/env bash
#
# Конвертация Markdown-отчётов из reports/ в PDF через pandoc + xelatex/tectonic.
#
# Использование:
#   bash generate_reports.sh                 # все reports/practice*.md
#   bash generate_reports.sh reports/practice1.md
#
# Требования: pandoc, xelatex (TeX Live или MiKTeX) или tectonic, шрифты с кириллицей.
#
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

if ! command -v pandoc >/dev/null 2>&1; then
    echo "Ошибка: pandoc не найден. Установите pandoc: https://pandoc.org/installing.html" >&2
    exit 1
fi

PDF_ENGINE="${PDF_ENGINE:-}"
if [[ -z "$PDF_ENGINE" ]]; then
    if command -v xelatex >/dev/null 2>&1; then
        PDF_ENGINE="xelatex"
    elif command -v tectonic >/dev/null 2>&1; then
        PDF_ENGINE="tectonic"
    else
        echo "Ошибка: не найден xelatex или tectonic. Установите TeX Live, MiKTeX или tectonic." >&2
        exit 1
    fi
fi

if [[ ! -f "templates/report.latex" ]]; then
    echo "Ошибка: не найден шаблон templates/report.latex" >&2
    exit 1
fi

mkdir -p reports

files=()
if [[ $# -gt 0 ]]; then
    files=("$@")
else
    shopt -s nullglob
    files=(reports/practice*.md)
    shopt -u nullglob
fi

if [[ ${#files[@]} -eq 0 ]]; then
    echo "Нет файлов reports/practice*.md для конвертации." >&2
    exit 1
fi

for md in "${files[@]}"; do
    if [[ ! -f "$md" ]]; then
        echo "Пропуск: файл не найден: $md" >&2
        continue
    fi

    out="${md%.md}.pdf"
    echo "==> $md -> $out"

    extra_args=()
    if [[ -n "${REPORT_DATE:-}" ]]; then
        extra_args+=(--metadata "date=$REPORT_DATE")
    fi

    pandoc "$md" \
        --from markdown+pipe_tables+backtick_code_blocks \
        --to pdf \
        --pdf-engine="$PDF_ENGINE" \
        --template=templates/report.latex \
        --resource-path=.:reports \
        --shift-heading-level-by=-1 \
        --no-highlight \
        -V lang=ru \
        "${extra_args[@]}" \
        -o "$out"
done

echo "Готово. PDF-файлы находятся в папке reports/."
