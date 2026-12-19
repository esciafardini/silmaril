(ns silmaril.cljs.db
  "In-browser DataScript db. Schema and data files are inlined at compile time."
  (:require [cljs.reader :as reader]
            [datascript.core :as d]
            [shadow.resource :as rc]))

(def schema (reader/read-string (rc/inline "schema.edn")))

;; Order matters: aliases point at entities from any batch, so they load after the batches.
(def files
  [(rc/inline "data/chapter-dependent-entries.edn")
   (rc/inline "data/chapters.edn")
   (rc/inline "data/batch-01.edn")
   (rc/inline "data/batch-02.edn")
   (rc/inline "data/batch-03.edn")
   (rc/inline "data/batch-04.edn")
   (rc/inline "data/batch-05.edn")
   (rc/inline "data/batch-06.edn")
   (rc/inline "data/batch-07.edn")
   (rc/inline "data/batch-08.edn")
   (rc/inline "data/batch-09.edn")
   (rc/inline "data/batch-10.edn")
   (rc/inline "data/batch-11.edn")
   (rc/inline "data/batch-12.edn")
   (rc/inline "data/aliases.edn")])

(defonce conn (d/create-conn schema))

(defn load! []
  (doseq [s files]
    (d/transact! conn (reader/read-string s))))
