(ns silmaril.cljs.app
  (:require [clojure.string :as str]
            [reagent.core :as r]
            [reagent.dom.client :as rdc]
            [silmaril.cljs.http :as http]))

(defonce state (r/atom {:status :idle :chapters [] :entries [] :entry {} :chapter nil :page nil}))

(defn load-chapters! []
  (swap! state assoc :status :loading)
  (http/fetch "/api/chapters"
              #(swap! state assoc :status :success :chapters %)
              #(swap! state assoc :status :error :error %)))

(defn load-entries-for-chapter! [chapter-num]
  (swap! state assoc :status :loading)
  (http/fetch (str "/api/chapter?n=" chapter-num)
              #(swap! state assoc :status :success :entries %)
              #(swap! state assoc :status :error :error %)))

(defn chapter-item [{:chapter/keys [start-page position] chapter-name :chapter/name}]
  [:li
   {:on-click (fn [_e]
                (load-entries-for-chapter! position))}
   [:span chapter-name] [:small " (p " start-page ")"]])

(defn chapter-list []
  (let [{:keys [status chapters error]} @state]
    (cond
      chapters [:ol (map
                     (fn [c]
                       ^{:key (:chapter/position c)} [chapter-item c])
                     chapters)]
      (#{:idle :loading} status) [:p "Loading…"]
      (= :error status) [:p "Failed to load: " error])))

(defn make-links [description]
  (->> (str/split description #"_")
       (map-indexed (fn [idx e] (if (odd? idx)
                                  {:link e}
                                  e)))
       vec))

;; Fetch a linked entry (name or alias) and append it to the block it was clicked in.
;; A ref already shown in that block is not fetched again.
(defn load-linked-entry! [block-name ref-name]
  (when-not (some #(= ref-name (:ref %)) (get-in @state [:expanded block-name]))
    (http/fetch (str "/api/entry?name=" (js/encodeURIComponent ref-name))
                #(swap! state update-in [:expanded block-name] (fnil conj []) {:ref ref-name :entry %})
                #(swap! state update-in [:expanded block-name] (fnil conj []) {:ref ref-name :error %}))))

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
(defn linked-entry [block-name {:keys [ref entry error]}]
  [:div {:style {:margin "0 0 20px 20px"
                 :padding-left "10px"
                 :border-left "3px solid purple"}}
   (cond
     error [:p "Failed to load " ref ": " (str error)]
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
  (mount!)
  (load-chapters!))
