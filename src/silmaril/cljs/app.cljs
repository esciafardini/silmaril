(ns silmaril.cljs.app
  (:require [clojure.string :as str]
            [reagent.core :as r]
            [reagent.dom.client :as rdc]
            [silmaril.cljs.db :as db]
            [silmaril.cljs.model :as model]
            [silmaril.cljs.nav :as nav]))

(def fucking-obliterate {:page :chapter-list}) ;; full brain reset

(defonce current-page (r/atom fucking-obliterate))

(defn load-chapters! [state]
  (swap! state into (model/get-all-chapters)))

(defn go-to-chapter! [{:chapter/keys [position] chapter-name :chapter/name}]
  (swap! current-page
         assoc
         :page :chapter-view
         :chapter-num position
         :chapter-name chapter-name))

(defn chapter-item [{:chapter/keys [start-page] chapter-name :chapter/name :as chapter}]
  [:li.chapter-item.clickable
   {:on-click #(go-to-chapter! chapter)}
   [:span chapter-name] [:small " (p " start-page ")"]])

(defn chapter-list [chapters]
  [:ol.chapter-list
   (map
    (fn [c]
      ^{:key (:chapter/position c)} [chapter-item c])
    chapters)])

(defn make-links [description]
  (->> (str/split description #"_")
       (map-indexed (fn [idx e] (if (odd? idx)
                                  {:link e}
                                  e)))
       vec))

(defn description-with-links [{:keys [description]} on-select]
  (let [links (make-links description)]
    [:p (map-indexed
         (fn [idx s]
           (if (:link s)
             [:span.entry-link.clickable
              {:key idx
               :on-click #(on-select (:link s))}
              (:link s)]
             [:span {:key idx} s]))
         links)]))

(defn sub-header [entry-type lowest-page aliases]
  [:div
   [:small (str/capitalize entry-type)
    (when lowest-page [:span (str " [first appearance in chapter: p. " lowest-page "] ")])
    (when (seq aliases) [:i (str " (" (str/join ", " aliases) ")")])]])

(defn just-the-display [header entry on-select]
  [:<>
   [header
    (:name entry)
    (when (seq (:races entry)) (str " (" (str/join ", " (:races entry)) ")"))]
   [sub-header (:entry-type entry) (:lowest-page entry) (:aliases entry)]
   [description-with-links entry on-select]])

(defn linked-entry [sub-entry on-select]
  [:div.linked-entry
   [just-the-display :h3 sub-entry on-select]])

(defn funk [entries entry]
  (-> (remove (comp #{(:name entry)} :name) entries)
      vec
      (conj entry)))

(defn entry-details [_header _entry]
  (let [selected (r/atom [])
        on-select (fn [link-text]
                    (swap! selected funk (model/find-entry link-text)))]
    (fn [header entry]
      [:<>
       [just-the-display header entry on-select]
       (for [sub-entry @selected]
         ^{:key (:name sub-entry)} [linked-entry sub-entry on-select])])))
(defn entries-for-chapter [chapter-number chapter-name]
  (let [entries (model/find-entries-for-chapter chapter-number chapter-name)]
    [:<> (map (fn [entry]
                [:div.entry {:key (:name entry)}
                 [entry-details :h2 entry]])
              (rest entries))]))

(defn chapter-heading [chapter-number chapter-name]
  [:h2.chapter-heading (str "Chapter " chapter-number ": " chapter-name)])

(defn chapter-arrow [symbol label chapter]
  [:button.chapter-arrow
   {:disabled (nil? chapter)
    :aria-label label
    :title (:chapter/name chapter)
    :on-click #(go-to-chapter! chapter)}
   symbol])

(defn chapter-details [chapters chapter-number chapter-name]
  [:div.entries-list
   (let [by-position (into {} (map (juxt :chapter/position identity)) chapters)]
     [:div.chapter-nav
      [chapter-arrow "←" "Previous chapter" (by-position (dec chapter-number))]
      [chapter-arrow "→" "Next chapter" (by-position (inc chapter-number))]])
   [chapter-heading chapter-number chapter-name]
   [entries-for-chapter chapter-number chapter-name]])

(defn app []
  (let [chapters (r/atom [])]
    (r/create-class
     {:display-name "main-app-component"
      :component-did-mount (fn [_] 
                             (nav/initialize-page)
                             (load-chapters! chapters))
      :reagent-render
      (fn []
        [:main
         [:h1.title "The Silmarillion"]
         (cond
           (and (= (:page @current-page) :chapter-list) (seq @chapters))
           [chapter-list @chapters]

           (= (:page @current-page) :chapter-view)
           ;; keyed so opened links don't carry over between chapters
           ^{:key (:chapter-num @current-page)}
           [chapter-details @chapters (:chapter-num @current-page) (:chapter-name @current-page)]

           :else
           [:div "HOW DID YOU GET HERE - YOU SHOULD NEVER. Be. HERE...."])])})))

;;; Shadow-CLJS + Reagent
(defonce root (delay (rdc/create-root (js/document.getElementById "app"))))

(defn ^:dev/after-load mount! []
  (rdc/render @root [app]))

(defn init []
  (db/load!)
  (mount!))
