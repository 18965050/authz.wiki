#!/usr/bin/bash

__installSSHD_zsh(){
  yum -y install epel-release
  yum -y update
  yum clean all
  yum -y install wget openssh-server passwd iproute zsh sudo git-core autojump autojump-zsh;yum clean all
  # zsh
  chsh -s /bin/zsh
  sed -i 's/bash/zsh/' /etc/default/useradd
  # basic tools
  yum install -y wget 
  yum install -y net-tools
  # sshd
  mkdir /var/run/sshd
  ssh-keygen -q -b 1024 -N '' -t rsa -f /etc/ssh/ssh_host_rsa_key && \
  ssh-keygen -q -b 1024 -N '' -t dsa -f /etc/ssh/ssh_host_dsa_key && \
  ssh-keygen -q -b 521 -N '' -t ecdsa -f /etc/ssh/ssh_host_ecdsa_key && \
  ssh-keygen -q -b 521 -N '' -t ed25519 -f /etc/ssh/ssh_host_ed25519_key
  # ssh config
  sed -i -r 's/.?UseDNS\syes/UseDNS no/' /etc/ssh/sshd_config && \
  sed -i -r 's/.?ChallengeResponseAuthentication.+/ChallengeResponseAuthentication no/' /etc/ssh/sshd_config && \
  sed -i -r 's/.?PermitRootLogin.+/PermitRootLogin yes/' /etc/ssh/sshd_config
  # root pass
  ROOT_PASS=bigbang
  echo -e "$ROOT_PASS\n$ROOT_PASS" | (passwd --stdin root)
  echo ssh root password: $ROOT_PASS
}

__installSSHD_zsh
