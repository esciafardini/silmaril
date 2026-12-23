(ns silmaril.cljs.app
  (:require [clojure.string :as str]
            [reagent.core :as r]
            [reagent.dom.client :as rdc]
            [silmaril.cljs.db :as db]
            [silmaril.cljs.model :as model]))

(defonce state (r/atom {:chapters [] :entries [] :chapter nil :page nil}))

(defn load-chapters! []
  (swap! state assoc :chapters (model/get-all-chapters)))

(defn load-entries-for-chapter! [{:keys [chapter-number chapter-name]}]
  (swap! state assoc :entries (model/find-entries-for-chapter chapter-number chapter-name)))

(defn chapter-item [{:chapter/keys [start-page position] chapter-name :chapter/name}]
  [:li
   {:class "clickable"
    :style {:padding "8px"}
    :on-click (fn [_e]
                (load-entries-for-chapter! {:chapter-number position :chapter-name chapter-name}))}
   [:span chapter-name] [:small " (p " start-page ")"]])

(defn chapter-list []
  (let [{:keys [chapters]} @state]
    [:ol {:style {:font-family "Metamorphous, serif"
                  :font-size "18px"}}
     (map
      (fn [c]
        ^{:key (:chapter/position c)} [chapter-item c])
      chapters)]))

(defn making-links [description]
  (->> (str/split description #"_")
       (map-indexed (fn [idx e] (if (odd? idx)
                                  {:link e}
                                  e)))
       vec))

(defn load-linked-entry! [block-name link-text]
  (let [entry (model/find-entry link-text)]
    (swap! state update-in [:expanded block-name] (fnil conj #{}) entry)))

(defn description-with-links [block-name description]
  (let [links (making-links description)]
    [:p (map-indexed
         (fn [idx s]
           (if (:link s)
             [:span {:key idx
                     :class "clickable"
                     :style {:color "purple"}
                     :on-click (fn [_e]
                                 (load-linked-entry! block-name (:link s)))}
              (:link s)]
             [:span {:key idx} s]))
         links)]))

(defn races-line [races]
  (when (seq races)
    [:i " (" (str/join ", " races) ")"]))

(defn entry-details [heading block-name entry]
  [:<>
   [heading (:name entry)]
   [:i (str/capitalize (:entry-type entry))]
   [races-line (:races entry)]
   [description-with-links block-name (:description entry)]
   (when (seq (:aliases entry))
     [:p (str "aka " (str/join ", " (:aliases entry)))])])

(defn linked-entry [block-name entry]
  [:div {:style {:margin "0 0 20px 20px"
                 :padding-left "10px"
                 :border-left "3px solid purple"}}
   [entry-details :h3 block-name entry]])

(defn entries-list []
  (let [{:keys [entries expanded]} @state
        {:keys [chapter-number chapter-name]} (first entries)]
    [:div {:style {:font-family "Newsreader, serif"
                   :font-size "20px"}}
     [:h2 {:style {:font-family "Metamorphous, serif"
                   :color "#2e5e3e"
                   :font-weight "normal"
                   ;; pulled up toward the title so the gaps above and below look even
                   :margin "-16px 0 40px"}}
      (str "Chapter " chapter-number ": " chapter-name)]
     (map (fn [entry]
            [:div {:key (:name entry)
                   :style {:padding "0 100px 40px 100px"
                           :border "1px solid #333333"
                           ;; overlap the previous entry's border
                           :margin-top "-1px"}}
             [entry-details :h2 (:name entry) entry]
             (print expanded)
             (for [linked (get expanded (:name entry))]
               ^{:key (:name linked)} [linked-entry (:name entry) linked])
             [:small (str "First appearance in chapter: p. " (:lowest-page entry))]])
          (rest entries))]))

(defn app []
  (let [{:keys [entries]} @state]
    [:main {:style {:padding "24px 48px"}}
     [:h1 {:style {:font-family "Aniron, serif"
                   :font-weight "normal"
                   :font-size "48px"
                   :margin-top 0}}
      "The Silmarillion"]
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
