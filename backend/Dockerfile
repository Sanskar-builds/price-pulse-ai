FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY backend/src/main/java ./src/main/java
RUN mkdir -p classes && javac --add-modules jdk.httpserver -d classes src/main/java/com/pricepulse/PricePulseServer.java
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/classes ./classes
COPY sample-data/price-pulse ./sample-data/price-pulse
ENV PRICEPULSE_JAVA_PORT=8080
EXPOSE 8080
CMD ["java","--add-modules","jdk.httpserver","-cp","classes","com.pricepulse.PricePulseServer","/app"]
