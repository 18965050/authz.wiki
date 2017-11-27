#!/usr/bin/bash

JAVA_OPTS=" -server -Xmx1500m -Xms1500m -Xss1m -XX:+DisableExplicitGC -XX:+UseConcMarkSweepGC -XX:+CMSParallelRemarkEnabled -XX:+UseCMSCompactAtFullCollection -XX:LargePageSizeInBytes=128m -XX:+UseFastAccessorMethods -XX:+PrintGCDetails -Xloggc:${JETTY_HOME}/logs/gc.log "
if [ "${PROFILE}" = "development" ] || [ "${PROFILE}" = "test" ]; then
    export JAVA_OPTS+=" -Dspring.profiles.active=${PROFILE} -Ddubbo.properties.file=dubbo/dubbo-${PROFILE}.properties -Ddubbo.resolve.file=${JETTY_HOME}/webapps/dubbo-resolve.properties"
else
    export JAVA_OPTS+=" -Dspring.profiles.active=${PROFILE} -Ddubbo.properties.file=dubbo/dubbo-${PROFILE}.properties"
fi;

echo ${JAVA_OPTS}

source jettyStart
