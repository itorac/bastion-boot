package com.bastion.framework.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.EnumSet;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;

/**
 * 本地 RememberMe 签名密钥持久化：未配置 BASTION_REMEMBER_ME_KEY 时复用同一密钥，
 * 避免每次重启随机生成导致浏览器残留的 remember-me Cookie 失效。
 * 生产环境仍由 prod profile 自检强制要求显式配置 BASTION_REMEMBER_ME_KEY。
 *
 * @author itorac
 */
@Slf4j
public final class LocalRememberMeKeyStore
{
    private static final String KEY_FILE_PROPERTY = "BASTION_REMEMBER_ME_KEY_FILE";

    private static final String DEFAULT_RELATIVE_PATH = ".bastion-boot/remember-me.key";

    private static final int KEY_BYTES = 32;

    private static final int MIN_KEY_LENGTH = 16;

    private LocalRememberMeKeyStore()
    {
    }

    public static String loadOrCreate()
    {
        return loadOrCreate(defaultPath());
    }

    /** 供测试使用，可指定密钥文件路径 */
    public static String loadOrCreate(Path keyFile)
    {
        try
        {
            String existing = readKey(keyFile);
            if (existing != null)
            {
                return existing;
            }
            String generated = generateKey();
            writeKey(keyFile, generated);
            log.info("已生成本地 RememberMe 签名密钥并持久化至 {}（重启后复用；生产请配置 BASTION_REMEMBER_ME_KEY）", keyFile);
            return generated;
        }
        catch (FileAlreadyExistsException e)
        {
            try
            {
                String concurrent = readKey(keyFile);
                if (concurrent != null)
                {
                    return concurrent;
                }
            }
            catch (IOException ignored)
            {
                // 回退到随机密钥
            }
        }
        catch (Exception e)
        {
            log.warn("无法持久化本地 RememberMe 签名密钥（{}），本次启动使用随机密钥，重启后旧 Cookie 将失效: {}",
                    keyFile, e.getMessage());
        }
        return generateKey();
    }

    private static String generateKey()
    {
        byte[] bytes = new byte[KEY_BYTES];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static Path defaultPath()
    {
        String configured = System.getProperty(KEY_FILE_PROPERTY);
        if (configured == null || configured.isBlank())
        {
            configured = System.getenv(KEY_FILE_PROPERTY);
        }
        if (configured != null && !configured.isBlank())
        {
            return Paths.get(configured);
        }
        return Paths.get(System.getProperty("user.home"), DEFAULT_RELATIVE_PATH);
    }

    private static String readKey(Path keyFile) throws IOException
    {
        if (!Files.isRegularFile(keyFile))
        {
            return null;
        }
        String content = Files.readString(keyFile, StandardCharsets.UTF_8).trim();
        if (content.length() < MIN_KEY_LENGTH)
        {
            if (!content.isEmpty())
            {
                log.warn("本地 RememberMe 密钥文件 {} 长度不足 {} 位，将重新生成", keyFile, MIN_KEY_LENGTH);
            }
            return null;
        }
        return content;
    }

    private static void writeKey(Path keyFile, String key) throws IOException
    {
        Path parent = keyFile.toAbsolutePath().getParent();
        if (parent != null)
        {
            Files.createDirectories(parent);
        }
        StandardOpenOption[] options = Files.exists(keyFile)
                ? new StandardOpenOption[] { StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE }
                : new StandardOpenOption[] { StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE };
        Files.writeString(keyFile, key, StandardCharsets.UTF_8, options);
        try
        {
            Set<PosixFilePermission> perms = EnumSet.of(
                    PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE);
            Files.setPosixFilePermissions(keyFile, perms);
        }
        catch (UnsupportedOperationException ignored)
        {
            // Windows 文件系统不支持 POSIX 权限
        }
    }
}
