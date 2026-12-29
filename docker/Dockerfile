# Imagem de Build
#   https://rh-openjdk.github.io/redhat-openjdk-containers/ubi9-openjdk-containers-1.24/ubi9-openjdk-25.html
FROM artefatos.bradesco.com.br/imagembase-docker-central/ubi9_custom/openjdk-25:daily-update AS builder

ARG PACKAGE_NAME

ENV FINAL_JAR_ARTIFACT_NAME=$PACKAGE_NAME.jar
COPY /target/$FINAL_JAR_ARTIFACT_NAME $FINAL_JAR_ARTIFACT_NAME

RUN mkdir -p /home/default/extracted
RUN java -Djarmode=tools -jar $FINAL_JAR_ARTIFACT_NAME extract --layers --launcher --destination /home/default/extracted && \
    rm -f $FINAL_JAR_ARTIFACT_NAME  && \
    rm -f $project_build_finalName /home/default/extracted/application/BOOT-INF/classes/application-default.yml

# Imagem de Runtime
#   https://rh-openjdk.github.io/redhat-openjdk-containers/ubi9-openjdk-containers-1.24/ubi9-openjdk-25-runtime.html
#   USER default
#   WORKDIR /home/default
FROM artefatos.bradesco.com.br/imagembase-docker-central/ubi9_custom/openjdk-25-runtime:daily-update AS runtime

ARG PACKAGE_NAME
ARG PACKAGE_VERSION
ARG PACKAGE_DESCRIPTION="Processamento de regras de negócio da averbadora Quantum na jornada de Consulta de Margem"
ARG PACKAGE_AUTHORS="Bradesco | Chapter Java"
ARG BRADESCO_DOCUMENTATION="https://confluence.bradesco.com.br:8443/display/HBLESC/WK%3A+Welcome+Kit"

LABEL org.opencontainers.image.title="$PACKAGE_NAME" \
      io.k8s.display-name="$PACKAGE_NAME" \
      org.opencontainers.image.version="$PACKAGE_VERSION" \
      release="$PACKAGE_VERSION" \
      org.opencontainers.image.description="$PACKAGE_DESCRIPTION" \
      io.k8s.description="$PACKAGE_DESCRIPTION" \
      description="$PACKAGE_DESCRIPTION" \
      summary="$PACKAGE_DESCRIPTION" \
      org.opencontainers.image.authors="$PACKAGE_AUTHORS" \
      maintainer="$PACKAGE_AUTHORS" \
      org.opencontainers.image.documentation="$BRADESCO_DOCUMENTATION" \
      name="artefatos.bradesco.com.br/imagembase-docker-central/$PACKAGE_NAME" \
      url="https://artefatos.bradesco.com.br/imagembase-docker-central/$PACKAGE_NAME" \
      usage="$BRADESCO_DOCUMENTATION" \
      distribution-scope="internal"

# Configuração de S.O.
ENV TIMEZONE="UTC"
ENV TZ=$TIMEZONE
ENV LANG="pt_BR.UTF-8"

# Receber o profile ativo via variável de ambiente
ENV SPRING_PROFILES_ACTIVE="container"
ENV CONFIG_ADDITIONAL_LOCATION="optional:file:./config/application.yml"

COPY --from=builder /home/default/extracted/dependencies/ ./
COPY --from=builder /home/default/extracted/spring-boot-loader/ ./
COPY --from=builder /home/default/extracted/snapshot-dependencies/ ./
COPY --from=builder /home/default/extracted/application/ ./

ENTRYPOINT exec java $JAVA_OPTS \
    -Djava.security.egd=file:/dev/./urandom \
    -Duser.timezone=$TIMEZONE \
    org.springframework.boot.loader.launch.JarLauncher
