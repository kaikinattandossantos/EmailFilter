package com.example.AWS_Pipelinas;

import com.example.AWS_Pipelinas.Service.EmailReaderService;
import jakarta.mail.Message;
import java.util.List;
import java.util.Map;

public class TestEmailReader {
    public static void main(String[] args) {
        // Configuração de teste
        String host = "imap.gmail.com"; 
        String user = "kaikinattansg@gmail.com";
        String password = "";

        EmailReaderService service = new EmailReaderService(host, user, password);

        try {
            // Limite de 200 emails
            Map<String, List<Message>> categorizedEmails = service.fetchAndCategorizeUnreadEmails(5);

            for (var entry : categorizedEmails.entrySet()) {
                System.out.println("Categoria: " + entry.getKey() + " | Emails: " + entry.getValue().size());
                for (var email : entry.getValue()) {
                    System.out.println(" - Assunto: " + email.getSubject());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
