package org.eclipse.leshan.standalone.utils;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ibmcUtils {

    // 启动设备类型映射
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
            "Legacy Boot"          // 0x0F
    };

    // 已知的设备标识符
    private static final String[][] KNOWN_DEVICE_PATTERNS = {
            {"55454649", "UEFI:"},            // UEFI
            {"50554546", "PUEFI:"},           // PUEFI
            {"55534220", "USB "},             // USB
            {"48617264", "Hard"},             // Hard
            {"4344202F", "CD/"},              // CD/
            {"4E455457", "NETW"},             // NETW (Network)
            {"464C4F50", "FLOP"},             // FLOP (Floppy)
            {"53482044", "S D"},              // S D (SD Card)
            {"69495343", "iISC"},             // iISC (iSCSI)
            {"4E564D65", "NVMe"},             // NVMe
            {"52414944", "RAID"}              // RAID
    };

    public static JSONArray getBootOrderList(String hexData) {
        JSONArray bootOrder = new JSONArray();

        BootOrderResult result = parseBIOSBootOrder(hexData);

        if (!result.isValid() || result.getBootDevices().isEmpty()) {
            return bootOrder;
        }

        for (BootDevice device : result.getBootDevices()) {
            JSONObject deviceObject = new JSONObject();
            // 设备代码使用十六进制格式，如 "0x00", "0x01"
            String deviceCode = String.format("0x%02X", device.getDeviceCode());
            deviceObject.put("id", deviceCode);
            deviceObject.put("name", device.getDeviceType());
            deviceObject.put("description", device.getDescription());
            bootOrder.add(deviceObject);
        }

        return bootOrder;
    }

    /**
     * 从设备代码列表生成SV格式的十六进制字符串
     * SV格式: "StartAddr:DataLen:DataBuf"
     * 根据您提供的示例，StartAddr是"0c"，DataLen是"01"，DataBuf是"04"（这是读取操作）
     * 对于写入操作，我们需要构建包含启动顺序的数据缓冲区
     *
     * @param deviceCodes 设备代码列表，格式如 ["0x00", "0x01", "0x02"]
     * @return SV格式的字符串，如 "0c:04:04000102" 表示4个字节的数据：04 00 01 02
     */
    public static String generateSVFromDeviceCodes(List<String> deviceCodes) {
        // 构建数据缓冲区
        StringBuilder dataBuf = new StringBuilder();

        // 根据示例，第一个字节可能是命令码（04表示读取，但写入可能是其他值）
        // 这里假设05表示设置启动顺序的命令
        dataBuf.append("05"); // 命令码，可能需要根据实际协议调整

        // 添加设备代码
        for (String deviceCode : deviceCodes) {
            // 移除"0x"前缀，只取十六进制值
            String code = deviceCode.startsWith("0x") ?
                    deviceCode.substring(2) : deviceCode;
            // 确保是2位十六进制
            if (code.length() == 1) {
                code = "0" + code;
            }
            dataBuf.append(code);
        }

        // 添加结束符（如果有需要）
        // dataBuf.append("00"); // 如果协议需要结束符

        // 计算数据长度（字节数，不是字符串长度）
        String dataBufStr = dataBuf.toString();
        int byteCount = dataBufStr.length() / 2;
        String dataLen = String.format("%02X", byteCount);

        // 构建SV字符串，StartAddr固定为0c（从示例中得来）
        return String.format("0c:%s:%s", dataLen, dataBufStr);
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
            // 1. 解析头部信息
            parseHeader(hexData, result);

            // 2. 提取所有启动设备
            extractBootDevices(hexData, result);

            // 3. 如果没有找到设备，尝试其他解析方法
            if (result.getBootDevices().isEmpty()) {
                extractDevicesByPattern(hexData, result);
            }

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
                String headerDetails = String.format(
                        "Bytes 0-1: 0x%s (Signature)\n" +
                                "Bytes 2-3: 0x%s (Version/Flags)\n" +
                                "Bytes 4-7: 0x%s (Data Length: %d bytes)",
                        hexData.substring(0, 4),
                        hexData.substring(4, 8),
                        hexData.substring(8, 16),
                        Integer.parseInt(hexData.substring(8, 16), 16)
                );

                result.setHeaderInfo(result.getHeaderInfo() + "\n" + headerDetails);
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

        // 方法2：查找可能的设备编码字节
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

        for (int i = 0; i < hexData.length(); i += 2) {
            if (i + 2 > hexData.length()) break;

            String byteStr = hexData.substring(i, i + 2);
            int byteValue = Integer.parseInt(byteStr, 16);

            // ASCII可打印字符或空格
            if ((byteValue >= 32 && byteValue <= 126) || byteValue == 0x20) {
                if (byteValue != 0x20 || inString) { // 允许字符串中的空格
                    currentString.append((char) byteValue);
                    inString = true;
                }
            } else if (byteValue == 0x00 && inString) {
                // 字符串结束符
                String str = currentString.toString().trim();
                if (str.length() >= 4 && isDeviceString(str)) {
                    deviceStrings.add(str);
                }
                currentString = new StringBuilder();
                inString = false;
            } else if (inString) {
                // 非可打印字符结束当前字符串
                String str = currentString.toString().trim();
                if (str.length() >= 4 && isDeviceString(str)) {
                    deviceStrings.add(str);
                }
                currentString = new StringBuilder();
                inString = false;
            }
        }

        // 处理最后一个字符串
        if (inString) {
            String str = currentString.toString().trim();
            if (str.length() >= 4 && isDeviceString(str)) {
                deviceStrings.add(str);
            }
        }

        return deviceStrings;
    }

    /**
     * 判断是否是设备字符串
     */
    private static boolean isDeviceString(String str) {
        // 检查是否包含已知的设备关键词
        String[] keywords = {
                "UEFI", "USB", "Hard", "Disk", "Drive", "CD", "DVD",
                "Network", "PXE", "Floppy", "SD", "iSCSI", "NVMe",
                "RAID", "Shell", "Boot", "EFI", "BIOS"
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
     * 解析设备字符串
     */
    private static BootDevice parseDeviceString(String deviceStr, int order) {
        String deviceType = "Unknown";
        String description = deviceStr;

        // 根据字符串内容识别设备类型
        if (deviceStr.contains("UEFI:") && deviceStr.contains("USB")) {
            deviceType = "UEFI USB";
            description = deviceStr.substring(deviceStr.indexOf("USB"));
        } else if (deviceStr.contains("PUEFI:")) {
            deviceType = "Internal EFI";
            if (deviceStr.contains("Built-in")) {
                description = deviceStr.substring(deviceStr.indexOf("Built-in"));
            }
        } else if (deviceStr.contains("USB")) {
            deviceType = "USB Device";
        } else if (deviceStr.contains("Hard") || deviceStr.contains("Disk")) {
            deviceType = "Hard Drive";
        } else if (deviceStr.contains("CD") || deviceStr.contains("DVD")) {
            deviceType = "CD/DVD";
        } else if (deviceStr.contains("Network") || deviceStr.contains("PXE")) {
            deviceType = "Network";
        } else if (deviceStr.contains("Floppy")) {
            deviceType = "Floppy Disk";
        } else if (deviceStr.contains("SD")) {
            deviceType = "SD Card";
        } else if (deviceStr.contains("iSCSI")) {
            deviceType = "iSCSI";
        } else if (deviceStr.contains("NVMe")) {
            deviceType = "NVMe SSD";
        } else if (deviceStr.contains("RAID")) {
            deviceType = "RAID Controller";
        } else if (deviceStr.contains("Shell")) {
            deviceType = "EFI Shell";
        }

        // 提取设备代码（如果有）
        int deviceCode = extractDeviceCodeFromString(deviceStr);

        return new BootDevice(order, deviceType, description,
                String.format("%02X", deviceCode), deviceCode);
    }

    /**
     * 从字符串中提取设备代码
     */
    private static int extractDeviceCodeFromString(String str) {
        // 尝试匹配常见的设备代码模式
        Pattern pattern = Pattern.compile("0x([0-9A-Fa-f]{2})");
        Matcher matcher = pattern.matcher(str);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1), 16);
        }

        // 根据设备类型返回默认代码
        if (str.contains("USB")) return 0x03;
        if (str.contains("Hard") || str.contains("Disk")) return 0x00;
        if (str.contains("CD") || str.contains("DVD")) return 0x01;
        if (str.contains("Network") || str.contains("PXE")) return 0x02;
        if (str.contains("Floppy")) return 0x04;
        if (str.contains("Shell")) return 0x07;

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

            String byteStr = hexData.substring(i, i + 2);
            int code = Integer.parseInt(byteStr, 16);

            // 有效的设备代码（非空、非分隔符）
            if (code != 0x00 && code != 0xFF && code <= 0x0F) {
                deviceCodes.add(code);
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
     * 通过模式匹配提取设备
     */
    private static void extractDevicesByPattern(String hexData, BootOrderResult result) {
        // 查找已知的设备标识符模式
        for (String[] pattern : KNOWN_DEVICE_PATTERNS) {
            String hexPattern = pattern[0];
            String deviceName = pattern[1];

            int index = hexData.indexOf(hexPattern);
            while (index >= 0) {
                // 提取从模式开始的字符串
                int endIndex = hexData.indexOf("00", index);
                if (endIndex < 0) endIndex = Math.min(index + 100, hexData.length());

                String hexSubstring = hexData.substring(index, endIndex);
                String asciiString = hexToString(hexSubstring);

                if (asciiString.length() > 3) {
                    int order = result.getBootDevices().size() + 1;
                    BootDevice device = new BootDevice(
                            order,
                            deviceName.replace(":", "").trim(),
                            asciiString,
                            hexSubstring.substring(0, Math.min(8, hexSubstring.length())),
                            0xFF
                    );
                    result.addBootDevice(device);
                }

                // 继续查找下一个匹配
                index = hexData.indexOf(hexPattern, index + 1);
            }
        }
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

//    /**
//     * 测试主函数
//     */
//    public static void main(String[] args) {
//        // 测试数据1：包含USB和EFI Shell
//        String testData1 = "FE1300400125AD0707000000F9FFFFFFFE0102FFFFFFFFFFFFFFFFFFFFFFFFFF554546493A2055534220322E3020466C617368204469736B20302E30302C2050554546493A204275696C642D696E20454649205368656C6C00FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF00FFFFFFFFFFFFFFFFFFFFFFFFFFFFFF";
//
//        // 测试数据2：包含多个设备的示例
//        String testData2 = "FE13004003010200FFFFFFFFFFFFFFFF554546493A2048444420302E302C20434F2F4456442C2055534220322E302C204E6574776F726B20504500FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF";
//
//        System.out.println("=== BIOS Boot Order Parser Demo ===\n");
//
//        // 测试数据1
//        System.out.println("Test Case 1: USB + EFI Shell");
//        System.out.println("--------------------------------------------------");
//        BootOrderResult result1 = parseBIOSBootOrder(testData1);
//        System.out.println(result1.toString());
//
//        // 显示详细信息
//        System.out.println("\nDetailed Device Information:");
//        for (BootOrderParser.BootDevice device : result1.getBootDevices()) {
//            System.out.printf("  Order: %d\n", device.getOrder());
//            System.out.printf("  Type: %s\n", device.getDeviceType());
//            System.out.printf("  Description: %s\n", device.getDescription());
//            System.out.printf("  Code: 0x%02X\n", device.getDeviceCode());
//            System.out.printf("  Raw: %s\n", device.getRawHex());
//            System.out.println();
//        }
//
//        System.out.println("\n" + "=".repeat(50) + "\n");
//
//        // 测试数据2
//        System.out.println("Test Case 2: Multiple Devices");
//        System.out.println("--------------------------------------------------");
//        BootOrderResult result2 = parseBIOSBootOrder(testData2);
//        System.out.println(result2.toString());
//
//        // 显示详细信息
//        System.out.println("\nDetailed Device Information:");
//        for (BootOrderParser.BootDevice device : result2.getBootDevices()) {
//            System.out.printf("  Order: %d\n", device.getOrder());
//            System.out.printf("  Type: %s\n", device.getDeviceType());
//            System.out.printf("  Description: %s\n", device.getDescription());
//            System.out.printf("  Code: 0x%02X\n", device.getDeviceCode());
//            System.out.printf("  Raw: %s\n", device.getRawHex());
//            System.out.println();
//        }
//
//        // 实用工具：从输入解析
//        if (args.length > 0) {
//            System.out.println("\n" + "=".repeat(50) + "\n");
//            System.out.println("Parsing input data:");
//            System.out.println("--------------------------------------------------");
//            BootOrderResult result3 = parseBIOSBootOrder(args[0]);
//            System.out.println(result3.toString());
//        }
//    }
}