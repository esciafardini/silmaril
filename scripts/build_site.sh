#!/usr/bin/env bash
# Builds the release app into the website repo, served at esciafardini.com/silmarillion
# Usage: scripts/build_site.sh [path-to-website-repo]
set -euo pipefail
cd "$(dirname "$0")/.."

site="$(cd "${1:-../esciafardini_website}" && pwd)"
[ -f "$site/CNAME" ] || { echo "not the website repo: $site" >&2; exit 1; }
out="$site/silmarillion"

mkdir -p "$out/css" "$out/js"
# Separate output dir, so a running `watch app` keeps public/js
npx shadow-cljs release app --config-merge "{:output-dir \"$out/js\" :closure-defines {silmaril.cljs.app/asset-prefix \"/silmarillion\"}}"
rm -f "$out/js/manifest.edn"
cp public/css/style.css "$out/css/style.css"
rm -rf "$out/maps"
cp -R public/maps "$out/maps"

# Prefix asset paths; restore the deep link saved by the site's 404.html
sed -e 's#"/css/#"/silmarillion/css/#' \
    -e 's#"/js/#"/silmarillion/js/#' \
    -e 's#^<div id="app"></div>#<script>const p = sessionStorage.getItem("silmarillion-path"); if (p) { sessionStorage.removeItem("silmarillion-path"); history.replaceState(null, "", p); }</script>\
&#' public/index.html > "$out/index.html"

echo "Built $out - review, commit and push there to deploy"
