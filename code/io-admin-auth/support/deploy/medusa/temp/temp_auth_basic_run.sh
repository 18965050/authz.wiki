#!/bin/bash
VARS=$*

if [ $# -lt 1 ]; then
        echo "usage: auth_basic_run.sh [debug] start|stop|restart"
        exit 1
fi

JAVA_OPTS=" -Djava.awt.headless=true -Djava.net.preferIPv4Stack=true -Ddubbo.shutdown.hook=true "


JAVA_DEBUG_OPTS=""
if [ "$1" = "debug" ]; then
    JAVA_DEBUG_OPTS=" -Xdebug -Xnoagent -Djava.compiler=NONE -Xrunjdwp:transport=dt_socket,address=2234,server=y,suspend=n "
    shift
fi

JAVA_MEM_OPTS=" -server -Xmx1g -Xms1g -Xmn256m -XX:MaxMetaspaceSize=256m -Xss1m -XX:+DisableExplicitGC -XX:+UseConcMarkSweepGC -XX:+CMSParallelRemarkEnabled -XX:+UseCMSCompactAtFullCollection -XX:LargePageSizeInBytes=128m -XX:+UseFastAccessorMethods -XX:+UseCMSInitiatingOccupancyOnly -XX:CMSInitiatingOccupancyFraction=70 -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/app/log -XX:+PrintGCDetails -XX:+PrintGCTimeStamps -Xloggc:/app/log/gc.txt -Dspring.profiles.active=development "


DEPLOY_DIR=/app/ck-medusa/target

SERVER_NAME=io-admin-auth-basic
SERVER_PROTOCOL=dubbo
SERVER_PORT=20990

if [ -z "$SERVER_NAME" ]; then
    SERVER_NAME=`hostname`
fi


#设置日志文件
STDOUT_FILE=/app/log/io-admin-auth-basic-stdout.log

if [ -f $STDOUT_FILE ];then
        rm -rf $STDOUT_FILE
fi

touch $STDOUT_FILE

#设置CLASSPATH LIB
LIB_DIR=$DEPLOY_DIR/lib

LIB_JARS=`ls $LIB_DIR|grep .jar|awk '{print "'$LIB_DIR'/"$0}'|tr "\n" ":"` 

PROJECT_JAR=`ls $DEPLOY_DIR|grep .jar|awk '{print "'$DEPLOY_DIR'/"$0}'`

#检查服务是否已经启动
PIDS=''
checkStarted(){
    PIDS=`ps -ef | grep java | grep "$PROJECT_JAR" |awk '{print $2}'`
    	if [ -n "$PIDS" ]; then
      	return 0
      else
        return 1
     fi
}

#主入口
case "$1" in
  start)
        echo -n "starting io-admin-auth-basic: "
        #检查服务是否已经启动
        if checkStarted ;then
           echo "ERROR: the $SERVER_NAME already started!"
           echo "PID: $PIDS"
           exit 1
        fi

        #启动服务
        nohup java $JAVA_OPTS $JAVA_MEM_OPTS $JAVA_DEBUG_OPTS -classpath $PROJECT_JAR:$LIB_JARS cn.xyz.io.admin.auth.basic.Main > $STDOUT_FILE 2>&1 &

        #判断服务何时启动好
        # 由于没有nc命令, 只能通过netstat判断
        COUNT=0
          while [ $COUNT -lt 1 ]; do    
          echo -e ".\c"
          sleep 1 
          if [ -n "$SERVER_PORT" ]; then
          	COUNT=`netstat -an | grep $SERVER_PORT | wc -l`
          fi
          
	        if [ $COUNT -gt 0 ]; then
	         	break
	        fi
	       done
         echo -e "\nthe server is started..."
         ;;
  stop)
        echo -n "stopping io-admin-auth-basic: "
          #dubbo提供优雅停机, 不能使用kill -9
        if checkStarted ;then
           kill  $PIDS
           while [ true ]; do
             	echo -e ".\c"
             	sleep 1 
	            if [ !checkStarted ]; then
	                    break
	            fi
           done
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
	      echo "usage: auth_basic_run.sh [debug] start|stop|restart"
	      exit 1
esac

 
exit 0