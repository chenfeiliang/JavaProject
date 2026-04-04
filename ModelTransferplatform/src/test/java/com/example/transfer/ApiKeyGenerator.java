package com.example.transfer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Scanner;

/**
 * API Key 生成器
 * 用于生成和管理客户端 API Key
 */
public class ApiKeyGenerator {

    private static final String CLIENT_KEYS_FILE = "src/main/resources/client-keys.json";
    private static final String KEY_PREFIX = "sk-";
    private static final int KEY_LENGTH = 44;
    private static final SecureRandom random = new SecureRandom();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("========================================");
        System.out.println("      API Key 生成器");
        System.out.println("========================================");

        while (true) {
            System.out.println("\n请选择操作：");
            System.out.println("1. 生成新的 API Key");
            System.out.println("2. 列出所有 API Key");
            System.out.println("3. 删除 API Key");
            System.out.println("4. 验证 API Key");
            System.out.println("0. 退出");
            System.out.print("\n请输入选项: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    generateApiKey();
                    break;
                case "2":
                    listApiKeys();
                    break;
                case "3":
                    deleteApiKey(scanner);
                    break;
                case "4":
                    verifyApiKey(scanner);
                    break;
                case "0":
                    System.out.println("退出！");
                    return;
                default:
                    System.out.println("无效选项，请重新输入。");
            }
        }
    }

    /**
     * 生成新的 API Key
     */
    private static void generateApiKey() {
        try {
            List<String> apiKeys = loadApiKeys();

            // 生成新的 API Key
            String newKey = KEY_PREFIX + generateRandomString(KEY_LENGTH);

            // 检查是否已存在
            if (apiKeys.contains(newKey)) {
                System.out.println("警告: 生成的 Key 已存在，正在重新生成...");
                generateApiKey();
                return;
            }

            // 添加新 Key
            apiKeys.add(newKey);

            // 保存到文件
            saveApiKeys(apiKeys);

            System.out.println("✅ 新 API Key 生成成功！");
            System.out.println("Key: " + newKey);
            System.out.println("\n请妥善保管此 Key，客户端将使用此 Key 进行身份验证。");

        } catch (IOException e) {
            System.err.println("❌ 生成 API Key 失败: " + e.getMessage());
        }
    }

    /**
     * 列出所有 API Key
     */
    private static void listApiKeys() {
        try {
            List<String> apiKeys = loadApiKeys();

            System.out.println("\n========================================");
            System.out.println("  当前有效的 API Key 列表");
            System.out.println("========================================");

            if (apiKeys.isEmpty()) {
                System.out.println("暂无 API Key");
            } else {
                for (int i = 0; i < apiKeys.size(); i++) {
                    System.out.println((i + 1) + ". " + apiKeys.get(i));
                }
            }

            System.out.println("========================================");
            System.out.println("共 " + apiKeys.size() + " 个 API Key");

        } catch (IOException e) {
            System.err.println("❌ 读取 API Key 列表失败: " + e.getMessage());
        }
    }

    /**
     * 删除 API Key
     */
    private static void deleteApiKey(Scanner scanner) {
        try {
            List<String> apiKeys = loadApiKeys();

            if (apiKeys.isEmpty()) {
                System.out.println("暂无 API Key 可删除");
                return;
            }

            System.out.println("\n当前 API Key 列表:");
            for (int i = 0; i < apiKeys.size(); i++) {
                System.out.println((i + 1) + ". " + apiKeys.get(i));
            }

            System.out.print("\n请输入要删除的 Key (或输入序号): ");
            String input = scanner.nextLine();

            String keyToDelete = null;
            try {
                int index = Integer.parseInt(input) - 1;
                if (index >= 0 && index < apiKeys.size()) {
                    keyToDelete = apiKeys.get(index);
                }
            } catch (NumberFormatException e) {
                keyToDelete = input;
            }

            if (keyToDelete != null && apiKeys.contains(keyToDelete)) {
                apiKeys.remove(keyToDelete);
                saveApiKeys(apiKeys);
                System.out.println("✅ API Key 删除成功: " + keyToDelete);
            } else {
                System.out.println("❌ 未找到指定的 API Key");
            }

        } catch (IOException e) {
            System.err.println("❌ 删除 API Key 失败: " + e.getMessage());
        }
    }

    /**
     * 验证 API Key
     */
    private static void verifyApiKey(Scanner scanner) {
        System.out.print("\n请输入要验证的 API Key: ");
        String key = scanner.nextLine();

        try {
            List<String> apiKeys = loadApiKeys();

            if (apiKeys.contains(key)) {
                System.out.println("✅ API Key 有效！");
            } else {
                System.out.println("❌ API Key 无效或不存在");
            }

        } catch (IOException e) {
            System.err.println("❌ 验证失败: " + e.getMessage());
        }
    }

    /**
     * 加载 API Key 列表
     */
    private static List<String> loadApiKeys() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        File file = new File(CLIENT_KEYS_FILE);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        KeysWrapper wrapper = mapper.readValue(file, KeysWrapper.class);
        return wrapper.getApiKeys() != null ? wrapper.getApiKeys() : new ArrayList<>();
    }

    /**
     * 保存 API Key 列表
     */
    private static void saveApiKeys(List<String> apiKeys) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        KeysWrapper wrapper = new KeysWrapper();
        wrapper.setApiKeys(apiKeys);

        File file = new File(CLIENT_KEYS_FILE);
        mapper.writeValue(file, wrapper);
    }

    /**
     * 生成随机 Base64 字符串
     */
    private static String generateRandomString(int length) {
        byte[] randomBytes = new byte[32];
        random.nextBytes(randomBytes);
        return Base64.getEncoder().encodeToString(randomBytes).substring(0, length);
    }

    /**
     * KeysWrapper 内部类
     */
    static class KeysWrapper {
        private List<String> apiKeys;

        public List<String> getApiKeys() {
            return apiKeys;
        }

        public void setApiKeys(List<String> apiKeys) {
            this.apiKeys = apiKeys;
        }
    }
}
