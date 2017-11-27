FROM docker.vemic.com/xyz_dev/java8:1.0
MAINTAINER lvchenggang

LABEL Component="jetty" \
      Name="xyz_dev/ssh-jetty9-centos7" \
      Version="1.0" 

ENV JETTY_HOME ${SOFTWARE_HOME}/jetty

ENV IS_DEBUG false
ENV DEBUG_PORT 2235

WORKDIR ${SOFTWARE_HOME}

RUN wget http://central.maven.org/maven2/org/eclipse/jetty/jetty-distribution/9.4.6.v20170531/jetty-distribution-9.4.6.v20170531.tar.gz -O - | tar -xz
RUN mv jetty* jetty

COPY /etc/jetty ${JETTY_HOME}
COPY /root /
RUN cd ${JETTY_HOME} && mkdir work

RUN chmod 755 /usr/bin/container-entrypoint /usr/bin/jettyStart

RUN echo "export JETTY_HOME=${JETTY_HOME}" >> /etc/profile; \
    echo 'export PATH=${PATH}:${JETTY_HOME}/bin' >> /etc/profile

EXPOSE 9090

CMD [ "jettyStart" ]
ENTRYPOINT ["container-entrypoint"]

