package com.example.AWS_Pipelinas;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.example.AWS_Pipelinas.Service.EmailReaderService; 

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import java.util.List;

public class LambdaHandler implements RequestHandler<Object, String> {

    @Override
    public String handleRequest(Object input, Context context) {
        LambdaLogger logger = context.getLogger();
        logger.log("Função Lambda de e-mail acionada!");

        //Carregar configurações das variáveis de ambiente do Lambda (MUITO mais seguro)
        String emailHost = System.getenv("EMAIL_HOST"); // ex: imap.gmail.com
        String emailUser = System.getenv("EMAIL_USER");
        String emailPassword = System.getenv("EMAIL_APP_PASSWORD");

        // Validação básica
        if (emailHost == null || emailUser == null || emailPassword == null) {
            logger.log("ERRO: Variáveis de ambiente de e-mail não configuradas.");
            return "Erro de configuração.";
        }

        EmailReaderService emailService = new EmailReaderService(emailHost, emailUser, emailPassword);

        try {
            logger.log("Buscando e-mails não lidos...");
            List<Message> unreadEmails = emailService.fetchUnreadEmails();
            logger.log("Encontrados " + unreadEmails.size() + " e-mails não lidos.");

            for (Message email : unreadEmails) {

                logger.log("Processando e-mail com assunto: " + email.getSubject());
            }

            logger.log("Lógica de processamento de e-mail executada com sucesso.");
            return "Execução concluída! E-mails processados: " + unreadEmails.size();

        } catch (MessagingException e) {
            logger.log("ERRO ao processar e-mails: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}