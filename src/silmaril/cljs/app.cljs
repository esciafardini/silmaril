(ns silmaril.cljs.app
  (:require [clojure.string :as str]
            [reagent.core :as r]
            [reagent.dom.client :as rdc]
            [silmaril.cljs.db :as db]
            [silmaril.cljs.model :as model]))

(defonce state (r/atom {:chapters [] :entries [] :entry {} :chapter nil :page nil}))

(defn load-chapters! []
  (swap! state assoc :chapters (model/get-all-chapters)))

(defn load-entries-for-chapter! [chapter-num]
  (swap! state assoc :entries (model/find-entries-for-chapter chapter-num)))

(defn chapter-item [{:chapter/keys [start-page position] chapter-name :chapter/name}]
  [:li
   {:on-click (fn [_e]
                (load-entries-for-chapter! position))}
   [:span chapter-name] [:small " (p " start-page ")"]])

(defn chapter-list []
  (let [{:keys [chapters]} @state]
    [:ol (map
          (fn [c]
            ^{:key (:chapter/position c)} [chapter-item c])
          chapters)]))

(defn make-links [description]
  (->> (str/split description #"_")
       (map-indexed (fn [idx e] (if (odd? idx)
                                  {:link e}
                                  e)))
       vec))

;; Look up a linked entry (name or alias) and append it to the block it was clicked in.
;; A ref already shown in that block is not looked up again.
(defn load-linked-entry! [block-name ref-name]
  (when-not (some #(= ref-name (:ref %)) (get-in @state [:expanded block-name]))
    (swap! state update-in [:expanded block-name] (fnil conj [])
           {:ref ref-name :entry (model/find-entry ref-name)})))

(defn description-with-links [block-name description]
  (let [links (make-links description)]
    [:p (map-indexed
         (fn [idx s]
           (if (:link s)
             [:span {:key idx
                     :style {:color "purple"}
                     :on-click (fn [_e] (load-linked-entry! block-name (:link s)))} (:link s)]
             [:span {:key idx} s]))
         links)]))

;; Race(s) of a character, shown after its type; nothing for other entries.
(defn races-line [races]
  (when (seq races)
    [:span " · " (str/join ", " races)]))

;; A linked entry shown inside a block; its own links append more entries to the same block.
(defn linked-entry [block-name {:keys [ref entry]}]
  [:div {:style {:margin "0 0 20px 20px"
                 :padding-left "10px"
                 :border-left "3px solid purple"}}
   (cond
     (seq entry) [:<>
                  [:h3 (:name entry)]
                  [:i (:entry-type entry)]
                  [races-line (:races entry)]
                  (description-with-links block-name (:description entry))]
     :else [:p "No entry for " ref])])

(defn entries-list []
  (let [{:keys [entries expanded]} @state]
    [:div
     (map (fn [entry]
            [:div {:key (:name entry)
                   :style {:padding "0 100px 40px 100px"
                           :border "1px solid #333333"}}
             [:h2 (:name entry)]
             [:i (:entry-type entry)]
             [races-line (:races entry)]
             [description-with-links (:name entry) (:description entry)]
             (when (seq (:aliases entry))
               [:p (str "aka " (str/join ", " (:aliases entry)))])
             (for [linked (get expanded (:name entry))]
               ^{:key (:ref linked)} [linked-entry (:name entry) linked])
             [:small (str "First appearance in chapter: p. " (:lowest-page entry))]])
          (rest entries))]))

(defn app []
  (let [{:keys [entries]} @state]
    (print entries)
    [:main
     [:h1 "The Silmarillion"]
     (if (seq entries)
       [entries-list]
       [chapter-list])]))

;;; Shadow-CLJS + Reagent
(defonce root (delay (rdc/create-root (js/document.getElementById "app"))))

(defn ^:dev/after-load mount! []
  (rdc/render @root [app]))

(defn init []
  (db/load!)
  (load-chapters!)
  (mount!))
