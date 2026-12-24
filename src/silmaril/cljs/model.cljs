(ns silmaril.cljs.model
  (:require [datascript.core :as d]
            [silmaril.cljs.db :as db]))

(defn query
  "to: the destination, can be pre-populated with data (defaults to empty vector)
   xform: optional transducer supplied (applies to every incoming datum)
   *Note: Placing context maps at index 0 may prove useful..."
  [query & {:keys [args to xform process-fn]
            :or {xform identity
                 process-fn identity
                 to []}}]
  (process-fn (into to xform (apply d/q query @db/conn args))))

;; the basic way to query:
;;  (d/q '{:find []...} @db/conn "args")

(def chapter-pattern
  [:chapter/position
   :chapter/name
   :chapter/start-page
   :chapter/last-page])

(defn pages-in-chapter
  "Assoc the set of pages in chapter (for later comparison)"
  [{:chapter/keys [start-page last-page] :as chapter}]
  (assoc chapter :chapter/pages (vec (range start-page (inc last-page)))))

;; How `pull` works:
;; It separates the data `?c`
;;  from the shape `chapter-pattern`

;; the $ is the table/data-set

;; chapters in order
(defn get-all-chapters []
  (query '{:find [(pull ?c chapter-pattern)]
           :in [$ chapter-pattern]
           :where [[?c :chapter/position]]}
         {:args [chapter-pattern]
          :xform (map first)
          :process-fn #(sort-by :chapter/position %)}))

(defn get-chapter [chap-num]
  (query '{:find [(pull ?c pattern)]
           :in [$ pattern ?chap-num]
           :where [[?c :chapter/position ?chap-num]]}
         {:args [chapter-pattern chap-num]
          :xform (comp (map first)
                       (map pages-in-chapter))
          :to {}}))

(def entry-rules
  '[[(name-and-description ?e ?name ?description)
     [?e :entry/name ?name]
     [?e :entry/description ?description]]
    ;; ?lookup is the entry name
    [(entry-by-name ?e ?lookup)
     [?e :entry/name ?lookup]]
    ;; ?lookup can be an alias
    [(entry-by-name ?e ?lookup)
     [?a :alias/name ?lookup]
     [?a :alias/of ?e]]
    ;; for sorting on chapter view (show in order of appearance)
    [(lowest-page-in-chapter ?e ?c ?p)
     [?e :entry/page ?p]
     [?c :chapter/start-page ?start]
     [?c :chapter/last-page ?end]
     [(<= ?start ?p)]
     [(<= ?p ?end)]]
    ;; get the "type" from pre-defined entry types
    [(entry-type ?e ?type)
     [?e :entry/type ?type]]])

(def race->singular
  {"Men" "Human"
   "Dwarves" "Dwarf"
   "Elves" "Elf"
   "Ainur" "Ainu"})

(defn build-entry-map [[entry page]]
  (let [aliases (into #{} (map :alias/name) (:alias/_of entry))
        races (mapv :entry/name (:character/race entry))]
    (cond-> {:name (:entry/name entry)
             :description (:entry/description entry)
             :entry-type (name (:entry/type entry))}
      (seq aliases) (assoc :aliases aliases)
      (seq races) (assoc :races (mapv (fn [race] (get race->singular race)) races))
      page (assoc :lowest-page page))))

(def entry-pattern
  [:entry/name
   :entry/description
   :entry/type
   :entry/page
   {:character/race [:entry/name]} ; forward: character -> race
   {:alias/_of [:alias/name]}]) ; backward: name -> alias  

(defn find-entries-for-chapter [chapter-number chapter-name]
  (query '{:find [(pull ?e pattern) (min ?page)]
           :in [$ % pattern ?chap-num]
           :where [(entry-type ?e ?entry-type)
                   (name-and-description ?e ?name ?description)
                   (lowest-page-in-chapter ?e ?c ?page)
                   [?e :entry/appears-in ?c]
                   [?c :chapter/position ?chap-num]]}
         {:args [entry-rules entry-pattern chapter-number]
          :to [{:context? true
                :chapter-name chapter-name
                :chapter-number chapter-number}]
          :xform (map build-entry-map)
          :process-fn #(sort-by :lowest-page %)}))

;; find a single entry from name
(defn find-entry [entry-name]
  (query '{:find [(pull ?e pattern)]
           :in [$ % pattern ?lookup]
           :where [(entry-by-name ?e ?lookup)]}
         {:args [entry-rules entry-pattern entry-name]
          :to {:redirected-from entry-name}
          :process-fn (fn [{entry-name :name :keys [redirected-from] :as entry}]
                        (cond-> entry
                          (= redirected-from entry-name)
                          (dissoc entry :redirected-from)))
          :xform (comp (map build-entry-map))}))

;; Testing Testing
(comment
  (find-entry "Morgoth")
  (find-entry "Melkor")
  (find-entry "Túna")
  (find-entry "Calacirya")
  (get-chapter 9)
  (get-all-chapters))
