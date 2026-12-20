package net.hmi.creditservice.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/actuator/health/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                // Serveur MCP : réservé au compte de service du chatbot
                .requestMatchers("/mcp", "/mcp/**").hasRole("BOT")
                // Client
                .requestMatchers("/credits/mine", "/credits/telegram/link-code").hasRole("CLIENT")
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/credits").hasRole("CLIENT")
                // Conseiller
                .requestMatchers("/credits/stats").hasRole("ADVISOR")
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/credits").hasRole("ADVISOR")
                .requestMatchers("/credits/*/decision", "/credits/*/events/**").hasRole("ADVISOR")
                // Détail : client propriétaire OU conseiller (propriété vérifiée dans le service)
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/credits/*").hasAnyRole("CLIENT", "ADVISOR")
                .anyRequest().authenticated())
            .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(jwtConverter())));
        return http.build();
    }

    /** Transforme realm_access.roles (Keycloak) en autorités ROLE_xxx. */
    static JwtAuthenticationConverter jwtConverter() {
        JwtAuthenticationConverter c = new JwtAuthenticationConverter();
        c.setJwtGrantedAuthoritiesConverter(jwt -> {
            Object realm = jwt.getClaim("realm_access");
            if (realm instanceof Map<?, ?> m && m.get("roles") instanceof Collection<?> roles) {
                return roles.stream()
                        .<GrantedAuthority>map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                        .toList();
            }
            return List.<GrantedAuthority>of();
        });
        return c;
    }
}
