#!/usr/bin/bash
if [ $# -lt 1 ]; then
        echo "usage: $0 branch"
        exit 1
fi

if [ x"${version}" != x ];then
    # 将version中的'/'转换为'-'
    version=`echo ${version}|sed 's/\//-/g'`
    # docker.vemic.com中删除已有镜像
    # docker.vemic.com登录用户名/密码的base64编码
    BASE64_USERPWD="eHl6X2RldjpYeXpATWljMjAxNw=="
    #需确保jq安装
    TOKEN=`curl -H "Authorization: Basic ${BASE64_USERPWD}" \
                   "http://docker.vemic.com/service/token?service=token-service&scope=repository:xyz_dev/ck-medusa-server:*" \
                   | jq -r ".token"`
    # 查询此镜像所有tag 
    ALL_TAGS_LENGTH=`curl -H "Authorization: Bearer ${TOKEN}" \
                     -X GET http://docker.vemic.com/v2/xyz_dev/ck-medusa-server/tags/list | jq -r ".tags|length"`
    if [ ${ALL_TAGS_LENGTH} -gt 0 ];then
        INDEX=0
        for ((TAG_INDEX=0;TAG_INDEX<${ALL_TAGS_LENGTH};TAG_INDEX++ ));do
            #注意: 每删除一次, tag都会发生变化,因此每次都从tags[0]中获取 
            ONE_TAG=`curl -H "Authorization: Bearer ${TOKEN}" \
                          -X GET http://docker.vemic.com/v2/xyz_dev/ck-medusa-server/tags/list \
                          | jq -r ".tags[${INDEX}]" | grep ${version}`
            if [ x"${ONE_TAG}" != x ];then
                echo "准备删除镜像docker.vemic.com/xyz_dev/ck-medusa-server:${ONE_TAG}"
                TAG_DIGEST=`curl -H "Authorization: Bearer ${TOKEN}" \
                                 -H "Accept: application/vnd.docker.distribution.manifest.v2+json" \
                                 -I -X GET http://docker.vemic.com/v2/xyz_dev/ck-medusa-server/manifests/${ONE_TAG} \
                                 | grep Docker-Content-Digest \
                                 | sed "s/Docker-Content-Digest://g" \
                                 | sed "s/ //g"`
                echo "tag digest:${TAG_DIGEST}"
                # 注意: TAG_DIGEST最后包含\r, 需要去除, 否则curl执行不成功
                curl -H "Authorization: Bearer ${TOKEN}" -I -X DELETE http://docker.vemic.com/v2/xyz_dev/ck-medusa-server/manifests/${TAG_DIGEST%$'\r'}
            else
                ((INDEX++))
            fi
        done
    fi     
fi

IMG_TAG=$1_`date "+%Y%m%d%H%M%S"`

# 将$IMG_TAG中的'/'转换为'-'
IMG_TAG=`echo ${IMG_TAG}|sed 's/\//-/g'`

docker build --rm --build-arg IMG_TAG=${IMG_TAG} -t docker.vemic.com/xyz_dev/ck-medusa-server:${IMG_TAG} .

docker login -u xyz_dev -p Xyz@Mic2017 docker.vemic.com

docker push docker.vemic.com/xyz_dev/ck-medusa-server:${IMG_TAG}
