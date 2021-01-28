package org.eclipse.leshan.standalone.utils;

import java.io.*;

public class UsbAnalyse {

    public String usbAnalyse(String vid, String pid) throws IOException {
        boolean flag = true;
        String manufacturer = vid;
        String peripheral = pid;
        File file = new File("usb.ids");
        if (file.exists()) {
            BufferedReader in = new BufferedReader(new FileReader(file));
            try {
                String line = null;
                while ((line = in.readLine()) != null) {
                    if (!flag && line.contains(pid)) {
                        peripheral = line.substring(pid.length() + 3);
                        break;
                    } else if (!(line.startsWith("\t")) && !flag) {
                        break;
                    }
                    if ((line.startsWith("#") || line.startsWith("\t")) && flag) {
                        continue;
                    } else if (flag && line.contains(vid)) {
                        manufacturer = line.substring(vid.length() + 2);
                        flag = false;
                    }
                }
                return manufacturer + ":" + peripheral;
            } catch (IOException e) {
                e.printStackTrace();
                return vid + ":" + pid;
            } finally {
                in.close();
            }
        }else{
            return vid + ":" + pid;
        }
    }
}
