# Deploying to esciafardini.com/silmaril

`esciafardini.com` is GitHub Pages: the `esciafardini.com` repo has the custom domain,
and DNS points at `esciafardini.github.io`. Every other repo of yours with Pages turned on
is served under that domain at `/<repo-name>`, so this repo shows up at
`esciafardini.com/silmaril` without changing the blog repo.

The release build is fully static (`index.html` + `js/main.js`, data compiled in),
so there is no server to run.

## Before deploying

The page only works once `app.cljs` reads from `silmaril.cljs.model` instead of
`http/fetch` (DATASCRIPT_PORT.md section 7). Until then the deployed page will be blank.

## 1. Relative script path

`public/index.html` loads `/js/main.js`, which resolves to `esciafardini.com/js/main.js`.
Drop the leading slash:

```html
<script src="js/main.js"></script>
```

And in `shadow-cljs.edn`, under `:app`:

```clojure
:asset-path "js"
```

## 2. Release alias

`clojure -M:dev` runs nREPL (its `:main-opts`), so the build can't use it.
Add an alias to `deps.edn` without `:main-opts`:

```clojure
:release {:extra-deps {thheller/shadow-cljs {:mvn/version "3.5.14"}
                       reagent/reagent {:mvn/version "1.3.0"}}}
```

Build locally with:

```sh
clojure -M:release -m shadow.cljs.devtools.cli release app
```

Check it works from a plain static server at a subpath, the way Pages serves it:

```sh
mkdir -p /tmp/site && rm -rf /tmp/site/silmaril && cp -r public /tmp/site/silmaril
python3 -m http.server -d /tmp/site 8000
# open http://localhost:8000/silmaril/
```

## 3. GitHub Actions workflow

Create `.github/workflows/pages.yml`:

```yaml
name: Deploy to GitHub Pages

on:
  push:
    branches: [main]
  workflow_dispatch:

permissions:
  contents: read
  pages: write
  id-token: write

concurrency:
  group: pages
  cancel-in-progress: true

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
      - uses: DeLaGuardo/setup-clojure@13.4
        with:
          cli: latest
      - uses: actions/setup-node@v4
        with:
          node-version: '22'
          cache: npm
      - run: npm ci
      - run: clojure -M:release -m shadow.cljs.devtools.cli release app
      - uses: actions/upload-pages-artifact@v3
        with:
          path: public

  deploy:
    needs: build
    runs-on: ubuntu-latest
    environment:
      name: github-pages
      url: ${{ steps.deployment.outputs.page_url }}
    steps:
      - id: deployment
        uses: actions/deploy-pages@v4
```

`public/js/` is gitignored, so CI builds it fresh on every push to `main`.

## 4. Turn on Pages

In the `silmaril` repo: Settings → Pages → Build and deployment → Source: **GitHub Actions**.
Leave the custom domain field empty; it is inherited from the `esciafardini.com` repo.

Or from the terminal:

```sh
gh api -X POST repos/esciafardini/silmaril/pages -f build_type=workflow
```

## 5. Ship it

Push to `main`, watch the run under the Actions tab, then open
`https://esciafardini.com/silmaril/`. Link to it from the blog.
