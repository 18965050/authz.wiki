FROM docker.vemic.com/xyz_dev/ssh-nginx:1.1
MAINTAINER lvchenggang

ARG IMG_TAG=

LABEL Component="ck-medusa-front" \
      Name="xyz_dev/ck-medusa-front" \
      Version="${IMG_TAG}" 

ENV ORI_BIN_TARGET dist
ENV DEST_BIN_TARGET /app/target

ENV PROFILE development

COPY ${ORI_BIN_TARGET} ${DEST_BIN_TARGET}
COPY build/nginx/nginx-medusa.conf /etc/nginx/conf.d/

COPY build/usr  /usr
RUN chmod 755 /usr/local/bin/start_medusa_front.sh

CMD [ "start_medusa_front.sh" ]
