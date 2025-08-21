package com.example.AWS_Pipelinas;

import org.springframework.boot.test.context.SpringBootTest;

import com.example.AWS_Pipelinas.Service.EmailReaderService;

@SpringBootTest
public class TestEmailReader {
    public static void main(String[] args) {
        // Aqui você coloca direto só pra testar
        String host = "imap.gmail.com"; 
        String user = "kaikinattansg@gmail.com";
        String password = ""; //Coloque a sua senha, tirei a minha por segurança

        EmailReaderService service = new EmailReaderService(host, user, password);

        try {
            var emails = service.fetchUnreadEmails();
            System.out.println("Emails não lidos: " + emails.size());

            for (var email : emails) {
                System.out.println("Assunto: " + email.getSubject());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

