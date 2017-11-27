FROM docker.vemic.com/xyz_dev/centos7-ssh:1.3
MAINTAINER lvchenggang

LABEL Component="java8" \
      Name="xyz_dev/ssh-java8-centos7" \
      Version="1.0" 

ENV SOFTWARE_HOME /opt/software
ENV JAVA_HOME ${SOFTWARE_HOME}/java

RUN yum install -y net-tools && yum clean all

RUN mkdir -p ${SOFTWARE_HOME}

WORKDIR ${SOFTWARE_HOME}

RUN wget --no-cookies --header "Cookie: oraclelicense=accept-securebackup-cookie;" \
    http://download.oracle.com/otn-pub/java/jdk/8u144-b01/090f390dda5b47b9b721c7dfaa008135/jdk-8u144-linux-x64.tar.gz -O - | tar -xz
RUN mv jdk* java

RUN echo "export JAVA_HOME=${JAVA_HOME}" >> /etc/profile; \
    echo 'export PATH=${PATH}:${JAVA_HOME}/bin' >> /etc/profile
