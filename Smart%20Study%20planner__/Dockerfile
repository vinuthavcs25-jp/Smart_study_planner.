FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY src/ ./src/
COPY web/ ./web/
RUN javac --add-modules jdk.httpserver -d /app/out src/StudyPlanner.java
ENV PORT=8080
EXPOSE 8080
CMD ["java", "--add-modules", "jdk.httpserver", "-cp", "/app/out", "StudyPlanner"]
