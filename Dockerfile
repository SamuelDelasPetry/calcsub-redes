FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY src/Main.java .
RUN javac Main.java
ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "Main"]