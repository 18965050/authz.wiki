#!/usr/bin/bash
if [ $# -lt 1 ]; then
        echo "usage: ck_medusa_run.sh [debug] start|stop|restart"
        exit 1
fi

JAVA_DEBUG_OPTS=""
if [ "$1" = "debug" ]; then
    JAVA_DEBUG_OPTS=" -Xdebug -Xnoagent -Djava.compiler=NONE -Xrunjdwp:transport=dt_socket,address=2235,server=y,suspend=n "
    shift
fi

#检查服务是否已经启动
PIDS=''
checkStarted(){
    PIDS=`ps -ef | grep java | grep -i  start.jar |awk '{print $2}'`
      if [ -n "$PIDS" ]; then
         return 0
      else
         return 1
      fi
}

#设置日志文件
STDOUT_FILE=/app/log/ck-medusa-stdout.log

if [ -f $STDOUT_FILE ];then
   rm -rf $STDOUT_FILE
fi

#主入口
case "$1" in
  start)
        echo -n "starting ck_medusa: "
        #检查服务是否已经启动
        if checkStarted ;then
            echo "ERROR: ck_medusa already started!"
            echo "PID: $PIDS"
            exit 1
        fi

        #启动服务
        cd /opt/software/jetty
        nohup java $JAVA_DEBUG_OPTS -jar start.jar  -Dspring.profiles.active=development -Ddubbo.resolve.file=./webapps/dubbo-resolve.properties  > $STDOUT_FILE 2>&1 &

        echo -e "\nthe server is started..."
        ;;
  stop)
          echo -n "stopping ck_medusa: "
          #dubbo提供优雅停机, 不能使用kill -9
          if checkStarted ;then
                  kill  $PIDS
                  echo -e "\nthe server is stopped..."
          else
                  echo -e "\nno server to be stopped..."
          fi
          ;;
  restart)
          $0 stop 
          VARS=${VARS//restart/start}
          $0 $VARS
          ;;
  *)
          echo "usage: ck_medusa.sh start|stop|restart"
          exit 1
esac
 
exit 0

