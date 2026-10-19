#!/usr/bin/env bash
# Serve the docs site locally exactly as CI builds it (specs copied next to the pages).
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf docs/specs && cp -R api docs/specs
trap 'rm -rf docs/specs' EXIT
python3 -m venv .venv-docs >/dev/null 2>&1 || true
.venv-docs/bin/pip install -q -r docs/requirements.txt
.venv-docs/bin/mkdocs serve "$@"
