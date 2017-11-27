package cn.xyz.medusa.constants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.chaos.common.utils.PropertiesLoader;

/**
 * Created by mengfanjun on 2017/7/24.
 */
public class ConfigLoader {
    public void setPaths(String... resourcesPaths) {
        List<String> paths = new ArrayList<String>();
        paths.add("/properties/medusa-common.properties");// medusa-common包中的配置
        paths.add("/properties/medusa-client.properties");// medusa-client包中的配置
        if (resourcesPaths != null) {
            paths.addAll(Arrays.asList(resourcesPaths));
        }
        PropertiesLoader LOADER = new PropertiesLoader(paths.toArray(new String[paths.size()]));
        ConfigUtils.addProperties(LOADER.getProperties());
    }
}
