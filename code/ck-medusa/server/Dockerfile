FROM docker.vemic.com/xyz_dev/jetty9:1.0
MAINTAINER lvchenggang

ARG IMG_TAG=

LABEL Component="ck-medusa-server" \
      Name="xyz_dev/ck-medusa-server" \
      Version="${IMG_TAG}" 

ENV ORI_BIN_TARGET target
ENV PROFILE development

COPY build/etc/jetty/ ${JETTY_HOME}
COPY build/usr  /usr
COPY ${ORI_BIN_TARGET}/ck-medusa-server.war ${JETTY_HOME}/webapps
COPY src/main/resources/properties/dubbo-resolve.properties ${JETTY_HOME}/webapps

RUN chmod 755 /usr/local/bin/start_medusa_server.sh

CMD [ "start_medusa_server.sh" ]