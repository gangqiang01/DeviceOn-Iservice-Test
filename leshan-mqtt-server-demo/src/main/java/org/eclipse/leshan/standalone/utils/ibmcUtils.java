package org.eclipse.leshan.standalone.utils;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

import java.nio.ByteBuffer;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static ch.qos.logback.core.encoder.ByteArrayUtil.hexStringToByteArray;
import static sun.security.jgss.GSSToken.readInt;

public class ibmcUtils {

    // 启动设备类型映射 - 增加Windows Boot Manager类型
    private static final String[] DEVICE_TYPES = {
            "Hard Drive",           // 0x00
            "CD/DVD",               // 0x01
            "Network (PXE)",        // 0x02
            "USB Device",           // 0x03
            "Floppy Disk",          // 0x04
            "SD Card",              // 0x05
            "iSCSI",                // 0x06
            "UEFI Shell",           // 0x07
            "UEFI Application",     // 0x08
            "BIOS Setup",           // 0x09
            "Diagnostics",          // 0x0A
            "NVMe SSD",             // 0x0B
            "RAID Controller",      // 0x0C
            "Secure Boot",          // 0x0D
            "Recovery Partition",   // 0x0E
            "Legacy Boot",          // 0x0F
            "Windows Boot Manager"  // 0x10 - 新增
    };

    // 已知的设备标识符 - 增加Windows Boot Manager模式
    private static final String[][] KNOWN_DEVICE_PATTERNS = {
            {"57696E646F7773", "Windo"},         // Windo (Windows)
            {"55454649", "UEFI:"},               // UEFI
            {"50554546", "PUEFI:"},              // PUEFI
            {"55534220", "USB "},                // USB
            {"48617264", "Hard"},                // Hard
            {"4344202F", "CD/"},                 // CD/
            {"4E455457", "NETW"},                // NETW (Network)
            {"464C4F50", "FLOP"},                // FLOP (Floppy)
            {"53482044", "S D"},                 // S D (SD Card)
            {"69495343", "iISC"},                // iISC (iSCSI)
            {"4E564D65", "NVMe"},                // NVMe
            {"52414944", "RAID"}                 // RAID
    };

    private static final int IBMC_CMD_BOOT_ORDER = 0x01;
    private static final int IBMC_TODO_OFFSET = 0x0C;
    private static final int IBMC_CMD_OFFSET = 0x11;
    private static final int IBMC_IN_OFFSET = 0x13;

    private static final int[] IBMC_BOOT_ORDER_BASE = {
            0x20, // 第 1 启动项
            0x30, // 第 2 启动项
            0x40, // 第 3 启动项
            0x50, // 第 4 启动项
            0x60, // 第 5 启动项
            0x70  // 第 6 启动项
    };

    private static final int MAX_BOOT_ORDER = 6;

    /**
     * 用户获取启动项并按当前启动顺序输出
     * 返回：
     * [
     *   { "order": 1, "id": "0x10", "name": "Windows Boot Manager" }
     * ]
     */
    public static JSONArray getBootOrderList(String hexData) {
        JSONArray result = new JSONArray();

        if (hexData == null || hexData.length() < 64) {
            return result;
        }

        String cleanHex = hexData.replaceAll("\\s+", "").toUpperCase();
        byte[] bytes = hexStringToByteArray(cleanHex);

        // 1. 解析启动项列表（0x20，每项 32 bytes）
        List<BootOption> options = new ArrayList<>();
        int offset = 0x20;

        while (offset + 32 <= bytes.length) {
            String name = readNullTerminatedString(bytes, offset, 32);
            if (name == null || name.isEmpty()) {
                break;
            }

            int code = findDeviceCodeByName(name);
            if (code != -1) {
                options.add(new BootOption(
                        options.size() + 1,
                        code,
                        name
                ));
            }

            offset += 32;
        }

        // 2. 解析启动顺序（In[]）
        List<Integer> orderIndex = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            int inOffset = IBMC_IN_OFFSET + i;
            if (inOffset >= bytes.length) break;

            int val = bytes[inOffset] & 0xFF;
            if (val == 0xFF || val == 0x00) break;

            int base = IBMC_BOOT_ORDER_BASE[i];
            int code = val - base;

            if (code >= 0 && code < options.size()) {
                orderIndex.add(code);
            }
        }

        // 3. 如果 BIOS 已设置启动顺序，按 In[] 输出
        if (!orderIndex.isEmpty()) {
            for (int i = 0; i < orderIndex.size(); i++) {
                BootOption opt = options.get(orderIndex.get(i));
                result.add(buildJson(i + 1, opt));
            }
        }
        // 4. 否则：返回所有启动项（默认顺序）
        else {
            for (int i = 0; i < options.size(); i++) {
                result.add(buildJson(i + 1, options.get(i)));
            }
        }

        return result;
    }
    private static JSONObject buildJson(int order, BootOption opt) {
        JSONObject obj = new JSONObject();
        obj.put("order", order);
        obj.put("id", String.format("0x%02X", opt.code));
        obj.put("name", opt.name);
        return obj;
    }
    private static class BootOption {
        int index;
        int code;
        String name;

        BootOption(int index, int code, String name) {
            this.index = index;
            this.code = code;
            this.name = name;
        }
    }
    private static String readNullTerminatedString(byte[] bytes, int offset, int maxLen) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < maxLen; i++) {
            int idx = offset + i;
            if (idx >= bytes.length) break;

            int b = bytes[idx] & 0xFF;
            if (b == 0x00) break;
            if (b == 0xFF) continue;

            sb.append((char) b);
        }
        return sb.toString().trim();
    }

    private static int findDeviceCodeByName(String name) {
        String upper = name.toUpperCase();
        if (upper.contains("WINDOWS BOOT MANAGER")) return 0x10;
        if (upper.contains("HARD") || upper.contains("DISK")) return 0x00;
        if (upper.contains("CD") || upper.contains("DVD")) return 0x01;
        if (upper.contains("NETWORK") || upper.contains("PXE")) return 0x02;
        if (upper.contains("USB")) return 0x03;
        if (upper.contains("FLOPPY")) return 0x04;
        if (upper.contains("SD")) return 0x05;
        if (upper.contains("ISCSI")) return 0x06;
        if (upper.contains("SHELL")) return 0x07;
        if (upper.contains("APPLICATION")) return 0x08;
        if (upper.contains("SETUP") || upper.contains("BIOS")) return 0x09;
        if (upper.contains("DIAGNOSTICS")) return 0x0A;
        if (upper.contains("NVME")) return 0x0B;
        if (upper.contains("RAID")) return 0x0C;
        if (upper.contains("SECURE")) return 0x0D;
        if (upper.contains("RECOVERY")) return 0x0E;
        if (upper.contains("LEGACY")) return 0x0F;
        return -1;
    }

    /**
     * 从设备代码列表生成SV格式的十六进制字符串
     * 优化：支持多种命令码
     */
//    public static String generateSVFromDeviceCodes(List<String> deviceCodes) {
//        if (deviceCodes == null || deviceCodes.isEmpty()) {
//            throw new IllegalArgumentException("Device codes cannot be null or empty");
//        }
//
//        // 构建数据缓冲区
//        StringBuilder dataBuf = new StringBuilder();
//
//        // 根据示例，第一个字节可能是命令码（04表示读取，但写入可能是其他值）
//        // 这里假设05表示设置启动顺序的命令
//        dataBuf.append("05"); // 命令码，可能需要根据实际协议调整
//
//        // 添加设备代码
//        for (String deviceCode : deviceCodes) {
//            // 移除"0x"前缀，只取十六进制值
//            String code = deviceCode.startsWith("0x") ?
//                    deviceCode.substring(2) : deviceCode;
//            // 确保是2位十六进制
//            if (code.length() == 1) {
//                code = "0" + code;
//            }
//            dataBuf.append(code);
//        }
//
//        String dataBufStr = dataBuf.toString();
//        int byteCount = dataBufStr.length() / 2;
//        String dataLen = String.format("%02X", byteCount);
//
//        return String.format("0c:%s:%s", dataLen, dataBufStr);
//    }
    /**
     * Generate iBMC SMBus command to SET BIOS Boot Order
     *
     * Format:
     *   StartAddr:DataLen:DataBuf
     *
     * DataBuf layout:
     *   [ToDo(4)][Cmd][Out][In...]
     */
    public static String generateSVFromDeviceCodes(List<String> deviceCodes) {
        if (deviceCodes == null || deviceCodes.isEmpty()) {
            throw new IllegalArgumentException("Device codes cannot be null or empty");
        }
        if (deviceCodes.size() > MAX_BOOT_ORDER) {
            throw new IllegalArgumentException(
                    "Max boot order count is " + MAX_BOOT_ORDER
            );
        }

        final String START_ADDR = "0C";
        ByteBuffer buf = ByteBuffer.allocate(16);

        // 1. ToDo（4 字节，BootOrder bit = 0x04）
        buf.put((byte) 0x04); // bit2
        buf.put((byte) 0x00);
        buf.put((byte) 0x00);
        buf.put((byte) 0x00);

        // 2. Cmd
        buf.put((byte) IBMC_CMD_BOOT_ORDER);

        // 3. Out（建议写 0，BIOS 会忽略）
        buf.put((byte) deviceCodes.size());

        // 4. In（boot order）
        for (int i = 0; i < deviceCodes.size(); i++) {
            int devCode = Integer.parseInt(
                    deviceCodes.get(i).replace("0x", ""), 16
            );
            int value = IBMC_BOOT_ORDER_BASE[i] + devCode;
            buf.put((byte) value);
        }

        byte[] data = Arrays.copyOf(buf.array(), buf.position());
        String dataHex = bytesToHex(data);
        String lenHex = String.format("%02X", data.length);

        return String.format("%s:%s:%s",
                START_ADDR,
                lenHex,
                dataHex
        );
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b & 0xFF));
        }
        return sb.toString();
    }

    public static List<String> extractIdsByOrder(List<JSONObject> items) {
        if (items == null || items.isEmpty()) {
            return new ArrayList<>();  // 修正：返回空List，而不是String数组
        }

        // 创建List的副本
        List<JSONObject> sortedList = new ArrayList<>(items);

        // 使用Collections.sort()对List进行排序
        Collections.sort(sortedList, new Comparator<JSONObject>() {
            @Override
            public int compare(JSONObject o1, JSONObject o2) {
                int order1 = o1.getInt("order");
                int order2 = o2.getInt("order");
                return Integer.compare(order1, order2);
            }
        });

        // 提取id - 修正：使用add方法添加元素
        List<String> result = new ArrayList<>();
        for (int i = 0; i < sortedList.size(); i++) {
            result.add(sortedList.get(i).getString("id"));
        }

        return result;
    }

    public static class BootDevice {
        private int order;
        private String deviceType;
        private String description;
        private String rawHex;
        private int deviceCode;

        public BootDevice(int order, String deviceType, String description, String rawHex, int deviceCode) {
            this.order = order;
            this.deviceType = deviceType;
            this.description = description;
            this.rawHex = rawHex;
            this.deviceCode = deviceCode;
        }

        @Override
        public String toString() {
            return String.format("#%d: [%s] %s (0x%02X)",
                    order, deviceType, description, deviceCode);
        }

        // Getters
        public int getOrder() { return order; }
        public String getDeviceType() { return deviceType; }
        public String getDescription() { return description; }
        public String getRawHex() { return rawHex; }
        public int getDeviceCode() { return deviceCode; }
    }

    public static class BootOrderResult {
        private List<BootDevice> bootDevices = new ArrayList<>();
        private String rawData;
        private String headerInfo;
        private boolean valid = false;
        private String errorMessage;

        public BootOrderResult(String rawData) {
            this.rawData = rawData;
        }

        public void addBootDevice(BootDevice device) {
            bootDevices.add(device);
        }

        public void setHeaderInfo(String headerInfo) {
            this.headerInfo = headerInfo;
        }

        public void setValid(boolean valid) {
            this.valid = valid;
        }

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        public List<BootDevice> getBootDevices() { return bootDevices; }
        public String getRawData() { return rawData; }
        public String getHeaderInfo() { return headerInfo; }
        public boolean isValid() { return valid; }
        public String getErrorMessage() { return errorMessage; }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("=== BIOS Boot Order Analysis ===\n");
            sb.append("Status: ").append(valid ? "Valid" : "Invalid").append("\n");
            if (errorMessage != null) {
                sb.append("Error: ").append(errorMessage).append("\n");
            }
            sb.append("Total Boot Devices: ").append(bootDevices.size()).append("\n");

            if (!bootDevices.isEmpty()) {
                sb.append("\nBoot Order:\n");
                for (BootDevice device : bootDevices) {
                    sb.append(device.toString()).append("\n");
                }
            }

            if (headerInfo != null) {
                sb.append("\nHeader Info: ").append(headerInfo).append("\n");
            }

            sb.append("\nRaw Data Length: ").append(rawData.length()).append(" chars (")
                    .append(rawData.length()/2).append(" bytes)\n");

            return sb.toString();
        }
    }

    /**
     * 主解析方法
     */
    public static BootOrderResult parseBIOSBootOrder(String hexData) {
        BootOrderResult result = new BootOrderResult(hexData);

        if (hexData == null || hexData.length() < 16) {
            result.setErrorMessage("Invalid data: too short or null");
            return result;
        }

        try {
            // 1. 清理数据（移除可能的空格）
            String cleanHexData = hexData.replaceAll("\\s+", "").toUpperCase();
            if (!cleanHexData.matches("[0-9A-F]+")) {
                result.setErrorMessage("Invalid hex data format");
                return result;
            }

            // 2. 解析头部信息
            parseHeader(cleanHexData, result);

            // 3. 提取所有启动设备
            extractBootDevices(cleanHexData, result);

            result.setValid(true);

        } catch (Exception e) {
            result.setValid(false);
            result.setErrorMessage("Parse error: " + e.getMessage());
        }

        return result;
    }

    /**
     * 解析头部信息
     */
    private static void parseHeader(String hexData, BootOrderResult result) {
        if (hexData.length() >= 16) {
            String header = hexData.substring(0, 16);

            if (header.startsWith("FE13")) {
                result.setHeaderInfo("BIOS Boot Order Format (Signature: FE13)");

                // 解析头部结构
                try {
                    String dataLengthHex = hexData.substring(8, 16);
                    int dataLength = Integer.parseInt(dataLengthHex, 16);

                    String headerDetails = String.format(
                            "Signature: 0x%s\n" +
                                    "Version/Flags: 0x%s\n" +
                                    "Data Length: 0x%s (%d bytes)",
                            hexData.substring(0, 4),
                            hexData.substring(4, 8),
                            dataLengthHex,
                            dataLength
                    );

                    result.setHeaderInfo(result.getHeaderInfo() + "\n" + headerDetails);
                } catch (NumberFormatException e) {
                    result.setHeaderInfo(result.getHeaderInfo() + "\nHeader parse error");
                }
            } else if (header.startsWith("AA55")) {
                result.setHeaderInfo("Legacy BIOS Boot Order Format");
            } else {
                result.setHeaderInfo("Unknown BIOS Format");
            }
        }
    }

    /**
     * 提取启动设备
     */
    private static void extractBootDevices(String hexData, BootOrderResult result) {
        // 方法1：查找ASCII字符串描述
        List<String> deviceStrings = extractDeviceStrings(hexData);

        int deviceOrder = 1;
        for (String deviceStr : deviceStrings) {
            BootDevice device = parseDeviceString(deviceStr, deviceOrder);
            if (device != null) {
                result.addBootDevice(device);
                deviceOrder++;
            }
        }

        // 方法2：如果没有找到设备字符串，尝试解析设备编码字节
        if (result.getBootDevices().isEmpty()) {
            List<Integer> deviceCodes = extractDeviceCodes(hexData);
            for (int i = 0; i < deviceCodes.size(); i++) {
                int code = deviceCodes.get(i);
                String deviceType = getDeviceTypeByCode(code);
                BootDevice device = new BootDevice(
                        i + 1,
                        deviceType,
                        String.format("Device Code: 0x%02X", code),
                        String.format("%02X", code),
                        code
                );
                result.addBootDevice(device);
            }
        }
    }

    /**
     * 从十六进制数据中提取设备字符串
     */
    private static List<String> extractDeviceStrings(String hexData) {
        List<String> deviceStrings = new ArrayList<>();

        // 查找所有可打印ASCII字符串（长度>=4）
        StringBuilder currentString = new StringBuilder();
        boolean inString = false;
        int stringStart = 0;

        for (int i = 0; i < hexData.length(); i += 2) {
            if (i + 2 > hexData.length()) break;

            String byteStr = hexData.substring(i, i + 2);
            int byteValue;

            try {
                byteValue = Integer.parseInt(byteStr, 16);
            } catch (NumberFormatException e) {
                // 无效的十六进制，结束当前字符串
                if (inString) {
                    endString(currentString, deviceStrings, stringStart, i);
                }
                currentString = new StringBuilder();
                inString = false;
                continue;
            }

            // ASCII可打印字符或空格
            if ((byteValue >= 32 && byteValue <= 126) || byteValue == 0x20) {
                if (!inString) {
                    stringStart = i;
                }
                if (byteValue != 0x20 || inString) { // 允许字符串中的空格
                    currentString.append((char) byteValue);
                    inString = true;
                }
            } else if (byteValue == 0x00 && inString) {
                // 字符串结束符
                endString(currentString, deviceStrings, stringStart, i);
                currentString = new StringBuilder();
                inString = false;
            } else if (inString) {
                // 非可打印字符结束当前字符串
                endString(currentString, deviceStrings, stringStart, i);
                currentString = new StringBuilder();
                inString = false;
            }
        }

        // 处理最后一个字符串
        if (inString) {
            endString(currentString, deviceStrings, stringStart, hexData.length());
        }

        return deviceStrings;
    }

    private static void endString(StringBuilder currentString, List<String> deviceStrings,
                                  int start, int end) {
        String str = currentString.toString().trim();
        if (str.length() >= 4 && isDeviceString(str)) {
            deviceStrings.add(str);
        }
    }

    /**
     * 判断是否是设备字符串
     */
    private static boolean isDeviceString(String str) {
        if (str == null || str.length() < 4) {
            return false;
        }

        // 检查是否包含已知的设备关键词
        String[] keywords = {
                "UEFI", "USB", "Hard", "Disk", "Drive", "CD", "DVD", "ROM",
                "Network", "PXE", "Floppy", "SD", "iSCSI", "NVMe", "NVME",
                "RAID", "Shell", "Boot", "EFI", "BIOS", "Windows", "Windo",
                "Setup", "Recovery", "Diagnostics", "Legacy", "Secure"
        };

        String upperStr = str.toUpperCase();
        for (String keyword : keywords) {
            if (upperStr.contains(keyword.toUpperCase())) {
                return true;
            }
        }

        return false;
    }

    /**
     * 解析设备字符串 - 优化版本
     */
    private static BootDevice parseDeviceString(String deviceStr, int order) {
        if (deviceStr == null || deviceStr.trim().isEmpty()) {
            return null;
        }

        String deviceType = "Unknown";
        String description = deviceStr;
        String upperStr = deviceStr.toUpperCase();

        // 根据字符串内容识别设备类型
        if (upperStr.contains("WINDOWS BOOT MANAGER")) {
            deviceType = "Windows Boot Manager";
        } else if (upperStr.contains("UEFI:") && upperStr.contains("USB")) {
            deviceType = "USB Device";
        } else if (upperStr.contains("PUEFI:")) {
            deviceType = "Internal EFI";
            if (deviceStr.contains("Built-in")) {
                description = deviceStr.substring(deviceStr.indexOf("Built-in"));
            }
        } else if (upperStr.contains("UEFI:") && upperStr.contains("BUILT-IN") &&
                upperStr.contains("SHELL")) {
            deviceType = "UEFI Shell";
        } else if (upperStr.contains("UEFI:") && upperStr.contains("SHELL")) {
            deviceType = "UEFI Shell";
        } else if (upperStr.contains("USB")) {
            deviceType = "USB Device";
        } else if (upperStr.contains("HARD") || upperStr.contains("DISK")) {
            deviceType = "Hard Drive";
        } else if (upperStr.contains("CD") || upperStr.contains("DVD")) {
            deviceType = "CD/DVD";
        } else if (upperStr.contains("NETWORK") || upperStr.contains("PXE")) {
            deviceType = "Network (PXE)";
        } else if (upperStr.contains("FLOPPY")) {
            deviceType = "Floppy Disk";
        } else if (upperStr.contains("SD")) {
            deviceType = "SD Card";
        } else if (upperStr.contains("ISCSI")) {
            deviceType = "iSCSI";
        } else if (upperStr.contains("NVME")) {
            deviceType = "NVMe SSD";
        } else if (upperStr.contains("RAID")) {
            deviceType = "RAID Controller";
        } else if (upperStr.contains("SHELL")) {
            deviceType = "UEFI Shell";
        } else if (upperStr.contains("SETUP") || upperStr.contains("BIOS")) {
            deviceType = "BIOS Setup";
        } else if (upperStr.contains("SECURE")) {
            deviceType = "Secure Boot";
        } else if (upperStr.contains("RECOVERY")) {
            deviceType = "Recovery Partition";
        } else if (upperStr.contains("LEGACY")) {
            deviceType = "Legacy Boot";
        } else if (upperStr.contains("UEFI APPLICATION")) {
            deviceType = "UEFI Application";
        } else if (upperStr.contains("DIAGNOSTICS")) {
            deviceType = "Diagnostics";
        }

        // 提取设备代码
        int deviceCode = extractDeviceCodeFromString(deviceStr, deviceType);

        return new BootDevice(order, deviceType, description,
                String.format("%02X", deviceCode), deviceCode);
    }

    /**
     * 从字符串中提取设备代码 - 优化版本
     */
    private static int extractDeviceCodeFromString(String str, String deviceType) {
        // 1. 尝试匹配十六进制代码
        Pattern pattern = Pattern.compile("0x([0-9A-Fa-f]{2})");
        Matcher matcher = pattern.matcher(str);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1), 16);
        }

        // 2. 根据设备类型返回代码
        if ("Windows Boot Manager".equals(deviceType)) {
            return 0x10;  // Windows Boot Manager专用代码
        } else if ("Hard Drive".equals(deviceType)) {
            return 0x00;
        } else if ("CD/DVD".equals(deviceType)) {
            return 0x01;
        } else if ("Network (PXE)".equals(deviceType)) {
            return 0x02;
        } else if ("USB Device".equals(deviceType)) {
            return 0x03;
        } else if ("Floppy Disk".equals(deviceType)) {
            return 0x04;
        } else if ("SD Card".equals(deviceType)) {
            return 0x05;
        } else if ("iSCSI".equals(deviceType)) {
            return 0x06;
        } else if ("UEFI Shell".equals(deviceType)) {
            return 0x07;
        } else if ("UEFI Application".equals(deviceType)) {
            return 0x08;
        } else if ("BIOS Setup".equals(deviceType)) {
            return 0x09;
        } else if ("Diagnostics".equals(deviceType)) {
            return 0x0A;
        } else if ("NVMe SSD".equals(deviceType)) {
            return 0x0B;
        } else if ("RAID Controller".equals(deviceType)) {
            return 0x0C;
        } else if ("Secure Boot".equals(deviceType)) {
            return 0x0D;
        } else if ("Recovery Partition".equals(deviceType)) {
            return 0x0E;
        } else if ("Legacy Boot".equals(deviceType)) {
            return 0x0F;
        }

        return 0xFF; // 未知
    }

    /**
     * 提取设备编码字节
     */
    private static List<Integer> extractDeviceCodes(String hexData) {
        List<Integer> deviceCodes = new ArrayList<>();

        // 跳过头部（假设前16字节是头部）
        int start = Math.min(16, hexData.length());

        for (int i = start; i < hexData.length(); i += 2) {
            if (i + 2 > hexData.length()) break;

            try {
                String byteStr = hexData.substring(i, i + 2);
                int code = Integer.parseInt(byteStr, 16);

                // 有效的设备代码（0x00-0x10）
                if (code >= 0x00 && code <= 0x10) {
                    deviceCodes.add(code);
                }
            } catch (NumberFormatException e) {
                // 忽略格式错误
            }
        }

        return deviceCodes;
    }

    /**
     * 通过设备代码获取设备类型
     */
    private static String getDeviceTypeByCode(int code) {
        if (code >= 0 && code < DEVICE_TYPES.length) {
            return DEVICE_TYPES[code];
        }
        return String.format("Unknown Device (0x%02X)", code);
    }

    /**
     * 十六进制转字符串
     */
    private static String hexToString(String hex) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hex.length(); i += 2) {
            if (i + 2 > hex.length()) break;
            String byteStr = hex.substring(i, i + 2);
            try {
                int asciiCode = Integer.parseInt(byteStr, 16);
                if (asciiCode >= 32 && asciiCode <= 126) {
                    sb.append((char) asciiCode);
                } else if (asciiCode == 0x00) {
                    break; // 字符串结束
                } else {
                    sb.append("."); // 非可打印字符
                }
            } catch (NumberFormatException e) {
                // 忽略格式错误
            }
        }
        return sb.toString();
    }
}