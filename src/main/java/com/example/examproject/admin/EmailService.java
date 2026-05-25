package com.example.examproject.admin;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

import java.io.File;
import java.util.Properties;

public class EmailService {

    private static final String FROM_EMAIL = "myatthitthitphuesan@gmail.com";
    private static final String APP_PASSWORD = "mggx gbyr qiqs lrxo";

    public static void sendStudentReport(String toEmail, String studentName, File pdfFile) throws Exception {

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true"); //login
        props.put("mail.smtp.starttls.enable", "true"); //security encryption
        props.put("mail.smtp.host", "smtp.gmail.com"); //Gmail Server
        props.put("mail.smtp.port", "587"); //TLS port

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, APP_PASSWORD);
            }
        });

        //message create
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(FROM_EMAIL)); //from
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail)); //to
        message.setSubject("Student Performance Report"); //subject

        //email body text
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(
                "Hello " + studentName + ",\n\n" +
                        "Please find attached your student performance report.\n\n" +
                        "Best regards,\nAdmin"
        );

        //pdf attachment
        MimeBodyPart filePart = new MimeBodyPart();
        filePart.attachFile(pdfFile);

        //email body text + attachment
        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(textPart);
        multipart.addBodyPart(filePart);

        message.setContent(multipart);

        Transport.send(message);
    }
}