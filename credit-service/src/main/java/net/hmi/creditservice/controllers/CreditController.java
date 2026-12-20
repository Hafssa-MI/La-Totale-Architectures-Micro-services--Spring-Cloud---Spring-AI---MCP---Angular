package net.hmi.creditservice.controllers;

import jakarta.validation.Valid;
import net.hmi.creditservice.dto.*;
import net.hmi.creditservice.entities.Channel;
import net.hmi.creditservice.entities.CreditRequest;
import net.hmi.creditservice.entities.CreditStatus;
import net.hmi.creditservice.entities.LinkCode;
import net.hmi.creditservice.service.CreditService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/credits")
public class CreditController {
    private final CreditService service;

    public CreditController(CreditService service) {
        this.service = service;
    }

    // ----- Client -----

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreditView submit(@Valid @RequestBody SubmitCreditRequest body, Authentication auth) {
        Jwt jwt = (Jwt) auth.getPrincipal();
        CreditRequest r = service.submit(jwt.getSubject(), username(jwt),
                body.amount(), body.durationMonths(), Channel.ANGULAR);
        return CreditView.of(r);
    }

    @GetMapping("/mine")
    public List<CreditView> mine(Authentication auth) {
        return service.mine(((Jwt) auth.getPrincipal()).getSubject()).stream().map(CreditView::of).toList();
    }

    @PostMapping("/telegram/link-code")
    public LinkCodeView linkCode(Authentication auth) {
        Jwt jwt = (Jwt) auth.getPrincipal();
        LinkCode c = service.newLinkCode(jwt.getSubject(), username(jwt));
        return new LinkCodeView(c.getCode(), c.getExpiresAt());
    }

    // ----- Détail : propriétaire ou conseiller -----

    @GetMapping("/{reference}")
    public CreditView get(@PathVariable String reference, Authentication auth) {
        Jwt jwt = (Jwt) auth.getPrincipal();
        boolean advisor = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADVISOR"));
        return CreditView.of(service.getForUser(reference, jwt.getSubject(), advisor));
    }

    // ----- Conseiller -----

    @GetMapping
    public List<CreditView> all(@RequestParam(required = false) Instant from,
                                @RequestParam(required = false) Instant to,
                                @RequestParam(required = false) CreditStatus status) {
        return service.all(from, to, status).stream().map(CreditView::of).toList();
    }

    @GetMapping("/stats")
    public StatsView stats(@RequestParam(required = false) Instant from,
                           @RequestParam(required = false) Instant to) {
        return service.stats(from, to);
    }

    @PutMapping("/{reference}/decision")
    public CreditView decide(@PathVariable String reference, @Valid @RequestBody DecisionRequest body,
                             Authentication auth) {
        Jwt jwt = (Jwt) auth.getPrincipal();
        return CreditView.of(service.decide(reference, body.decision(), body.reason(), username(jwt)));
    }

    /** Rejoue l'événement de décision (même eventId) : sert à démontrer l'absence de doublon. */
    @PostMapping("/{reference}/events/decision/replay")
    public void replay(@PathVariable String reference) {
        service.replayDecision(reference);
    }

    private static String username(Jwt jwt) {
        String u = jwt.getClaimAsString("preferred_username");
        return u != null ? u : jwt.getSubject();
    }
}
