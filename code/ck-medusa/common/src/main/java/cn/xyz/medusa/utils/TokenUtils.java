package cn.xyz.medusa.utils;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;

import com.fasterxml.jackson.core.JsonProcessingException;

import cn.xyz.medusa.dto.ClientTokenInfoDTO;
import cn.xyz.medusa.dto.CommonTokenInfoDTO;
import cn.xyz.medusa.dto.ServerTokenInfoDTO;

/**
 * 令牌工具类
 * @author zhangpeng0913
 * @date 2017/5/16.
 */
public class TokenUtils {
    /**
     * 加密算法
     */
    private static final String KEY_ALGORITHM = "DESede";

    /**
     * 算法名称/加密模式/填充方式
     */
    private static final String CIPHER_ALGORITHM = "DESede/ECB/PKCS5Padding";

    /**
     * 摘要算法
     */
    private static final String DIGEST_ALGORITHM = "SHA";

    /**
     * 密钥。注意：DESede的密钥长度必须为24字节
     */
    private static final String SECERT_KEY = "***XYZ auth secert key**";

    /**
     * 生成服务器令牌接口。 成功返回字符串，失败返回null。
     * @param tokenPolicyDTO
     * @return
     * @throws Exception
     */
    public static String generateServerToken(ServerTokenInfoDTO tokenPolicyDTO) {
        if (!validate(tokenPolicyDTO)) {
            return null;
        }
        return encrypt(tokenPolicyDTO);
    }

    /**
     * 解析服务器令牌接口。 成功返回ServerTokenInfoDTO对象，失败返回null。
     * @param token
     * @return
     * @throws Exception
     */
    public static ServerTokenInfoDTO resolveServerToken(String token) {
        ServerTokenInfoDTO serverTokenInfoDTO = null;
        try {
            serverTokenInfoDTO = decrypt(token, ServerTokenInfoDTO.class);

            if (!validate(serverTokenInfoDTO)) {
                return null;
            }
        } catch (NoSuchPaddingException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (InvalidKeyException e) {
            e.printStackTrace();
        } catch (BadPaddingException e) {
            e.printStackTrace();
        } catch (IllegalBlockSizeException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return serverTokenInfoDTO;
    }

    /**
     * 生成客户端令牌接口。 成功返回字符串，失败返回null。
     * @param tokenPolicyDTO
     * @return
     * @throws Exception
     */
    public static String generateClientToken(ClientTokenInfoDTO tokenPolicyDTO) {
        if (!validate(tokenPolicyDTO)) {
            return null;
        }
        return encrypt(tokenPolicyDTO);
    }

    /**
     * 解析客户端令牌接口。 成功返回ServerTokenInfoDTO对象，失败返回null。
     * @param token
     * @return
     * @throws Exception
     */
    public static ClientTokenInfoDTO resolveClientToken(String token) {
        ClientTokenInfoDTO clientTokenInfoDTO = null;
        try {
            clientTokenInfoDTO = decrypt(token, ClientTokenInfoDTO.class);

            if (!validate(clientTokenInfoDTO)) {
                return null;
            }
        } catch (NoSuchPaddingException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (InvalidKeyException e) {
            e.printStackTrace();
        } catch (BadPaddingException e) {
            e.printStackTrace();
        } catch (IllegalBlockSizeException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return clientTokenInfoDTO;
    }

    /**
     * 生成一个 gsid
     * @param tokenPolicyDTO
     * @return
     */
    public static String generateGsId() {
        return generateIdentifyString();
    }

    /**
     * 生成一个 ticket
     * @param tokenPolicyDTO
     * @return
     */
    public static String generateTicket() {
        return generateIdentifyString();
    }

    /**
     * 校验服务器令牌信息是否有效
     * @param serverTokenInfoDTO
     * @return
     */
    public static boolean validate(ServerTokenInfoDTO serverTokenInfoDTO) {
        if (null == serverTokenInfoDTO) {
            return false;
        }

        if (!validateCommonTokenInfo(serverTokenInfoDTO)) {
            return false;
        }

        if (null == serverTokenInfoDTO.getLoginType() || StringUtils.isBlank(serverTokenInfoDTO.getTicket())
                || null == serverTokenInfoDTO.getTicketLife() || null == serverTokenInfoDTO.getResponseTime()) {
            return false;
        }

        long existedTime = System.currentTimeMillis() - serverTokenInfoDTO.getResponseTime().getTime();
        if (existedTime > serverTokenInfoDTO.getTicketLife().longValue()) {
            return false;
        }

        return true;
    }

    /**
     * 校验服务器令牌信息是否有效
     * @param serverTokenInfoDTO
     * @param appId
     * @return
     */
    public static boolean validate(ServerTokenInfoDTO serverTokenInfoDTO, Integer appId) {
        if (!validate(serverTokenInfoDTO)) {
            return false;
        }

        if (null == appId) {
            return false;
        }

        if (serverTokenInfoDTO.getAppId().intValue() != appId.intValue()) {
            return false;
        }

        return true;
    }

    /**
     * 校验客户端令牌信息是否有效
     * @param clientTokenInfoDTO
     * @return
     */
    public static boolean validate(ClientTokenInfoDTO clientTokenInfoDTO) {
        if (null == clientTokenInfoDTO) {
            return false;
        }

        if (!validateCommonTokenInfo(clientTokenInfoDTO)) {
            return false;
        }

        if (StringUtils.isBlank(clientTokenInfoDTO.getCallbackUrl())) {
            return false;
        }

        return true;
    }

    /**
     * <p>
     * 使用对称加密算法 DESede 对数据 content 进行加密，最后将生成的二进制数据转为 URL 安全的 Base64 字符串
     * </p>
     * <p>
     * 成功返回字符串，失败返回 null
     * </p>
     * @param content
     * @param <T>
     * @return
     */
    private static <T> String encrypt(T content) {
        if (null == content) {
            return null;
        }

        // 将实体数据转为json
        byte[] ciphertext;
        try {
            String json = FrontendAppHelper.toJson(content);
            // 使用DESede对称加密算法对内容进行加密
            SecretKey secretKey = new SecretKeySpec(SECERT_KEY.getBytes(), KEY_ALGORITHM);
            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            ciphertext = cipher.doFinal(json.getBytes());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

        // 将加密后的二进制数据转为 URL 安全的 Base64 编码
        return Base64.encodeBase64URLSafeString(ciphertext);
    }

    /**
     * 使用对称加密算法DESede对 token 字符串进行解密，token 必须是 URL 安全的 Base64 字符串，最后返回 classType 类型的数据
     * @param token
     * @param classType
     * @param <T>
     * @return
     * @throws NoSuchPaddingException
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws BadPaddingException
     * @throws IllegalBlockSizeException
     * @throws IOException
     */
    private static <T> T decrypt(String token, Class<T> classType) throws NoSuchPaddingException,
            NoSuchAlgorithmException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException, IOException {
        if (StringUtils.isBlank(token)) {
            throw new NullPointerException("令牌信息为空");
        }

        // 解析安全的Base64编码为已加密的二进制数据
        byte[] ciphertext = Base64.decodeBase64(token);

        // 解密已加密的二进制数据
        SecretKey secretKey = new SecretKeySpec(SECERT_KEY.getBytes(), KEY_ALGORITHM);
        Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] json = cipher.doFinal(ciphertext);

        // 将实体数据转为json
        return FrontendAppHelper.fromJson(json, classType);
    }

    /**
     * 使用数字摘要算法 SHA 对数据 content 进行加密，最后将生成的二进制数据转为安全的Base64
     * @param content
     * @param <T>
     * @return
     * @throws NoSuchAlgorithmException
     * @throws JsonProcessingException
     */
    private static <T> String digest(T content) throws NoSuchAlgorithmException, JsonProcessingException {
        if (null == content) {
            throw new NullPointerException("content 为空");
        }

        // 将实体数据转为json

        String json = FrontendAppHelper.toJson(content);

        // 指定摘要算法
        MessageDigest shaDigest = MessageDigest.getInstance(DIGEST_ALGORITHM);
        // 更新要计算的内容
        shaDigest.update(json.getBytes());
        // 完成哈希计算，得到摘要
        byte[] shaEncoded = shaDigest.digest();

        // 将摘要后的二进制数据转为安全的Base64编码
        return Base64.encodeBase64URLSafeString(shaEncoded);
    }

    /**
     * 生成唯一标识字符串
     * @return
     */
    private static String generateIdentifyString() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString();
    }

    private static boolean validateCommonTokenInfo(CommonTokenInfoDTO commonTokenInfoDTO) {
        if (null == commonTokenInfoDTO.getAppId() || StringUtils.isBlank(commonTokenInfoDTO.getUrl())) {
            return false;
        }

        return true;
    }
}
