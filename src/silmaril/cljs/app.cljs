(ns silmaril.cljs.app
  (:require [clojure.string :as str]
            [reagent.core :as r]
            [reagent.dom.client :as rdc]
            [silmaril.cljs.db :as db]
            [silmaril.cljs.command-pallete :as command-palette]
            [silmaril.cljs.model :as model]
            [silmaril.cljs.nav :as nav]
            [silmaril.cljs.scroll :as scroll]))

;; "/silmarillion" on the website, set in scripts/build_site.sh
(goog-define asset-prefix "")

(defonce page (r/atom nil))
(defonce chapters (delay (model/get-all-chapters)))

(defn go-to-chapter! [chapter-number]
  (scroll/scroll-to-top)
  (nav/set-path (str "/silmarillion/chapter/" chapter-number)))

(defn go-to-page! [page-number]
  (scroll/scroll-to-top)
  (nav/set-path (str "/silmarillion/page/" page-number)))

(defn chapter-item [{:chapter/keys [start-page position] chapter-name :chapter/name}]
  [:li.chapter-item.clickable
   {:on-click #(go-to-chapter! position)}
   [:span chapter-name] [:small " (p " start-page ")"]])

(defn multi-render [items component k]
  (map
   (fn [item]
     ^{:key (get item k)}
     [component item])
   items))

(defn chapter-list []
  [:ol.chapter-list
   (multi-render @chapters chapter-item :chapter/position)])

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
    (when lowest-page [:span " [first appearance in chapter: "
                       [:span.entry-link.clickable
                        {:on-click #(go-to-page! lowest-page)}
                        (str "p. " lowest-page)]
                       "] "])
    (when (seq aliases) [:i (str " (" (str/join ", " aliases) ")")])]])

(defn map-link [map-url]
  [:a.map-link.clickable
   {:href (str asset-prefix map-url)
    :target "_blank"
    :rel "noopener"}
   "See map"])

(defn just-the-display [header entry on-select]
  [:<>
   [header
    (:name entry)
    (when (seq (:races entry)) (str " (" (str/join ", " (:races entry)) ")"))]
   [sub-header (:entry-type entry) (:lowest-page entry) (:aliases entry)]
   [description-with-links entry on-select]
   (when (:map-url entry) [map-link (:map-url entry)])])

(defn linked-entry [sub-entry on-select]
  [:div.linked-entry
   [just-the-display :h3 sub-entry on-select]])

(defn add-entry-without-duplicates [entries entry]
  (-> (remove (comp #{(:name entry)} :name) entries)
      vec
      (conj entry)))

(defn entry-details [_header _entry]
  (let [sub-entries (r/atom [])
        on-select (fn [link-text]
                    (swap! sub-entries add-entry-without-duplicates (model/find-entry link-text)))]
    (fn [header entry]
      [:<>
       [just-the-display header entry on-select]
       (for [sub-entry @sub-entries]
         ^{:key (:name sub-entry)} [linked-entry sub-entry on-select])])))

(defn entries-for-chapter [chapter-number]
  (let [entries (model/find-entries-for-chapter chapter-number)]
    [:<> (map (fn [entry]
                [:div.entry {:key (:name entry)}
                 [entry-details :h2 entry]])
              entries)]))

(defn entries-for-page [page-number]
  (let [entries (model/find-entries-for-page page-number)]
    [:<>
     (if (seq entries)
       (map (fn [entry]
              [:div.entry {:key (:name entry)}
               [entry-details :h2 entry]])
            entries)
       [:div.chapter-heading "No entries for this page"])]))

(defn get-chapter [chapters chapter-position]
  (first (filter (comp #{chapter-position} :chapter/position) chapters)))

(defn chapter-heading [n]
  (let [chapter (get-chapter @chapters n)]
    [:h2.chapter-heading (str "Chapter " (:chapter/position chapter) ": " (:chapter/name chapter))]))

(defn nav-arrow [page-or-chapter arrow n]
  [:button.chapter-arrow
   {:disabled (if (= page-or-chapter :page)
                (boolean (#{0 293} n)) ;;first n last page
                (boolean (#{0 29} n))) ;;first n last chap
    :on-click (if (= page-or-chapter :page)
                #(go-to-page! n)
                #(go-to-chapter! n))}
   arrow])

(defn entries-list [chapter-or-page n]
  [:div.entries-list
   [:div.chapter-nav
    [nav-arrow chapter-or-page "←" (dec n)]
    [nav-arrow chapter-or-page "→" (inc n)]]
   (case chapter-or-page
     :chapter [:<>
               [chapter-heading n]
               [entries-for-chapter n]]
     :page [:<>
            [:h2.chapter-heading (str "Page " n)]
            [entries-for-page n]])])

(defn main-page []
  (let [[page-or-chapter number] @page]
    [:<>
     ;; :f> lets us use hooks (functional react, no class)
     [:f> command-palette/root]
     (cond
       (= page-or-chapter :chapter)
       ^{:key (str "chapter-" number)} [entries-list :chapter number]

       (= page-or-chapter :page)
       ^{:key (str "page-" number)} [entries-list :page number]

       :else
       [chapter-list])]))

(defn app []
  [:main
   [:h1.title "The Silmarillion"]
   [main-page]])

;;; Shadow-CLJS + Reagent
(defonce root (delay (rdc/create-root (js/document.getElementById "app"))))

(defn ^:dev/after-load mount! []
  (rdc/render @root [app]))

(defn set-up-nav! []
  (nav/set-url-path!)
  (nav/listen! #(reset! page %)))

(defn init []
  (db/load!)
  (set-up-nav!)
  (mount!))
