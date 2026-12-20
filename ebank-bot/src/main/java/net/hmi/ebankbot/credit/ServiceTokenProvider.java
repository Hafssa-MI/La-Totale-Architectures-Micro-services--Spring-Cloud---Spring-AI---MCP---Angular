package net.hmi.ebankbot.credit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Map;

/** Obtient (et met en cache) un jeton OAuth 2.0 "client credentials" du compte de service du bot. */
@Component
public class ServiceTokenProvider {
    private final RestClient rest = RestClient.create();
    private final String tokenUrl;
    private final String clientId;
    private final String clientSecret;
    private String token;
    private Instant expiresAt = Instant.EPOCH;

    public ServiceTokenProvider(
            @Value("${ebank.keycloak.token-url:http://localhost:8180/realms/ebank/protocol/openid-connect/token}") String tokenUrl,
            @Value("${ebank.keycloak.client-id:ebank-bot}") String clientId,
            @Value("${ebank.keycloak.client-secret:ebank-bot-secret}") String clientSecret) {
        this.tokenUrl = tokenUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    @SuppressWarnings("unchecked")
    public synchronized String token() {
        if (token == null || Instant.now().isAfter(expiresAt.minusSeconds(30))) {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("grant_type", "client_credentials");
            form.add("client_id", clientId);
            form.add("client_secret", clientSecret);
            Map<String, Object> body = rest.post().uri(tokenUrl)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form).retrieve().body(Map.class);
            token = (String) body.get("access_token");
            expiresAt = Instant.now().plusSeconds(((Number) body.get("expires_in")).longValue());
        }
        return token;
    }
}
