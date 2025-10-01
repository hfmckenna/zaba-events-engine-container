(ns zaba-events-engine.core
  (:require [ring.adapter.jetty :refer [run-jetty]]
            [clj-http.client :as http])
  (:import (java.io InputStream))
  (:gen-class))

(def target-url "https://www.example.com")

(defn read-body [^InputStream body]
  (when body
    (slurp body)))

(defn forward-body
  "Posts the given string body to target-url. Returns clj-http response map."
  [body]
  (http/get target-url))

(defn app [req]
  (let [{:keys [request-method uri body]} req]
    (cond
      (not= uri "/") {:status 404 :headers {"Content-Type" "text/plain"} :body "Not Found"}
      (not= request-method :post) {:status 405 :headers {"Allow" "POST" "Content-Type" "text/plain"} :body "Method Not Allowed"}
      :else (try
              (let [payload (read-body body)
                    resp (forward-body payload)]
                {:status (:status resp 200)
                 :headers {"Content-Type" "text/plain"}
                 :body "Forwarded"})
              (catch Exception e
                {:status 502 :headers {"Content-Type" "text/plain"} :body "Bad Gateway"})))))


(defn -main
  [& _args]
  (let [port (if-let [p (System/getenv "PORT")] (Integer/parseInt p) 8080)]
    (println (str "Starting server on port " port))
    (run-jetty app {:port port :join? false})))
