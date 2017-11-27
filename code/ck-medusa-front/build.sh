#!/usr/bin/bash
if [ $# -lt 1 ]; then
        echo "usage: $0 branch"
        exit 1
fi

# 暂时先不连接
#if [ x"${SOURCE_PATH}" != x ];then
#   ln -s ${SOURCE_PATH}/node_modules/ node_modules
#fi

yarn config set registry http://192.168.51.44
yarn install
yarn run build

if [ "$?" -ne 0 ];then
    echo "ck-medusa-front编译失败,请检查..."
    exit 2
fi

# 删除容器及镜像
CONTAINER_ID=`docker ps -a | grep ck-medusa-front | awk '{print $1}'`
if [ x"${CONTAINER_ID}" != x ];then
    docker rm -vf ${CONTAINER_ID}
fi

IMAGE_ID=`docker images | grep ck-medusa-front | awk '{print $3}'`
if [ x"${IMAGE_ID}" != x ];then
    docker rmi -f ${IMAGE_ID}
fi

chmod 755 docker_build.sh && ./docker_build.sh $1
