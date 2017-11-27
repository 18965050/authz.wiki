#!/usr/bin/bash

__setTimezoneAndUtf8() {
  sed -i 's/gpgcheck=1/gpgcheck=0/' /etc/yum.conf
  rm -rf /etc/localtime && ln -s /usr/share/zoneinfo/Asia/Shanghai /etc/localtime
  yum -y install kde-l10n-Chinese && yum -y reinstall glibc-common
  localedef -c -f UTF-8 -i zh_CN zh_CN.utf8
  echo "export LANG=zh_CN.utf8 LANGUAGE=zh_CN:zh LC_ALL=zh_CN.utf8">>/etc/profile
  export LANG=zh_CN.utf8 LANGUAGE=zh_CN:zh LC_ALL=zh_CN.utf8
}

__setTimezoneAndUtf8
