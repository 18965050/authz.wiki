FROM docker.vemic.com/xyz_dev/java8:1.0
MAINTAINER lvchenggang

ARG IMG_TAG=

LABEL Component="io-admin-auth-basic" \
      Name="xyz_dev/io-admin-auth-basic" \
      Version="${IMG_TAG}" 

ENV ORI_BIN_TARGET target
ENV DEST_BIN_TARGET /app/target
ENV LOG_DIR /app/log

ENV IS_DEBUG false
ENV PROFILE development

WORKDIR ${DEST_BIN_TARGET}

RUN mkdir -p ${DEST_BIN_TARGET}/lib;mkdir -p ${DEST_BIN_TARGET}/classes;mkdir -p ${LOG_DIR}
     
COPY ${ORI_BIN_TARGET}/io-admin-auth-basic.jar ${DEST_BIN_TARGET}  
COPY ${ORI_BIN_TARGET}/lib ${DEST_BIN_TARGET}/lib
# for start_auth_basic.sh using
COPY ${ORI_BIN_TARGET}/classes ${DEST_BIN_TARGET}/classes

COPY /build /

RUN chmod 755 /usr/local/bin/container-entrypoint /usr/local/bin/start_auth_basic.sh

EXPOSE 20990
EXPOSE 2234

CMD [ "start_auth_basic.sh" ]
ENTRYPOINT [ "container-entrypoint" ]