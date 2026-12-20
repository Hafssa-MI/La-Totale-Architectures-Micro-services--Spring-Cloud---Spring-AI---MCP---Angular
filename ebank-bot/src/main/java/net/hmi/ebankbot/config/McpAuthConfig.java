package net.hmi.ebankbot.config;

import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;
import net.hmi.ebankbot.credit.ServiceTokenProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Ajoute le jeton du compte de service (rôle BOT) aux appels MCP vers le credit-service (port 8059).
 * Les autres serveurs MCP (customer, ebank) ne sont pas concernés.
 */
@Configuration
public class McpAuthConfig {

    @Bean
    McpSyncHttpClientRequestCustomizer creditServiceAuth(ServiceTokenProvider tokens) {
        return (builder, method, endpoint, body, context) -> {
            if (endpoint.getPort() == 8059) {
                builder.header("Authorization", "Bearer " + tokens.token());
            }
        };
    }
}
