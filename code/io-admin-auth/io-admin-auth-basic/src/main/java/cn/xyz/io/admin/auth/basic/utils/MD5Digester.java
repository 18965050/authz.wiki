/*
 * Copyright 2010 Focus Technology, Co., Ltd. All rights reserved.
 */
package cn.xyz.io.admin.auth.basic.utils;

import org.jasypt.digest.StandardStringDigester;

/**
 * MD5算法,一般强度摘要，针对String
 *
 * @author zhoufengbo
 */
public class MD5Digester {

    private final StandardStringDigester digester;

    public MD5Digester() {
        digester = new StandardStringDigester();
        digester.initialize();
    }

    public byte[] digest(byte[] message) throws Exception {
        throw new Exception("this is String Digester, not support byte[]");
    }

    public String digest(String message) throws Exception {

        try {
            return digester.digest(message);
        }
        catch (Exception ex) {
            throw new Exception(ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage());
        }
    }

    public boolean matches(byte[] message, byte[] digest) throws Exception {
        throw new Exception("this is String Digester, not support byte[]");
    }

    public boolean matches(String message, String digest) throws Exception {

        try {
            return digester.matches(message, digest);
        }
        catch (Exception ex) {
            throw new Exception(ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage());
        }
    }

}
