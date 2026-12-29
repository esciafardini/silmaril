(ns silmaril.cljs.scroll)

(defn scroll-to-top []
  (.scrollTo js/window 0 0))
