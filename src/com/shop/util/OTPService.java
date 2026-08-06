package com.shop.util;

import java.util.Random;
import javax.jms.*;
import org.apache.activemq.ActiveMQConnection;
import org.apache.activemq.ActiveMQConnectionFactory;

public class OTPService {
    private static final String URL = ActiveMQConnection.DEFAULT_BROKER_URL;
    private static final String QUEUE_NAME = "OTP_Queue";

    public static String generateOTP() {
        Random rand = new Random();
        int otp = 1000 + rand.nextInt(9000); 
        return String.valueOf(otp);
    }

    // UPDATED: Now accepts the Email Address too
    public static void sendOTP(String targetEmail, String otp) {
        try {
            ConnectionFactory connectionFactory = new ActiveMQConnectionFactory(URL);
            Connection connection = connectionFactory.createConnection();
            connection.start();

            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
            Destination destination = session.createQueue(QUEUE_NAME);
            MessageProducer producer = session.createProducer(destination);

            // UPDATED MESSAGE FORMAT: "email;otp"
            // We use ; as a separator so we can split it later
            String payload = targetEmail + ";" + otp;
            
            TextMessage message = session.createTextMessage(payload);

            producer.send(message);
            System.out.println("DEBUG: OTP Message sent to Queue -> " + payload);

            connection.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}