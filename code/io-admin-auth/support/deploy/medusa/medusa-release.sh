#!/bin/bash 
function git_oper() {
    cd ${SOURCE_PATH}
    gitok=false
    isRemoteBranch=false
    if [  -d "./${repository}" ];then
        cd ./${repository}
        #(1)删除git状态零时文件
        if [ -f "gitstatus.tmp" ];then
            rm -rf gitstatus.tmp
        fi

        #(2) 判断是否存在.git目录
        if [ -d "./.git" ];then
            #(3) 判断git是否可用 
            git status &> gitstatus.tmp
            grep -iwq 'not a git repository' gitstatus.tmp && gitok=false || gitok=true
        fi

        #返回到主目录
        cd ${SOURCE_PATH}
    fi

    if ${gitok};then
        cd ./${repository}
        git reset --hard
        git clean -ffdx
        git fetch
        echo "git fetch ${repository} remote repository 到本地成功"
    else
        #删除所有内容,便于重新进行git clone
        if [ "${repository}" ==  "io-admin-auth" ];then
            rm -rf io-admin-auth
            git clone --no-checkout git:io/${repository}
        elif [ "${repository}" ==  "ck-medusa" ];then
            rm -rf ck-medusa
            git clone --no-checkout git:ck/${repository}
        elif [ "${repository}" ==  "io-parent" ];then
            rm -rf io-parent
            git clone --no-checkout git:io/${repository}
        elif [ "${repository}" ==  "ck-medusa-front" ];then
            rm -rf ck-medusa-front
            git clone --no-checkout git:ck/${repository}		
        else
            echo "仓储(${repository})不正确,请确认"
            return
        fi
            echo "git clone ${repository} remote repository 到本地成功"
            cd ./${repository}
    fi

    echo "检出 ${repository} ${version} 对应代码"
    gitRemoteBranch=`git branch -r`
    echo -e  "$gitRemoteBranch"|grep -iwq ${version} && isRemoteBranch=true || isRemoteBranch=false
    if ${isRemoteBranch};then
        echo "找到${version}对应的远端分支"
        git checkout -f 'origin/'${version}
    else
        git checkout -f ${version}
    fi
    
    #更新子模块代码
    git submodule update --init --recursive --force 
    echo "代码检出完成！"
}

##############################__MAIN__########################################
export LANG="en_US.UTF-8"
repository=`echo $1`
export version=`echo $2`
if [ "${repository}" ==  "" ] || [ "${version}" ==  "" ];then
    echo "用法：medusa_release.sh repository version"
    echo "      repository: git仓储或all"
    echo "      version: git版本号"
        exit 0
fi
export SOURCE_PATH=/home/INS/source
COMMAND_PATH=/home/INS/command

if [ ! -d "${SOURCE_PATH}" ];then
        mkdir -p ${SOURCE_PATH}
fi

if [ ! -d "${SOURCE_PATH}/node_modules" ];then
        mkdir -p ${SOURCE_PATH}/node_modules
fi

echo "准备进行项目${repository}编译及镜像制作..."

if [ "${repository}" ==  "all" ];then
    source medusa-release.sh io-parent ${version}
    source medusa-release.sh io-admin-auth ${version}
    source medusa-release.sh ck-medusa ${version}
    source medusa-release.sh ck-medusa-front ${version}
elif [ "${repository}" ==  "io-parent" ] || \
     [ "${repository}" ==  "io-admin-auth" ] || \
     [ "${repository}" ==  "ck-medusa" ] || \
     [ "${repository}" ==  "ck-medusa-front" ];then
    git_oper
	chmod 755 build.sh && ./build.sh ${version}    
else
	echo "项目仓储输入错误, 脚本终止"
	exit 1
fi





