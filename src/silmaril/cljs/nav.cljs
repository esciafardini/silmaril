(ns silmaril.cljs.nav
  (:require
   [clojure.string :as str]
   [goog.events :as events])
  (:import [goog.history EventType Html5History]))

(defonce history
  (doto (Html5History. js/window)
    (.setUseFragment false)   ; real paths, not #hash
    (.setPathPrefix "")))

(defn set-path [trail]
  (.setToken history trail))

(defn replace-path [trail]
  (.replaceToken history trail))

(defn get-path []
  (.getToken history))

(defn path->tuple
  "i.e. [:chapter 3] or [:page 10]"
  [path]
  (let [[page-or-chapter number] (drop 2 (str/split path #"/"))]
    (when (#{"page" "chapter"} page-or-chapter)
      [(keyword page-or-chapter) (js/parseInt number 10)])))

(defn listen!
  "Calls on-change with the path tuple whenever the URL changes, incl. Back/Forward"
  [on-change]
  ;; what is this lol
  (events/removeAll history EventType.NAVIGATE) ; no duplicates on remount
  (events/listen history EventType.NAVIGATE #(on-change (path->tuple (get-path))))
  (.setEnabled history true))

(def chapter-regex #"^/silmarillion/chapter/(\d+)/?$")
(def page-regex #"^/silmarillion/page/(\d+)/?$")

(defn reset-path [] (replace-path "/silmarillion"))

(defn set-url-path!
  "Updates the URL path"
  []
  (let [path (get-path)]
    (cond
      (re-matches chapter-regex path)
      (set-path (first (re-matches chapter-regex path)))

      (re-matches page-regex path)
      (set-path (first (re-matches page-regex path)))

      :else
      (reset-path))))
