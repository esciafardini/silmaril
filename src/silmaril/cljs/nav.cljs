(ns silmaril.cljs.nav
  (:require [clojure.string])
  (:import goog.history.Html5History))

(defonce history
  (doto (Html5History. js/window)
    (.setUseFragment false)   ; real paths, not #hash
    (.setPathPrefix "")))

(defn set-path [trail]
  (.setToken history trail))

(defn get-path []
  (.getToken history))

(defn initialize-page []
  (let [path (get-path)]
    (when (= path "/") (set-path "silmarillion/"))))
