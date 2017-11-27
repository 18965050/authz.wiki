package cn.xyz.medusa.examplea.functional;

import java.util.ArrayList;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.webapp.WebAppClassLoader;
import org.eclipse.jetty.webapp.WebAppContext;
import org.eclipse.jetty.websocket.jsr356.server.ServerContainer;
import org.eclipse.jetty.websocket.jsr356.server.deploy.WebSocketServerContainerInitializer;

import com.google.common.collect.Lists;

import cn.xyz.chaos.common.utils.Profiles;
import cn.xyz.medusa.websocket.WebSocketEndpoint;

/**
 * 使用Jetty运行调试Web应用, 在Console快速重载应用.
 * 支持 websocket 功能
 * @see https://github.com/jetty-project/embedded-jetty-websocket-examples
 */
public class DevServerA {

    public static final int PORT = 8081;
    public static final String CONTEXT = "/";
    public static final String RELATIVE_RESOURCE_BASE = "src/main/webapp";
    public static final String[] TLD_JAR_NAMES = new String[] { "sitemesh", "spring-webmvc", "shiro-web", "tiles" };
    private static final String WINDOWS_WEBDEFAULT_PATH = "../../server/src/test/resources/jetty/webdefault.xml";

    public static final String DUBBO_RESOLVE_FILE = "../../server/src/test/resources/properties/dubbo-resolve.properties";

    public static void main(String[] args) throws Exception {
        // 设定本地 dubbo 解析
        System.setProperty("dubbo.resolve.file", getAbsolutePath() + DUBBO_RESOLVE_FILE);
        // 设定Spring的profile
        Profiles.setProfileAsSystemProperty(Profiles.DEVELOPMENT);
        Server server = new Server();
        ServerConnector connector = new ServerConnector(server);
        connector.setPort(PORT);
        server.addConnector(connector);

        // 配置 jetty 服务
        WebAppContext webAppContext = new WebAppContext();
        webAppContext.setContextPath(CONTEXT);
        webAppContext.setResourceBase(getAbsolutePath() + RELATIVE_RESOURCE_BASE);
        webAppContext.setDefaultsDescriptor(getAbsolutePath() + WINDOWS_WEBDEFAULT_PATH);
        server.setHandler(webAppContext);
        supportJspAndSetTldJarNames(server, TLD_JAR_NAMES);

        try {
            // Initialize javax.websocket layer
            ServerContainer wscontainer = WebSocketServerContainerInitializer.configureContext(webAppContext);

            // Add WebSocket endpoint to javax.websocket layer
            wscontainer.addEndpoint(WebSocketEndpoint.class);

            System.out.println("[HINT] Don't forget to set -XX:MaxPermSize=128m");

            server.start();
            server.join();
            System.out.println("Server running at http://localhost:" + PORT + CONTEXT);
            System.out.println("[HINT] Hit Enter to reload the application quickly");

            // 等待用户输入回车重载应用
            while (true) {
                char c = (char) System.in.read();
                if (c == '\n') {
                    reloadContext(server);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(-1);
        }
    }

    public static String getAbsolutePath() {
        String path = null;
        String folderPath = DevServerA.class.getProtectionDomain().getCodeSource().getLocation().getPath().substring(1);
        if (folderPath.indexOf("target") > 0) {
            path = folderPath.substring(0, folderPath.indexOf("target"));
        }
        return path;
    }

    public static void supportJspAndSetTldJarNames(Server server, String... jarNames) {
        WebAppContext context = (WebAppContext) server.getHandler();
        // This webapp will use jsps and jstl. We need to enable the AnnotationConfiguration in order to correctly
        // set up the jsp container
        org.eclipse.jetty.webapp.Configuration.ClassList classlist = org.eclipse.jetty.webapp.Configuration.ClassList
                .setServerDefault(server);
        classlist.addBefore("org.eclipse.jetty.webapp.JettyWebXmlConfiguration",
                "org.eclipse.jetty.annotations.AnnotationConfiguration");
        // Set the ContainerIncludeJarPattern so that jetty examines these container-path jars for tlds, web-fragments
        // etc.
        // If you omit the jar that contains the jstl .tlds, the jsp engine will scan for them instead.
        ArrayList jarNameExprssions = Lists.newArrayList(".*/[^/]*servlet-api-[^/]*\\.jar$",
                ".*/javax.servlet.jsp.jstl-.*\\.jar$", ".*/[^/]*taglibs.*\\.jar$");
        int len$ = jarNames.length;

        for (String jarName : jarNames) {
            jarNameExprssions.add(".*/" + jarName + "-[^/]*\\.jar$");
        }

        context.setAttribute("org.eclipse.jetty.server.webapp.ContainerIncludeJarPattern",
                StringUtils.join(jarNameExprssions, '|'));
    }

    public static void reloadContext(Server server) throws Exception {
        WebAppContext context = (WebAppContext) server.getHandler();
        System.out.println("[INFO] Application reloading");
        context.stop();
        WebAppClassLoader classLoader = new WebAppClassLoader(context);
        classLoader.addClassPath(getAbsolutePath() + "target/classes");
        classLoader.addClassPath(getAbsolutePath() + "target/test-classes");
        context.setClassLoader(classLoader);
        context.start();
        System.out.println("[INFO] Application reloaded");
    }

}
