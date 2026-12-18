# Silmaril

Interactive Silmarillion Glossary in an in-browser DataScript DB. The data lives in `resources/data/*.edn` and is compiled into the JS bundle.

Follows the 2022 Tolkien Illustrated Edition (ISBN: 9780063280779)

## Run the app (shadow-cljs)
Might have to run `npm install` locally

To get the app up and running:
`npx shadow-cljs watch app`

Everything is in cljs (no datomic, no clojure back-end)
The entire graph is held in front-end state

## LLM Usage Disclosure
The aim of this project is to learn Datomic/Datalog & build a personal tool for reading the Silmarillion while keeping LLM usage at a minimum.

I used Claude to scan the glossary pages of the Silmarillion and convert each entry into EDN & to build the initial project boilerplate.

Personally, I love the development experience of Clojure, so writing code by hand and evaluating it in the REPL has been a joyous reunion for me.

I have been using a local copy (the website seems to have been shut down) of `Learn Datalog Today` to get a grip on Datalog syntax.
source: https://github.com/jonase/learndatalogtoday

Here is a cool curated playlist of Datomic content: https://www.youtube.com/playlist?list=PLvWe3cYI5xh1qNiSkE61AGVADenVsNZN2
