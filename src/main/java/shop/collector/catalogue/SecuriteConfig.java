package shop.collector.catalogue;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import shop.collector.catalogue.securite.SecuriteCollector;

/** Règles d'accès du service catalogue. Toute route non listée ici est refusée. */
@Configuration
public class SecuriteConfig {

    @Bean
    SecurityFilterChain filtreSecurite(HttpSecurity http) throws Exception {
        // US6 : le catalogue se consulte sans jeton, en lecture seule.
        return SecuriteCollector.construire(http, regles -> regles
            .requestMatchers(HttpMethod.GET, "/api/catalogue/**").permitAll());
    }
}
