package com.manoj.ars.util;

import java.util.Properties;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;

import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;

import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

import org.springframework.stereotype.Component;

import com.manoj.ars.entity.Reservation;
@Component
public class EmailUtil {
    public void sendEmail(String nameGenerator,String toAddress, String filePath,Reservation reservation){
        try {
            final String username = "bmkmanojkumarb@gmail.com";
            final String password = "fftubfoszgirxxpr";

            Properties props = new Properties();
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");

            props.put("mail.smtp.port", "587");

            props.put("mail.smtp.ssl.protocols", "TLSv1.2");
            Session session = Session.getInstance(props,new javax.mail.Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {

                    return new PasswordAuthentication(username,
                            password);
                }
            });

            Message message = new MimeMessage(session);

            // Set From: header field of the header.
            message.setFrom(new InternetAddress(username));

            // Set To: header field of the header.
            message.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse(toAddress));

            // Set Subject: header field
            message.setSubject(" Your Flight Booking Is Confirmed");

            // Create the message part
            BodyPart messageBodyPart = new MimeBodyPart();

            // Now set the actual message
            messageBodyPart.setText("Dear "+reservation.getPassenger().getName()
                    + ", Your Flight Ticket is confirmed.\n"
                    + "Download the electronic copy of the ticket from attachment in the mail.\n"
                    + "And carry the Ticket print out");

            // Create a multipart message
            Multipart multipart = new MimeMultipart();

            // Set text message part
            multipart.addBodyPart(messageBodyPart);

            // Part two is attachment
            messageBodyPart = new MimeBodyPart();
            String filename = filePath;          //directory in which pdf is created
            DataSource source = new FileDataSource(filename);
            messageBodyPart.setDataHandler(new DataHandler(source));
            messageBodyPart.setFileName(nameGenerator);
            multipart.addBodyPart(messageBodyPart);

            // Send the complete message parts
            message.setContent(multipart);

            Transport.send(message);
        }
        catch (MessagingException e) {
            e.printStackTrace();
        }


    }}

