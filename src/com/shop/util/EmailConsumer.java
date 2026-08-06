package com.shop.util;

import java.util.Properties;
import javax.jms.*;
import javax.mail.*;
import javax.mail.internet.*;
import org.apache.activemq.ActiveMQConnection;
import org.apache.activemq.ActiveMQConnectionFactory;

public class EmailConsumer implements Runnable {
    
    // --- CONFIGURE YOUR EMAIL HERE ---
    private final String senderEmail = "YOUR_EMAIL@gmail.com"; // PUT YOUR REAL GMAIL
    private final String senderPassword = "YOUR_APP_PASSWORD"; // PUT YOUR 16-CHAR APP PASSWORD
    
    @Override
    public void run() {
        try {
            // 1. JMS (ActiveMQ) Setup
            ConnectionFactory factory = new ActiveMQConnectionFactory(ActiveMQConnection.DEFAULT_BROKER_URL);
            Connection connection = factory.createConnection();
            connection.start();

            // FIXED: Explicitly use javax.jms.Session
            javax.jms.Session jmsSession = connection.createSession(false, javax.jms.Session.AUTO_ACKNOWLEDGE);
            Destination destination = jmsSession.createQueue("OTP_Queue");
            MessageConsumer consumer = jmsSession.createConsumer(destination);

            System.out.println("Email Service Started. Waiting for OTPs...");

            while (true) {
                // FIXED: Explicitly use javax.jms.Message
                javax.jms.Message message = consumer.receive(1000);

                if (message instanceof TextMessage) {
                    TextMessage textMessage = (TextMessage) message;
                    String payload = textMessage.getText();
                    
                    String[] parts = payload.split(";");
                    
                    if(parts.length == 2) {
                        String targetEmail = parts[0];
                        String otpCode = parts[1];
                        
                        sendRealEmail(targetEmail, otpCode);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendRealEmail(String recipient, String otp) {
        System.out.println("Sending email to: " + recipient + "...");
        
        // SMTP Server Properties
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        // FIXED: Explicitly use javax.mail.Session
        javax.mail.Session mailSession = javax.mail.Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, senderPassword);
            }
        });

        try {
            // FIXED: Explicitly use javax.mail.Message and MimeMessage
            javax.mail.Message msg = new MimeMessage(mailSession);
            msg.setFrom(new InternetAddress(senderEmail, "Shop System Admin"));
            msg.setRecipients(javax.mail.Message.RecipientType.TO, InternetAddress.parse(recipient));
            msg.setSubject("Your Login OTP Code");
            msg.setText("Hello,\n\nYour One-Time Password (OTP) for login is:\n\n" 
                        + otp + "\n\nDo not share this code.\n\nRegards,\nAdmin System");

            Transport.send(msg);
            System.out.println("Email sent successfully!");
            
        } catch (MessagingException e) {
            System.err.println("Failed to send email: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
             e.printStackTrace();
        }
    }
}