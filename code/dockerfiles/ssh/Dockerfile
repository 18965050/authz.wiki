FROM centos:centos7
MAINTAINER khan

ADD root /
RUN chmod 755 /build/*.sh && \
  ./build/set-timezone-and-utf8.sh && \
  ./build/install-sshd-zsh.sh && \
  ./build/install-oh-my-zsh.sh && \
  /usr/bin/container-entrypoint && \
  /usr/bin/base-init && \
  /usr/bin/com-base
  
# setting ENV
ENV LANG=zh_CN.utf8 \
  LANGUAGE=zh_CN:zh \
  LC_ALL=zh_CN.utf8 \
  SHELL=/bin/zsh

EXPOSE 22

ENTRYPOINT ["container-entrypoint"]
