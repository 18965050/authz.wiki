#!/usr/bin/bash
LIB_DIR=${DEST_BIN_TARGET}/lib

JAVA_OPTS=" -Djava.awt.headless=true -Djava.net.preferIPv4Stack=true -Ddubbo.shutdown.hook=true "

JAVA_DEBUG_OPTS=""
if [ "${IS_DEBUG}" = "true" ]; then
    JAVA_DEBUG_OPTS=" -Xdebug -Xnoagent -Djava.compiler=NONE -Xrunjdwp:transport=dt_socket,address=2234,server=y,suspend=n "
fi

JAVA_MEM_OPTS=" -server -Xmx1g -Xms1g -Xmn256m -XX:MaxMetaspaceSize=128m -Xss1m \
      -XX:+DisableExplicitGC -XX:+UseConcMarkSweepGC -XX:+CMSParallelRemarkEnabled -XX:+UseCMSCompactAtFullCollection \
      -XX:LargePageSizeInBytes=128m -XX:+UseFastAccessorMethods -XX:+UseCMSInitiatingOccupancyOnly \
      -XX:CMSInitiatingOccupancyFraction=70 -XX:+HeapDumpOnOutOfMemoryError \
      -XX:HeapDumpPath=${LOG_DIR} -XX:+PrintGCDetails -XX:+PrintGCTimeStamps \
      -Xloggc:${LOG_DIR}/auth_basic_gc.txt -Dspring.profiles.active=${PROFILE} "

SERVER_NAME=`sed '/dubbo.application.name/!d;s/.*=//' ${DEST_BIN_TARGET}/classes/dubbo/dubbo-development.properties | tr -d '\r'`
SERVER_PROTOCOL=`sed '/dubbo.protocol.name/!d;s/.*=//' ${DEST_BIN_TARGET}/classes/dubbo/dubbo-development.properties | tr -d '\r'`
SERVER_PORT=`sed '/dubbo.protocol.port/!d;s/.*=//' ${DEST_BIN_TARGET}/classes/dubbo/dubbo-development.properties | tr -d '\r'`

if [ -z "$SERVER_NAME" ]; then
    SERVER_NAME=`hostname`
fi


#设置日志文件
STDOUT_LOG_FILE=${LOG_DIR}/io-admin-auth-basic-stdout.log

if [ -f ${STDOUT_LOG_FILE} ];then
        rm -rf ${STDOUT_LOG_FILE}
fi
touch ${STDOUT_LOG_FILE}

PROJECT_JAR=`ls ${DEST_BIN_TARGET}|grep .jar|awk '{print "'${DEST_BIN_TARGET}'/"$0}'`
LIB_JARS=`ls ${LIB_DIR}|grep .jar|awk '{print "'${LIB_DIR}'/"$0}'|tr "\n" ":"` 

#主入口
echo -n "starting io-admin-auth-basic: "

#启动服务
nohup java ${JAVA_OPTS} ${JAVA_MEM_OPTS} ${JAVA_DEBUG_OPTS} -classpath ${PROJECT_JAR}:${LIB_JARS} cn.xyz.io.admin.auth.basic.Main > ${STDOUT_LOG_FILE} 2>&1 &

#判断服务何时启动好.由于没有nc命令, 只能通过netstat判断
COUNT=0
while [ ${COUNT} -lt 1 ]; do    
  echo -e ".\c"
  sleep 1 
  if [ -n "${SERVER_PORT}" ]; then
    COUNT=`netstat -an | grep ${SERVER_PORT} | wc -l`
    #if [ "$SERVER_PROTOCOL" == "dubbo" ]; then
    # COUNT=`echo status | nc -i 1 127.0.0.1 $SERVER_PORT | grep -c OK`
    #else
    # COUNT=`netstat -an | grep $SERVER_PORT | wc -l`
    #fi
    #else
    #  COUNT=`ps -ef | grep java | grep "$DEPLOY_DIR" | awk '{print $2}' | wc -l`
  fi
  
  if [ $COUNT -gt 0 ]; then
    break
  fi
done
echo -e "\nthe server is started..."

# 执行完成不退出
tail -f /dev/null

