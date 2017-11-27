package cn.xyz.io.admin.auth.basic;

import org.apache.commons.lang3.StringUtils;

/**
 * @author chaochenghan
 */
public class Main {

    public static void main(String[] args) throws Exception {
        if (StringUtils.isBlank(System.getProperty("spring.profiles.active"))) {
            System.setProperty("spring.profiles.active", "development");
        }
        System.setProperty("dubbo.properties.file",
                "dubbo/dubbo-" + System.getProperty("spring.profiles.active") + ".properties");

        // /**
        // * <pre>
        // * 两种方式开启JMX:
        // * (1) VM参数通过-Dcom.sun.management.jmxremote.xxx
        // * (2) 如下方式
        // * 注意: 不能通过设置环境变量,比如System.setProperty("com.sun.management.jmxremote","true");
        // * 方式启动
        // * </pre>
        // */
        // LocateRegistry.createRegistry(9009);
        // MBeanServer mbs = ManagementFactory.getPlatformMBeanServer();
        // Map<String, Object> env = new HashMap<String, Object>();
        // env.put("com.sun.management.jmxremote", "true");
        // env.put("com.sun.management.jmxremote.port", "9009");
        // env.put("com.sun.management.jmxremote.local.only", "false");
        // env.put("com.sun.management.jmxremote.authenticate", "false");
        // env.put("com.sun.management.jmxremote.ssl", "false");
        //
        // JMXServiceURL url = new JMXServiceURL("service:jmx:rmi:///jndi/rmi://localhost:9009/jmxrmi");
        // JMXConnectorServer cs = JMXConnectorServerFactory.newJMXConnectorServer(url, env, mbs);
        //
        // // Start the RMI connector server.
        // //
        // System.out.println("Start the RMI connector server");
        // cs.start();
        com.alibaba.dubbo.container.Main.main(new String[0]);
    }

}
