# Silmaril

**An Interactive Silmarillion Glossary**

Everyone knows reading The Silmarillion is challenging. I grew weary of turning back and forth between the current page and the glossary. I yearned for a solution where I could stay on my current page and jump around the glossary with ease. Each reference in the glossary is filled with other references - oh, my aching head, *please make it stop*. 

This is my solution.

The data is stored in-browser via Datascript. The source files: `resources/data/*.edn`. Pages and chapters follow the 2022 Tolkien Illustrated Edition of The Silmarillion (ISBN: 9780063280779).

## Run the app locally (via shadow-cljs)
Probably have to run `npm install`

To get the app up and running:
`npx shadow-cljs watch app`

Everything is in cljs & the entire graph is held in front-end state.

## See the app live on internet:
https://www.esciafardini.com/silmarillion

## Resources For Learning
I have been using a local copy (the website seems to have been shut down) of `Learn Datalog Today` to get a grip on Datalog syntax.
source: https://github.com/jonase/learndatalogtoday

Datomic/Datascript/Datalog Pull: https://www.cognitect.com/blog/2017/4/21/separation-of-concerns-in-datomic-query-datalog-query-and-pull-expressions

Here is a cool curated playlist of Datomic content: https://www.youtube.com/playlist?list=PLvWe3cYI5xh1qNiSkE61AGVADenVsNZN2

## Future Plans
Replace any graph vertices in entries (i.e. Father of `x`) with proper graph vertices. This justifies the use of a graph model beyond my desire to utilize Datalog syntax.

## Manifesto
The year is 2026 and this could've been made in less than a day with LLMs. It's become clear that writing code for small projects like this is not explicitly necessary- so why am I doing it? The truth is, I love the slow and sometimes painful process of coding in my editor with my REPL. Coding like this is no longer "financially viable". 

Maybe you it would be helpful to view this README as an epitaph. Here lies the old way of developing applications. Faint sounds of keyboard clacking down the hallway. For those who seek knowledge and expertise, this way will never die.

For as long as I'm working on software, I will never fully succumb to vibes. Especially when I'm working on projects for myself.

## LLM Usage Disclosure
The aim of this project is to learn Datalog & build a personal tool for reading the Silmarillion while keeping LLM usage at a minimum. I used Claude to scan the glossary pages of the Silmarillion and convert each entry into EDN & to build the initial project boilerplate. I also used it for CSS stuff because I loathe writing CSS (sorry).

I love the development experience of Clojure, so I've had a great time working on this.
