# ===== 构建阶段：Maven + JDK 21 =====
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
# 先拷贝 pom 和 Maven 镜像配置，单独一层以便缓存依赖
COPY pom.xml .
COPY settings.xml /root/.m2/settings.xml
RUN mvn -B -q dependency:go-offline || true
COPY src ./src
RUN mvn -B -q package -DskipTests

# ===== 运行阶段：仅 JRE =====
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
# 上传图片持久化目录
RUN mkdir -p /app/uploads
# 按容器内存动态限制堆内存，2G 内存服务器也能跑
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -Djava.security.egd=file:/dev/./urandom"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
