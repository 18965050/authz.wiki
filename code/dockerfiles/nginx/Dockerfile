FROM docker.vemic.com/xyz_dev/centos7-ssh:1.3
MAINTAINER khan

# Labels consumed by Red Hat build service
LABEL Component="nginx" \
      Name="khan/ssh-nginx112-centos7" \
      Version="1.12.1" 

# Labels could be consumed by OpenShift
LABEL io.k8s.description="nginx [engine x] is an HTTP and reverse proxy server, a mail proxy server, and a generic TCP/UDP proxy server, originally written by Igor Sysoev." \
      io.k8s.display-name="nginx 1.12.1" \
      io.openshift.expose-services="80:http" \
      io.openshift.tags="nginx"

ADD ./nginx.repo /etc/yum.repos.d/nginx.repo

RUN yum -y install nginx && \
    yum clean all && \
    mkdir -p /usr/share/nginx/html

ADD root /

RUN chmod 755 /usr/bin/base-init /usr/bin/com-base /usr/bin/container-entrypoint

# ADD https://git.centos.org/sources/httpd/c7/acf5cccf4afaecf3afeb18c50ae59fd5c6504910 /usr/share/nginx/html/
# RUN sed -i -e 's/Apache/nginx/g' -e '/apache_pb.gif/d' /usr/share/nginx/html/index.html
RUN echo "nginx on CentOS7" > /usr/share/nginx/html/index.html

EXPOSE 80

CMD [ "nginxStart" ]
ENTRYPOINT ["container-entrypoint"]

