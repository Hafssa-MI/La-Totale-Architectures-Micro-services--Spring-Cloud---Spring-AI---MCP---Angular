package net.hmi.ebankbot.telegram;

import jakarta.annotation.PostConstruct;
import net.hmi.ebankbot.agents.EbankAIAgent;
import net.hmi.ebankbot.credit.CreditMcpGateway;
import net.hmi.ebankbot.credit.TelegramCreditFlow;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.util.List;
import java.util.Map;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    @Value("${telegram.token}")
    private String telegramBotToken;

    @Value("${telegram.username}")
    private String telegramBotUsername;

    private final EbankAIAgent aiAgent;
    private final TelegramCreditFlow creditFlow;
    private final CreditMcpGateway mcp;

    public TelegramBot(EbankAIAgent aiAgent, TelegramCreditFlow creditFlow, CreditMcpGateway mcp) {
        this.aiAgent = aiAgent;
        this.creditFlow = creditFlow;
        this.mcp = mcp;
    }

    @PostConstruct
    public void registerTelegramBot() {
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(this);

            System.out.println("========================================");
            System.out.println("Telegram Bot registered successfully!");
            System.out.println("Bot: " + telegramBotUsername);
            System.out.println("========================================");

        } catch (TelegramApiException e) {
            throw new RuntimeException("Failed to register Telegram bot", e);
        }
    }

    @Override
    public void onUpdateReceived(Update telegramRequest) {

        // Boutons « Confirmer / Annuler » du récapitulatif de crédit
        if (telegramRequest.hasCallbackQuery()) {
            handleCallback(telegramRequest);
            return;
        }

        // Ignore updates that don't contain a message
        if (!telegramRequest.hasMessage()) {
            return;
        }

        var message = telegramRequest.getMessage();

        Long chatId = message.getChatId();

        // Get the text sent by the user
        String query = message.hasText()
                ? message.getText()
                : message.getCaption();

        // Ignore messages without text/caption
        if (query == null || query.isBlank()) {
            sendMessage(
                    chatId,
                    "Je peux traiter les messages texte pour le moment."
            );
            return;
        }

        System.out.println("========================================");
        System.out.println("TELEGRAM MESSAGE RECEIVED");
        System.out.println("Chat ID: " + chatId);
        System.out.println("Message: " + query);
        System.out.println("========================================");

        try {
            String text = query.trim();
            String lower = text.toLowerCase();

            // ----- Parcours crédit (géré par le code, pas par le LLM) -----
            if (lower.startsWith("/link")) {
                handleLink(chatId, text);
                return;
            }
            if (lower.equals("/credit")) {
                sendFlow(chatId, creditFlow.start(chatId));
                return;
            }
            if (lower.equals("/annuler")) {
                sendFlow(chatId, creditFlow.cancel(chatId));
                return;
            }
            if (lower.equals("/mesdemandes") || lower.equals("/statut")) {
                handleStatus(chatId);
                return;
            }
            if (lower.equals("/start")) {
                sendMessage(chatId, "Bienvenue sur E-Bank.\n"
                        + "• /link CODE : associer ce compte Telegram à votre identité E-Bank (code généré dans Angular)\n"
                        + "• /credit : déposer une demande de crédit\n"
                        + "• /mesdemandes : suivre le statut de vos demandes\n"
                        + "Vous pouvez aussi me poser des questions sur vos comptes.");
                return;
            }
            if (creditFlow.isActive(chatId)) {
                sendFlow(chatId, creditFlow.handleText(chatId, text));
                return;
            }

            // ----- Autres questions : agent IA existant -----
            sendTypingQuestion(chatId);
            String conversationId = "telegram-" + chatId;
            String response = aiAgent.chat(new Prompt(query), conversationId);
            sendMessage(chatId, response);

        } catch (Exception e) {

            System.err.println("Error while processing Telegram message:");
            e.printStackTrace();

            sendMessage(
                    chatId,
                    "Désolé, une erreur s'est produite lors du traitement de votre demande."
            );
        }
    }

    private void handleCallback(Update update) {
        var cb = update.getCallbackQuery();
        long chatId = cb.getMessage().getChatId();
        try {
            execute(AnswerCallbackQuery.builder().callbackQueryId(cb.getId()).build());
        } catch (TelegramApiException ignored) {
            // l'accusé de réception est facultatif
        }
        if ("credit:confirm".equals(cb.getData())) {
            sendFlow(chatId, creditFlow.confirm(chatId));
        } else if ("credit:cancel".equals(cb.getData())) {
            sendFlow(chatId, creditFlow.cancel(chatId));
        }
    }

    private void handleLink(Long chatId, String text) {
        String[] parts = text.split("\\s+");
        if (parts.length < 2) {
            sendMessage(chatId, "Utilisation : /link CODE (le code est affiché dans votre espace E-Bank, rubrique Telegram).");
            return;
        }
        try {
            String username = mcp.call("link_telegram_account",
                    Map.of("code", parts[1], "telegramChatId", chatId));
            sendMessage(chatId, "Compte associé à l'identité E-Bank « " + username + " ». Tapez /credit pour déposer une demande.");
        } catch (CreditMcpGateway.CreditToolException e) {
            sendMessage(chatId, "Association impossible : " + e.getMessage());
        } catch (Exception e) {
            sendMessage(chatId, "Le service est momentanément indisponible. Réessayez plus tard.");
        }
    }

    /** Extension : suivi des demandes via l'outil MCP list_my_credit_requests. */
    private void handleStatus(Long chatId) {
        try {
            String payload = mcp.call("list_my_credit_requests", Map.of("telegramChatId", chatId));
            if (payload.equals("EMPTY")) {
                sendMessage(chatId, "Vous n'avez aucune demande de crédit.");
                return;
            }
            StringBuilder sb = new StringBuilder("Vos demandes de crédit :\n");
            for (String line : payload.split(";")) {
                String[] f = line.split("\\|", -1);
                sb.append("\n• ").append(f[0]).append(" — ").append(statusLabel(f[1]))
                  .append(" (").append(f[2]).append(" MAD, ").append(f[3]).append(" mois)");
                if (f.length > 4 && !f[4].isBlank()) sb.append("\n  Motif : ").append(f[4]);
            }
            sendMessage(chatId, sb.toString());
        } catch (CreditMcpGateway.CreditToolException e) {
            sendMessage(chatId, e.getMessage() + "\nUtilisez /link CODE pour associer votre compte.");
        } catch (Exception e) {
            sendMessage(chatId, "Le service de crédit est momentanément indisponible. Réessayez plus tard.");
        }
    }

    private String statusLabel(String status) {
        return switch (status) {
            case "PENDING" -> "En attente";
            case "ACCEPTED" -> "Acceptée";
            case "REFUSED" -> "Refusée";
            default -> status;
        };
    }

    private void sendFlow(Long chatId, TelegramCreditFlow.Reply reply) {
        if (!reply.askConfirmation()) {
            sendMessage(chatId, reply.text());
            return;
        }
        InlineKeyboardMarkup keyboard = InlineKeyboardMarkup.builder()
                .keyboardRow(List.of(
                        InlineKeyboardButton.builder().text("✅ Confirmer").callbackData("credit:confirm").build(),
                        InlineKeyboardButton.builder().text("❌ Annuler").callbackData("credit:cancel").build()))
                .build();
        try {
            execute(SendMessage.builder().chatId(chatId.toString()).text(reply.text()).replyMarkup(keyboard).build());
        } catch (TelegramApiException e) {
            System.err.println("Could not send Telegram message: " + e.getMessage());
        }
    }

    /**
     * Displays the "typing..." status in Telegram
     */
    private void sendTypingQuestion(Long chatId) {
        try {
            SendChatAction action = new SendChatAction();
            action.setChatId(chatId.toString());
            action.setAction(ActionType.TYPING);
            execute(action);
        } catch (TelegramApiException e) {
            System.err.println("Could not send typing status: "
                    + e.getMessage());
        }
    }

    /**
     * Sends a text message to a Telegram chat
     */
    private void sendMessage(Long chatId, String text) {

        try {

            SendMessage message = new SendMessage();

            message.setChatId(chatId.toString());
            message.setText(text);

            execute(message);

        } catch (TelegramApiException e) {
            System.err.println("Could not send Telegram message: "
                    + e.getMessage());
        }
    }

    /**
     * Telegram bot username
     */
    @Override
    public String getBotUsername() {
        return telegramBotUsername;
    }

    /**
     * Telegram bot token
     */
    @Override
    public String getBotToken() {
        return telegramBotToken;
    }
}
