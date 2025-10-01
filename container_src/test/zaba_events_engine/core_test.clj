(ns zaba-events-engine.core-test
  (:require [clojure.test :refer :all]
            [zaba-events-engine.core :as core])
  (:import (java.io ByteArrayInputStream)))

(defn str->stream [s]
  (ByteArrayInputStream. (.getBytes (or s "") "UTF-8")))

(deftest post-root-forwards-body
  (testing "POST / forwards request body to example.com"
    (let [sent (atom nil)
          fake-resp {:status 204}
          req {:request-method :post :uri "/" :body (str->stream "hello world")}] 
      (with-redefs [core/forward-body (fn [body]
                                        (reset! sent body)
                                        fake-resp)]
        (let [resp (core/app req)]
          (is (= "hello world" @sent))
          (is (= 204 (:status resp))))))))

(deftest non-post-method-returns-405
  (is (= 405 (:status (core/app {:request-method :get :uri "/" :body (str->stream "x")})))))

(deftest non-root-path-returns-404
  (is (= 404 (:status (core/app {:request-method :post :uri "/other" :body (str->stream "x")})))))
