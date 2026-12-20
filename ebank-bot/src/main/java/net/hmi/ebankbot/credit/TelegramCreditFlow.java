package net.hmi.ebankbot.credit;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Parcours de dépôt de crédit sur Telegram :
 *   /credit -> montant -> durée -> récapitulatif -> confirmation explicite -> outil MCP.
 * L'état n'existe qu'en mémoire : tant que le client n'a pas confirmé, rien n'est envoyé au
 * credit-service. Un échange interrompu (ou expiré après 10 min) ne crée donc aucune demande.
 */
@Component
public class TelegramCreditFlow {
    private static final Duration TTL = Duration.ofMinutes(10);

    private enum Step { ASK_AMOUNT, ASK_DURATION, CONFIRM }

    private static class Session {
        Step step = Step.ASK_AMOUNT;
        double amount;
        int months;
        Instant touched = Instant.now();
    }

    /** Réponse du flux : texte + indicateur "afficher les boutons Confirmer/Annuler". */
    public record Reply(String text, boolean askConfirmation) { }

    private final Map<Long, Session> sessions = new ConcurrentHashMap<>();
    private final CreditMcpGateway mcp;

    public TelegramCreditFlow(CreditMcpGateway mcp) {
        this.mcp = mcp;
    }

    public boolean isActive(long chatId) {
        Session s = sessions.get(chatId);
        if (s == null) return false;
        if (Duration.between(s.touched, Instant.now()).compareTo(TTL) > 0) {
            sessions.remove(chatId);
            return false;
        }
        return true;
    }

    public Reply start(long chatId) {
        sessions.put(chatId, new Session());
        return new Reply("Nouvelle demande de crédit. Quel montant souhaitez-vous emprunter (en MAD, entre 1 000 et 5 000 000) ?"
                + "\n(/annuler pour abandonner)", false);
    }

    public Reply cancel(long chatId) {
        boolean had = sessions.remove(chatId) != null;
        return new Reply(had ? "Demande annulée. Aucune demande n'a été enregistrée." : "Aucune demande en cours.", false);
    }

    public Reply handleText(long chatId, String text) {
        Session s = sessions.get(chatId);
        if (s == null) return new Reply("Aucune demande en cours. Tapez /credit pour en démarrer une.", false);
        s.touched = Instant.now();
        switch (s.step) {
            case ASK_AMOUNT -> {
                Optional<Double> amount = parseNumber(text);
                if (amount.isEmpty() || amount.get() < 1000 || amount.get() > 5_000_000) {
                    return new Reply("Montant invalide. Indiquez un nombre entre 1 000 et 5 000 000.", false);
                }
                s.amount = amount.get();
                s.step = Step.ASK_DURATION;
                return new Reply("Sur quelle durée, en mois (6 à 360) ?", false);
            }
            case ASK_DURATION -> {
                Optional<Double> months = parseNumber(text);
                if (months.isEmpty() || months.get() < 6 || months.get() > 360 || months.get() % 1 != 0) {
                    return new Reply("Durée invalide. Indiquez un nombre entier de mois entre 6 et 360.", false);
                }
                s.months = months.get().intValue();
                s.step = Step.CONFIRM;
                return new Reply(recap(s), true);
            }
            case CONFIRM -> {
                String t = text.trim().toLowerCase();
                if (t.equals("confirmer") || t.equals("oui")) return confirm(chatId);
                if (t.equals("annuler") || t.equals("non")) return cancel(chatId);
                return new Reply("Veuillez répondre « confirmer » ou « annuler » (ou utiliser les boutons).\n\n" + recap(s), true);
            }
        }
        return new Reply("Erreur inattendue.", false);
    }

    /** Appelé par le bouton « Confirmer » ou par le texte « confirmer ». */
    public Reply confirm(long chatId) {
        Session s = sessions.get(chatId);
        if (s == null || s.step != Step.CONFIRM) {
            return new Reply("Aucune demande à confirmer. Tapez /credit pour en démarrer une.", false);
        }
        try {
            String reference = mcp.call("submit_credit_request",
                    Map.of("telegramChatId", chatId, "amount", s.amount, "durationMonths", s.months));
            sessions.remove(chatId);
            return new Reply("Votre demande est enregistrée. Référence : " + reference
                    + "\nStatut : En attente. Retrouvez-la dans votre espace E-Bank.", false);
        } catch (CreditMcpGateway.CreditToolException e) {
            sessions.remove(chatId);
            return new Reply("La demande n'a pas été enregistrée : " + e.getMessage(), false);
        } catch (Exception e) {
            // Service indisponible : on garde la session pour permettre de réessayer la confirmation
            return new Reply("Le service de crédit est momentanément indisponible. Aucune demande n'a été enregistrée. "
                    + "Réessayez dans un instant en tapant « confirmer ».", true);
        }
    }

    private String recap(Session s) {
        return String.format("Récapitulatif de votre demande :%n• Montant : %,.2f MAD%n• Durée : %d mois%n%nConfirmez-vous l'envoi de cette demande ?",
                s.amount, s.months);
    }

    private Optional<Double> parseNumber(String text) {
        try {
            String clean = text.replaceAll("[\\s\\u00A0\\u202F]", "").replace(',', '.')
                    .replaceAll("(?i)mad|dh|mois", "");
            return Optional.of(Double.parseDouble(clean));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
