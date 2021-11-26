package org.eclipse.leshan.standalone.utils;

import com.advantech.mdm.dbmger.bean.SystemConfigBean;
import com.advantech.mdm.dbmger.entity.SystemConfig;
import com.advantech.mdm.dbmger.intf.ISystemConfigBean;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;

import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.List;
import java.util.Properties;

public class EmailUtil {
    private static  JavaMailSenderImpl mailSender;

    public static boolean sendMail(String receiveMailAccount, String username, String password){

        try{
            String emailHost = "smtp.163.com";
            String emailUser = "13720555365@163.com";
            String emailPassword = "YDCOOOOZCGQYUSFP";

            ISystemConfigBean systemConfigBean = new SystemConfigBean();
            List<SystemConfig> systemConfigs = systemConfigBean.getAll();
            if(systemConfigs.size() > 0){
                SystemConfig serverEmail = systemConfigs.get(0);
                emailHost = serverEmail.getCemailserver();
                emailUser = serverEmail.getUsername();
                emailPassword = serverEmail.getPassword();
            }
//            System.out.println("host:"+emailHost+"#emailUser:"+emailUser+"#emailPassword:"+emailPassword);
            mailSender = new JavaMailSenderImpl();
            mailSender.setHost(emailHost);
            mailSender.setUsername(emailUser);
            mailSender.setPassword(emailPassword);
            Properties properties = new Properties();
            properties.put("mail.smtp.auth", "true");
            properties.put("mail.smtp.starttls.enable", "true");
            properties.put("mail.smtp.tarttls.required", "true");
            mailSender.setJavaMailProperties(properties);
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage);
            messageHelper.setFrom(new InternetAddress(emailUser, "WISE-IoTSuite/AppHub", "UTF-8"));
            messageHelper.setTo(receiveMailAccount);
            messageHelper.setSubject("WISE-IoTSuite/AppHub create user success!");
            String html = "<div style=\"margin-top:30px;\">\n" +
                    "            <i>Dear friend,</i>\n" +
                    "            <p style=\"margin-top:50px; font-size:20px\">Welcome to WISE-IoTSuite/AppHub.</p>\n" +
                    "            <p style=\"margin-top:20px;\">Congratulations on your successful registration of WISE-IoTSuite/AppHub. If it is not your request,please ignore this email.</p>\n" +
                    "            <p style=\"margin-top:20px;\">Please remember you username and paassword as below:</p>\n" +
                    "            <p style=\"margin-top:50px; margin-left:20px\"><span style=\"font-weight:600\">*Username: </span>" +" "+ username+"</p>\n"+
                    "            <p style=\"margin-top:20px; margin-left:20px\"><span style=\"font-weight:600\">*Password: </span>" +" "+ password+ "</p>\n"+
                    "            <p style=\"margin-top:30px; margin-bottom:50px;\">This is an automatically generated email,please do not reply.</p>\n" +
                    "            <i>Best regards,</i><br>\n" +
                    "            <i>WISE-IoTSuite/AppHub</i>\n" +
                    "        </div>";
            messageHelper.setText(html, true);
            mailSender.send(messageHelper.getMimeMessage());
            return true;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }
}
