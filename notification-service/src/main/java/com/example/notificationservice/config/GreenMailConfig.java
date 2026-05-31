package com.example.notificationservice.config;

import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnMissingBean(GreenMail.class)
public class GreenMailConfig {

    private GreenMail greenMail;

    @PostConstruct
    public void startMailServer() {
        try {
            ServerSetup setup = new ServerSetup(3025, "localhost", ServerSetup.PROTOCOL_SMTP);
            greenMail = new GreenMail(setup);
            greenMail.start();
            System.out.println("GreenMail SMTP сервер запущен на порту 3025");
        } catch (Exception e) {
            System.out.println("GreenMail уже запущен или порт занят: " + e.getMessage());
        }
    }

    @PreDestroy
    public void stopMailServer() {
        if (greenMail != null) {
            greenMail.stop();
        }
    }
}