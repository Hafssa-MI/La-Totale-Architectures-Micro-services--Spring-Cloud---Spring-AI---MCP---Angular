package net.hmi.creditservice.mcp;

import net.hmi.creditservice.entities.Channel;
import net.hmi.creditservice.entities.CreditRequest;
import net.hmi.creditservice.entities.TelegramLink;
import net.hmi.creditservice.service.CreditService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Outils MCP exposés au chatbot. Endpoint /mcp réservé au rôle BOT (compte de service).
 * Les identités ne viennent JAMAIS du LLM : le chat id Telegram est fourni par le code du bot
 * et résolu ici vers l'identité E-Bank vérifiée (association faite depuis Angular).
 * Format de retour : "OK:..." ou "ERROR:...".
 */
@Component
public class CreditMcpTools {
    private final CreditService service;

    public CreditMcpTools(CreditService service) {
        this.service = service;
    }

    @McpTool(name = "link_telegram_account",
            description = "Associe un chat Telegram à l'identité E-Bank à l'aide du code généré dans Angular")
    public String linkTelegramAccount(
            @McpToolParam(description = "code d'association affiché dans Angular") String code,
            @McpToolParam(description = "identifiant du chat Telegram") long telegramChatId) {
        try {
            TelegramLink l = service.linkTelegram(code, telegramChatId);
            return "OK:" + l.getCustomerUsername();
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    @McpTool(name = "submit_credit_request",
            description = "Transmet une demande de crédit APRES confirmation explicite du client. Retourne la référence.")
    public String submitCreditRequest(
            @McpToolParam(description = "identifiant du chat Telegram du client") long telegramChatId,
            @McpToolParam(description = "montant du crédit") double amount,
            @McpToolParam(description = "durée en mois (6 à 360)") int durationMonths) {
        try {
            if (amount < 1000 || amount > 5_000_000 || durationMonths < 6 || durationMonths > 360) {
                return "ERROR:Montant (1000 à 5000000) ou durée (6 à 360 mois) invalide";
            }
            TelegramLink l = service.linkOf(telegramChatId);
            CreditRequest r = service.submit(l.getCustomerSub(), l.getCustomerUsername(),
                    BigDecimal.valueOf(amount), durationMonths, Channel.TELEGRAM);
            return "OK:" + r.getReference();
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    /** Extension : suivi des demandes depuis Telegram (uniquement celles du client lié). */
    @McpTool(name = "list_my_credit_requests",
            description = "Liste le statut des demandes de crédit du client lié à ce chat Telegram")
    public String listMyCreditRequests(
            @McpToolParam(description = "identifiant du chat Telegram du client") long telegramChatId) {
        try {
            TelegramLink l = service.linkOf(telegramChatId);
            List<CreditRequest> list = service.mine(l.getCustomerSub());
            if (list.isEmpty()) return "OK:EMPTY";
            return "OK:" + list.stream()
                    .map(r -> r.getReference() + "|" + r.getStatus() + "|" + r.getAmount().toPlainString()
                            + "|" + r.getDurationMonths() + "|" + (r.getDecisionReason() == null ? "" : r.getDecisionReason()))
                    .collect(Collectors.joining(";"));
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }
}
