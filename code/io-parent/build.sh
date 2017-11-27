#!/usr/bin/bash
if [ $# -lt 1 ]; then
    echo "usage: $0 branch"
    exit 1
fi

mvn clean install

if [ "$?" -ne 0 ];then
    echo "io-parent编译失败,请检查..."
    exit 2
else
    echo "io-parent编译成功"
fi