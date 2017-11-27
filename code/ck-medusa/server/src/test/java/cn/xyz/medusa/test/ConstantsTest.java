package cn.xyz.medusa.test;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import cn.xyz.chaos.common.utils.ConfigUtils;
import cn.xyz.medusa.constants.ConfigLoader;
import cn.xyz.medusa.constants.MedusaConstants;

/**
 * Created by mengfanjun on 2017/7/24.
 */
public class ConstantsTest {

    @Before
    public void load() {
        new ConfigLoader().setPaths("properties/medusa.properties", "properties/dubbo-resolve.properties");
    }

    @Test
    public void test() {
        Assert.assertEquals(ConfigUtils.getProperty(MedusaConstants.CLIENT_ADDRESS), "serv.serv.1.0.0");
    }
}
