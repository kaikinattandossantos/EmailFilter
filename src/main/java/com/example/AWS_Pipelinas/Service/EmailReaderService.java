// Ajuste para o seu pacote
package com.example.AWS_Pipelinas.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import jakarta.mail.Flags;
import jakarta.mail.Folder;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.search.FlagTerm;

public class EmailReaderService {

    private final String host;
    private final String username;
    private final String password;

    // O serviço recebe as credenciais ao ser criado
    public EmailReaderService(String host, String username, String password) {
        this.host = host;
        this.username = username;
        this.password = password;
    }

    /**
     * Conecta-se à caixa de entrada e busca todos os e-mails não lidos.
     * @return Uma lista de mensagens de e-mail.
     * @throws MessagingException Se houver um problema de conexão ou autenticação.
     */
    public List<Message> fetchUnreadEmails() throws MessagingException {
        Properties properties = new Properties();
        properties.put("mail.store.protocol", "imaps");
        
        Session session = Session.getDefaultInstance(properties, null);
        Store store = null;
        Folder inbox = null;
        
        try {
            // Conecta ao provedor de e-mail (ex: Gmail)
            store = session.getStore("imaps");
            store.connect(this.host, this.username, this.password);

            // Abre a pasta da caixa de entrada (INBOX)
            inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE); // Abrimos com permissão de escrita para marcar como lido depois

            // Cria o critério de busca: e-mails que NÃO foram vistos (não lidos)
            FlagTerm unseenFlagTerm = new FlagTerm(new Flags(Flags.Flag.SEEN), false);
            // Buscar todas não lidas
            Message[] messages = inbox.search(unseenFlagTerm);

            // Limitar para o número que você quer processar
            int total = messages.length;
            int limit = Math.min(total, 5); // só as primeiras X mensagens
            System.out.println("Processando " + limit + " e-mails não lidos");

            for (int i = 0; i < limit; i++) {
                Message email = messages[i];
                System.out.println("Assunto: " + email.getSubject());
            }

            
            return Arrays.asList(messages);

        } finally {
            if (inbox != null && inbox.isOpen()) {
                inbox.close(false); // false -> não remove mensagens marcadas para deleção
            }
            if (store != null && store.isConnected()) {
                store.close();
            }
        }
    }
}