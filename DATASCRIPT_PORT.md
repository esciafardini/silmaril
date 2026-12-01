# Silmaril: Datomic to DataScript port

## 1. Dependencies
- [ ] Add `datascript/datascript` to the `:dev` alias in `deps.edn`.

## 2. Schema
- [ ] Convert `schema.edn` from a vector of attribute maps to a single map of `attr → {...}`.
- [ ] Keep only `:db/unique`, `:db/cardinality :db.cardinality/many` and `:db/valueType :db.type/ref`. Drop the other `:db/valueType`s and `:db/doc` (DataScript ignores them).
- [ ] Delete the `:entry.type/*` ident entries.
- [ ] Decide whether to convert the schema at load time (one function) or rewrite the file by hand.

## 3. Entry types
- [ ] Store `:entry/type` as a plain keyword, not a ref. The data already uses keywords, so the batch files need no changes.
- [ ] Rewrite the `entry-type` rule in `model.clj` to read the attribute directly, with no `:db/ident` hop.

## 4. Loading data
- [ ] Create a cljs namespace (for example `silmaril.cljs.db`) that inlines each EDN file with `shadow.resource/inline`.
- [ ] Transact in the same order as `load-all!`: chapters, batches 01–12, aliases, ages.
- [ ] Create the connection once on init, before the first render.

## 5. Model
- [ ] Move `model.clj` to `src/silmaril/cljs/model.cljs`, or to `.cljc` if you want to keep querying it from a Clojure REPL.
- [ ] Swap `datomic.client.api` for `datascript.core`, and `(d/db c)` for `@conn`.
- [ ] Leave the queries, rules, pull patterns and transducers unchanged.

## 6. Verify against Datomic (before deleting anything)
- [ ] Run each function in the `comment` block in both versions and diff the output:
  - `find-entry "Morgoth"`, `"Túna"`, `"Calacirya"`
  - `find-entries-for-chapter 1`
  - `find-entries-for-page 4`
  - `get-chapter 9`
  - `get-all-chapters`
- [ ] Check alias-of-alias resolution: `find-other-names "Melkor"` and `"Morgoth"`.
- [ ] Check the `min ?page` sort order on the chapter view.

## 7. Frontend
- [ ] Replace the three `http/fetch` calls in `app.cljs` with direct model calls.
- [ ] Remove the loading states and callbacks that only existed for async requests.
- [ ] Delete `http.cljs`.

## 8. Remove the backend
- [ ] Remove `com.datomic/local`, `ring-core` and `ring-jetty-adapter` once the port works.
- [ ] Remove the `cljs-http` / `core.async` usage that `http.cljs` pulls in.
- [ ] Delete `routes.clj`, `server.clj` and `load.clj`, plus the `.datomic/` directory.
- [ ] Trim `dev/user.clj` to shadow-cljs start and stop only.
- [ ] Update the README.

## 9. Build for `/silmaril`
- [ ] Change `index.html` to load `js/main.js` with a relative path (no leading `/`).
- [ ] Set `:asset-path "js"` in `shadow-cljs.edn`.
- [ ] Run `shadow-cljs release app` and confirm the result works from a plain static server (`python3 -m http.server` inside `public/`).

## 10. Deploy
- [ ] Add a GitHub Actions workflow to the `silmaril` repo: set up Java and Node, run the shadow-cljs release, and upload `public/` as the Pages artifact.
- [ ] Set the repo's Pages source to "GitHub Actions".
- [ ] Confirm it loads at `esciafardini.com/silmaril`.
- [ ] Link to it from the blog.

The only step with real uncertainty is 6. Everything else is mechanical.
