FROM clojure
RUN mkdir -p /usr/src/app
WORKDIR /usr/src/app
COPY container_src/project.clj /usr/src/app/
RUN lein deps
COPY container_src /usr/src/app
RUN mv "$(lein uberjar | sed -n 's/^Created \(.*standalone\.jar\)/\1/p')" app-standalone.jar
EXPOSE 8080
CMD ["java", "-jar", "app-standalone.jar"]
