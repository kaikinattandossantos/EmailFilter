package com.example.AWS_Pipelinas;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.example.AWS_Pipelinas.Service.EmailReaderService;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import java.util.List;
import java.util.Map;

public class LambdaHandler implements RequestHandler<Object, String> {

    @Override
    public String handleRequest(Object input, Context context) {
        LambdaLogger logger = context.getLogger();
        logger.log("Função Lambda de e-mail acionada!");

        // Carregar variáveis de ambiente
        String emailHost = System.getenv("EMAIL_HOST");
        String emailUser = System.getenv("EMAIL_USER");
        String emailPassword = System.getenv("EMAIL_APP_PASSWORD");

        if (emailHost == null || emailUser == null || emailPassword == null) {
            logger.log("ERRO: Variáveis de ambiente de e-mail não configuradas.");
            return "Erro de configuração.";
        }

        EmailReaderService emailService = new EmailReaderService(emailHost, emailUser, emailPassword);

        try {
            logger.log("Buscando e-mails não lidos...");
            // Processar apenas 200 e-mails
            Map<String, List<Message>> categorized = emailService.fetchAndCategorizeUnreadEmails(5);

            for (var entry : categorized.entrySet()) {
                logger.log("Categoria: " + entry.getKey() + " | Emails: " + entry.getValue().size());
                for (var email : entry.getValue()) {
                    logger.log(" - Assunto: " + email.getSubject());
                }
            }

            logger.log("Lógica de processamento de e-mail executada com sucesso.");
            return "Execução concluída! E-mails processados: " + categorized.values().stream().mapToInt(List::size).sum();

        } catch (MessagingException e) {
            logger.log("ERRO ao processar e-mails: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
