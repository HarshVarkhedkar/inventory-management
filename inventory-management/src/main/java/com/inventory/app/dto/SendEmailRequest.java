package com.inventory.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SendEmailRequest {
    
    @JsonProperty("to")
    private String to;
    
    @JsonProperty("subject")
    private String subject;
    
    @JsonProperty("message")
    private String message;

    public SendEmailRequest() {}

    public SendEmailRequest(String to, String subject, String message) {
        this.to = to;
        this.subject = subject;
        this.message = message;
    }

    public String getTo() {
        System.out.println("📌 DEBUG DTO: getTo() returning => " + to);
        return to;
    }

    public void setTo(String to) {
        System.out.println("📌 DEBUG DTO: setTo() called with => " + to);
        this.to = to;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "SendEmailRequest{" +
                "to='" + to + '\'' +
                ", subject='" + subject + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}