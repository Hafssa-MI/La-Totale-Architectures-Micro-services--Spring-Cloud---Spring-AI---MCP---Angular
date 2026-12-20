package net.hmi.ebankbot.credit;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Appelle explicitement les outils MCP du credit-service. Ces appels sont déclenchés par le code
 * du bot (jamais par le LLM) : identité et confirmation sont donc garanties côté serveur du bot.
 */
@Component
public class CreditMcpGateway {
    private final List<McpSyncClient> clients;

    public CreditMcpGateway(List<McpSyncClient> clients) {
        this.clients = clients;
    }

    /** Retourne la charge utile après "OK:" ; lève une exception portant le message après "ERROR:". */
    public String call(String tool, Map<String, Object> args) {
        for (McpSyncClient client : clients) {
            boolean hasTool = client.listTools().tools().stream().anyMatch(t -> t.name().equals(tool));
            if (!hasTool) continue;
            McpSchema.CallToolResult result = client.callTool(new McpSchema.CallToolRequest(tool, args));
            String text = result.content().stream()
                    .filter(c -> c instanceof McpSchema.TextContent)
                    .map(c -> ((McpSchema.TextContent) c).text())
                    .findFirst().orElse("");
            text = text.replaceAll("^\"|\"$", "");
            if (text.startsWith("OK:")) return text.substring(3);
            throw new CreditToolException(text.startsWith("ERROR:") ? text.substring(6) : text);
        }
        throw new IllegalStateException("Outil MCP introuvable : " + tool);
    }

    public static class CreditToolException extends RuntimeException {
        public CreditToolException(String message) { super(message); }
    }
}
