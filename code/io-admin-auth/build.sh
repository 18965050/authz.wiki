#!/usr/bin/bash
if [ $# -lt 1 ]; then
        echo "usage: $0 branch"
        exit 1
fi

mvn clean install

if [ "$?" -ne 0 ];then
    echo "io-admin-auth编译失败,请检查..."
    exit 2
fi

# 删除容器及镜像
CONTAINER_ID=`docker ps -a | grep io-admin-auth | awk '{print $1}'`
if [ x"${CONTAINER_ID}" != x ];then
    docker rm -vf ${CONTAINER_ID}
fi

IMAGE_ID=`docker images | grep io-admin-auth | awk '{print $3}'`
if [ x"${IMAGE_ID}" != x ];then
    docker rmi -f ${IMAGE_ID}
fi

cd io-admin-auth-basic && chmod 755 docker_build.sh && ./docker_build.sh $1