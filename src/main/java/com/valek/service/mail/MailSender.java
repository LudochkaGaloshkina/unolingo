package com.valek.service.mail;

public interface MailSender {

    void sendEmail(String recipient, String subject, String text);
}
