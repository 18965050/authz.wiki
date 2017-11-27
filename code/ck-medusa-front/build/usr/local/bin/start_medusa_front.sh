#!/usr/bin/bash

if [ "${PROFILE}" = "development" ]; then
	sed -i 's/auth.xyz.cn/dauth.xyz.cn/g' /app/target/*.js
elif [ "${PROFILE}" = "test" ]; then
	sed -i 's/auth.xyz.cn/tauth.xyz.cn/g' /app/target/*.js
elif [ "${PROFILE}" = "preview" ]; then
	sed -i 's/auth.xyz.cn/pauth.xyz.cn/g' /app/target/*.js
fi;

source nginxStart
