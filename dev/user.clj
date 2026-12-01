(ns user
  (:require [shadow.cljs.devtools.api :as shadow]
            [shadow.cljs.devtools.server :as shadow-server]))

(defn go
  "Starts shadow-cljs and watches :app. Serves public/ on :8888."
  []
  (shadow-server/start!)
  (shadow/watch :app))

(defn halt []
  (shadow-server/stop!))

(comment
  ;; Start / Stop shadow-cljs app
  (go)
  (halt))
