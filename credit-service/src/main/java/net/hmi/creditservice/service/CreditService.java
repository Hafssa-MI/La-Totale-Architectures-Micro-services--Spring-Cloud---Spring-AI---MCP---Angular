package net.hmi.creditservice.service;

import net.hmi.creditservice.dto.StatsView;
import net.hmi.creditservice.entities.*;
import net.hmi.creditservice.events.CreditEvent;
import net.hmi.creditservice.events.CreditEventPublisher;
import net.hmi.creditservice.repository.CreditRequestRepository;
import net.hmi.creditservice.repository.LinkCodeRepository;
import net.hmi.creditservice.repository.TelegramLinkRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CreditService {
    private static final Instant MIN = Instant.parse("1970-01-01T00:00:00Z");
    private static final Instant MAX = Instant.parse("2999-12-31T23:59:59Z");
    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final CreditRequestRepository requests;
    private final TelegramLinkRepository links;
    private final LinkCodeRepository codes;
    private final ApplicationEventPublisher events;
    private final CreditEventPublisher publisher;
    private final SecureRandom random = new SecureRandom();

    public CreditService(CreditRequestRepository requests, TelegramLinkRepository links,
                         LinkCodeRepository codes, ApplicationEventPublisher events,
                         CreditEventPublisher publisher) {
        this.requests = requests;
        this.links = links;
        this.codes = codes;
        this.events = events;
        this.publisher = publisher;
    }

    // ---------- Dépôt (commun aux deux canaux) ----------

    @Transactional
    public CreditRequest submit(String customerSub, String username, BigDecimal amount,
                                int durationMonths, Channel channel) {
        CreditRequest r = new CreditRequest();
        r.setReference("CR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        r.setCustomerSub(customerSub);
        r.setCustomerUsername(username);
        r.setAmount(amount);
        r.setDurationMonths(durationMonths);
        r.setChannel(channel);
        r.setStatus(CreditStatus.PENDING);
        r.setCreatedAt(Instant.now());
        r.setCreatedEventId(UUID.randomUUID().toString());
        requests.save(r);
        // publié par CreditEventPublisher APRES le commit
        events.publishEvent(createdEvent(r));
        return r;
    }

    // ---------- Consultation ----------

    public List<CreditRequest> mine(String customerSub) {
        return requests.findByCustomerSubOrderByCreatedAtDesc(customerSub);
    }

    /** Un client ne voit que ses demandes ; le conseiller voit tout. */
    public CreditRequest getForUser(String reference, String sub, boolean advisor) {
        CreditRequest r = find(reference);
        if (!advisor && !r.getCustomerSub().equals(sub)) {
            throw new AccessDeniedException("Cette demande ne vous appartient pas");
        }
        return r;
    }

    public List<CreditRequest> all(Instant from, Instant to, CreditStatus status) {
        List<CreditRequest> list = requests.findByCreatedAtBetweenOrderByCreatedAtDesc(
                from == null ? MIN : from, to == null ? MAX : to);
        return status == null ? list : list.stream().filter(r -> r.getStatus() == status).toList();
    }

    public StatsView stats(Instant from, Instant to) {
        List<CreditRequest> list = all(from, to, null);
        long pending = list.stream().filter(r -> r.getStatus() == CreditStatus.PENDING).count();
        long accepted = list.stream().filter(r -> r.getStatus() == CreditStatus.ACCEPTED).count();
        long refused = list.stream().filter(r -> r.getStatus() == CreditStatus.REFUSED).count();
        Double avg = list.stream().filter(r -> r.getDecidedAt() != null)
                .mapToLong(r -> Duration.between(r.getCreatedAt(), r.getDecidedAt()).toSeconds())
                .average().stream().boxed().findFirst().orElse(null);
        return new StatsView(pending, accepted, refused, avg);
    }

    // ---------- Décision du conseiller ----------

    @Transactional
    public CreditRequest decide(String reference, CreditStatus decision, String reason, String advisor) {
        if (decision == CreditStatus.PENDING) {
            throw new IllegalArgumentException("La décision doit être ACCEPTED ou REFUSED");
        }
        CreditRequest r = find(reference);
        if (r.getStatus() != CreditStatus.PENDING) {
            throw new IllegalStateException("Demande déjà traitée : la décision est conservée");
        }
        r.setStatus(decision);
        r.setDecisionReason(reason);
        r.setDecidedBy(advisor);
        r.setDecidedAt(Instant.now());
        r.setDecidedEventId(UUID.randomUUID().toString());
        requests.save(r);
        events.publishEvent(decidedEvent(r));
        return r;
    }

    /** Rejoue l'événement de décision avec le MÊME eventId (démonstration d'idempotence). */
    public void replayDecision(String reference) {
        CreditRequest r = find(reference);
        if (r.getDecidedEventId() == null) {
            throw new IllegalStateException("Aucune décision à rejouer");
        }
        publisher.publish(decidedEvent(r));
    }

    // ---------- Liaison Telegram ----------

    @Transactional
    public LinkCode newLinkCode(String sub, String username) {
        LinkCode c = new LinkCode();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) sb.append(CODE_ALPHABET.charAt(random.nextInt(CODE_ALPHABET.length())));
        c.setCode(sb.toString());
        c.setCustomerSub(sub);
        c.setCustomerUsername(username);
        c.setExpiresAt(Instant.now().plus(Duration.ofMinutes(10)));
        return codes.save(c);
    }

    @Transactional
    public TelegramLink linkTelegram(String code, long chatId) {
        LinkCode c = codes.findById(code.trim().toUpperCase())
                .orElseThrow(() -> new NotFoundException("Code inconnu"));
        if (c.isUsed() || c.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalStateException("Code expiré ou déjà utilisé");
        }
        c.setUsed(true);
        codes.save(c);
        TelegramLink l = new TelegramLink();
        l.setChatId(chatId);
        l.setCustomerSub(c.getCustomerSub());
        l.setCustomerUsername(c.getCustomerUsername());
        l.setLinkedAt(Instant.now());
        return links.save(l);
    }

    public TelegramLink linkOf(long chatId) {
        return links.findById(chatId)
                .orElseThrow(() -> new NotFoundException("Compte Telegram non associé à une identité E-Bank"));
    }

    // ---------- Utilitaires ----------

    private CreditRequest find(String reference) {
        return requests.findByReference(reference)
                .orElseThrow(() -> new NotFoundException("Demande introuvable : " + reference));
    }

    private CreditEvent createdEvent(CreditRequest r) {
        return new CreditEvent(r.getCreatedEventId(), CreditEvent.CREATED, r.getReference(),
                r.getCustomerSub(), r.getCustomerUsername(), r.getAmount(), r.getDurationMonths(),
                r.getStatus().name(), null, r.getChannel().name(), r.getCreatedAt().toString());
    }

    private CreditEvent decidedEvent(CreditRequest r) {
        return new CreditEvent(r.getDecidedEventId(), CreditEvent.DECIDED, r.getReference(),
                r.getCustomerSub(), r.getCustomerUsername(), r.getAmount(), r.getDurationMonths(),
                r.getStatus().name(), r.getDecisionReason(), r.getChannel().name(), r.getDecidedAt().toString());
    }
}
