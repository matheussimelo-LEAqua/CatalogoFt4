# Estágio 1: Build com JDK 21
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Copia primeiro o wrapper e o pom.xml para aproveitar cache das dependências
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copia o código-fonte e gera o .jar (testes já rodam antes no CI/local)
COPY src ./src
RUN ./mvnw clean package -DskipTests -B

# Estágio 2: Imagem final enxuta só com JRE 21
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]