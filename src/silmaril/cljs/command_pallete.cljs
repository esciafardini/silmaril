(ns silmaril.cljs.command-pallete
  (:require
   [reagent.hooks :as hooks]))

(defn toggle-popover [popover-ref condition]
  (when condition (-> (.-current popover-ref) .togglePopover)))

(defn cmd-shift-p? [e]
  (and (.-metaKey e) (.-shiftKey e) (= "KeyP" (.-code e))))

(defn root []
  (let [popover-ref (hooks/use-ref nil)]
    (hooks/use-effect
     (fn []
       (let [on-key (fn [e] (toggle-popover popover-ref (cmd-shift-p? e)))]
         (.addEventListener js/window "keydown" on-key)
         #(.removeEventListener js/window "keydown" on-key)))
     [])
    [:div {:ref popover-ref
           :popover "auto"
           :style {:height "180px"
                   :width "180px"}}
     "Here I am"]))
