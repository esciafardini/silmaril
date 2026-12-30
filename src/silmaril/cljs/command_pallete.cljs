(ns silmaril.cljs.command-pallete
  (:require
   [reagent.hooks :as hooks]))

(defn toggle-popover [popover-ref condition]
  ;; use this for the search bar too (need a new ref)
  (when condition (-> (.-current popover-ref) .togglePopover)))

(defn cmd-shift-p? [e]
  (and (.-metaKey e) (.-shiftKey e) (= "KeyP" (.-code e))))

;; capture "g" keypress, open search/nav popover

(defn root []
  (let [command-palette-ref (hooks/use-ref nil)]
    (hooks/use-effect
     (fn []
       (let [on-key (fn [e] (toggle-popover command-palette-ref (cmd-shift-p? e)))]
         (.addEventListener js/window "keydown" on-key)
         #(.removeEventListener js/window "keydown" on-key)))
     [])
    [:div.command-palette
     {:ref command-palette-ref
      :popover "auto"
      :style {:height "15rem"
              :width "30rem"}}
     [:div
      "Ye Holy Command Center"]
     [:div.command-palette-body
      [:div "Go To Chapter"] [:div "gc<n>"]
      [:div "Go To Page"] [:div "gp<n>"]
      [:div "Find Entry"] [:div "ge<s>"]]
     [:div
      [:a {:target "_blank" :href "https://github.com/esciafardini/silmaril"} "Source Code"]]]))
