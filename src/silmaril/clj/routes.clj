(ns silmaril.clj.routes 
  (:require
    [silmaril.clj.model :as model]))

(defn edn-response [data]
  {:status 200
   :headers {"content-type" "application/edn; charset=utf-8"}
   :body (pr-str data)})

(def bad-request {:status 400 :body "missing or invalid n"})

(defn routes [{:keys [request-method uri query-params]}]
  ;; query-params come from wrap-params: string keys, string values
  (let [n (some-> (get query-params "n") parse-long)
        entry-name (get query-params "name")]
    (case [request-method uri]
      [:get "/api/chapters"] (edn-response (model/get-all-chapters))
      ;; /api/chapter?n=21
      [:get "/api/chapter"]  (if n (edn-response (model/find-entries-for-chapter n)) bad-request)
      ;; /api/page?n=4
      [:get "/api/page"]     (if n (edn-response (model/find-entries-for-page n)) bad-request)
      ;; /api/entry?name=Morgoth (entry name or alias)
      [:get "/api/entry"]    (if entry-name (edn-response (model/find-entry entry-name)) {:status 400 :body "missing name"})
      {:status 404 :body "not found"})))
