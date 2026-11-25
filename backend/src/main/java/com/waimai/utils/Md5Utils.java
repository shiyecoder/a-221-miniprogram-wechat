package com.waimai.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5 加密工具类
 * 用于密码加密，例如 "123456" 加密后为 "e10adc3949ba59abbe56e057f20f883e"
 */
public class Md5Utils {

    /**
     * 对字符串进行 MD5 加密
     * @param source 原始字符串
     * @return 加密后的32位小写十六进制字符串
     */
    public static String md5(String source) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(source.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                // 将每个字节转为两位十六进制字符
                String hex = Integer.toHexString(b & 0xff);
                if (hex.length() == 1) {
                    sb.append("0");
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5加密失败", e);
        }
    }

    /**
     * 验证密码是否匹配
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return true-匹配，false-不匹配
     */
    public static boolean verify(String rawPassword, String encodedPassword) {
        return md5(rawPassword).equals(encodedPassword);
    }
}
