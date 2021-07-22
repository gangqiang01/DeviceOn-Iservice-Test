package org.eclipse.leshan.standalone.utils;

import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class EmailUtil {
    private static  JavaMailSenderImpl mailSender;
    private static String myMailAccount = "13720555365@163.com";
    public static boolean sendMail(String receiveMailAccount, String username, String password){

        try{
            mailSender = new JavaMailSenderImpl();
            mailSender.setHost("smtp.163.com");
            mailSender.setUsername("13720555365@163.com");
            mailSender.setPassword("YDCOOOOZCGQYUSFP");
            Properties properties = new Properties();
            properties.put("mail.smtp.auth", "true");
            properties.put("mail.smtp.starttls.enable", "true");
            properties.put("mail.smtp.tarttls.required", "true");
            mailSender.setJavaMailProperties(properties);
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage);
            messageHelper.setFrom(myMailAccount);
            messageHelper.setTo(receiveMailAccount);
            messageHelper.setSubject("WISE-PaaS/AppHub create user success!");
            String html = "<div style=\"margin-top:30px;\">\n" +
                    "            <i>Dear friend,</i>\n" +
                    "            <p style=\"margin-top:50px; font-size:20px\">Welcome to WISE-PaaS/AppHub.</p>\n" +
                    "            <p style=\"margin-top:30px;\">Congratulations on your successful registration of WISE-PaaS/AppHub. If it is not your request,please ignore this email.</p>\n" +
                    "            <p style=\"margin-top:30px;\">Please remember you username and paassword as below:</p>\n" +
                    "            <span style=\"display: inline-block; margin-top:30px; margin-left:30px\">* Username:</span>" +username+
                    "            <p style=\"margin-top:30px; margin-left:30px\"></p>\n" +
                    "            <span style=\"display: inline-block; margin-top:30px; margin-left:30px\">* Password:</span>" +password+
                    "            <p style=\"margin-top:30px; margin-bottom:50px;\">This is an automatically generated email,please do not reply.</p>\n" +
                    "            <i>Best regards,</i><br>\n" +
                    "            <i>WISE-PaaS/AppHub</i>\n" +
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
