package com.example.AWS_Pipelinas.Service;

import jakarta.mail.Flags;
import jakarta.mail.Folder;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.search.AndTerm;
import jakarta.mail.search.FlagTerm;
import jakarta.mail.search.ReceivedDateTerm;
import jakarta.mail.search.SearchTerm;
import jakarta.mail.search.ComparisonTerm;

import java.util.*;

public class EmailReaderService {

    private final String host;
    private final String username;
    private final String password;

    public EmailReaderService(String host, String username, String password) {
        this.host = host;
        this.username = username;
        this.password = password;
    }

    /**
     * Busca e-mails não lidos do ano de 2025 e os categoriza.
     * @param maxEmails máximo de e-mails a processar
     */
    public Map<String, List<Message>> fetchAndCategorizeUnreadEmails(int maxEmails) throws MessagingException {
        Properties properties = new Properties();
        properties.put("mail.store.protocol", "imaps");
        Session session = Session.getDefaultInstance(properties, null);
        Store store = null;
        Folder inbox = null;

        try {
            store = session.getStore("imaps");
            store.connect(this.host, this.username, this.password);

            inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);

            // 1️⃣ Filtro de e-mails não lidos
            FlagTerm unseenFlagTerm = new FlagTerm(new Flags(Flags.Flag.SEEN), false);

            // 2️⃣ Filtro de e-mails do ano de 2025
            Calendar calStart = Calendar.getInstance();
            calStart.set(2025, Calendar.JANUARY, 1, 0, 0, 0);
            Calendar calEnd = Calendar.getInstance();
            calEnd.set(2025, Calendar.DECEMBER, 31, 23, 59, 59);

            ReceivedDateTerm after2025 = new ReceivedDateTerm(ComparisonTerm.GE, calStart.getTime());
            ReceivedDateTerm before2025 = new ReceivedDateTerm(ComparisonTerm.LE, calEnd.getTime());

            SearchTerm year2025 = new AndTerm(after2025, before2025);
            SearchTerm finalFilter = new AndTerm(unseenFlagTerm, year2025);

            Message[] messages = inbox.search(finalFilter);

            // 3️⃣ Limitar ao máximo definido e inverter para pegar os mais recentes
            List<Message> messageList = Arrays.asList(messages);
            Collections.reverse(messageList);
            if (messageList.size() > maxEmails) {
                messageList = messageList.subList(0, maxEmails);
            }

            // 4️⃣ Categorizar
            Map<String, List<Message>> categorized = new HashMap<>();
            categorized.put("PROMOÇÕES", new ArrayList<>());
            categorized.put("VAGAS_DE_EMPREGO", new ArrayList<>());
            categorized.put("MENSAGENS", new ArrayList<>());
            categorized.put("RECUPERACAO_SENHA", new ArrayList<>());
            categorized.put("OUTROS", new ArrayList<>());

            for (Message email : messageList) {
                String subject = email.getSubject() != null ? email.getSubject().toLowerCase() : "";

                if (subject.contains("promo") || subject.contains("desconto") || subject.contains("oferta")) {
                    categorized.get("PROMOÇÕES").add(email);
                } else if (subject.contains("vaga") || subject.contains("emprego") || subject.contains("contratação")) {
                    categorized.get("VAGAS_DE_EMPREGO").add(email);
                } else if (subject.contains("senha") || subject.contains("recuperação")) {
                    categorized.get("RECUPERACAO_SENHA").add(email);
                } else if (!subject.isBlank()) {
                    categorized.get("MENSAGENS").add(email);
                } else {
                    categorized.get("OUTROS").add(email);
                }
            }

            return categorized;

        } finally {
            if (inbox != null && inbox.isOpen()) inbox.close(false);
            if (store != null && store.isConnected()) store.close();
        }
    }
}
