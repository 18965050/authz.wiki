#!/usr/bin/bash

__install_ohmyzsh() {
# Create a user to SSH into as.
sh -c "$(curl -fsSL http://git.xyz.cn/dream/oh-my-zsh/raw/master/tools/install.sh)"
sed -i 's/# DISABLE_AUTO_UPDATE="true"/DISABLE_AUTO_UPDATE="false"/' ~/.zshrc
sed -i 's/# export UPDATE_ZSH_DAYS=13/export UPDATE_ZSH_DAYS=90/' ~/.zshrc
sed -i 's/# HIST_STAMPS="mm\/dd\/yyyy"/HIST_STAMPS="yyyy-mm-dd"/' ~/.zshrc
sed -i 's/plugins=.*$/plugins=(git compleat sudo docker mvn npm autojump)/' ~/.zshrc
# fix CentOS base locale error
# echo "localedef -c -f UTF-8 -i zh_CN zh_CN.utf8">>~/.zshrc
localedef -c -f UTF-8 -i zh_CN zh_CN.utf8
}

# Call all functions
__install_ohmyzsh

