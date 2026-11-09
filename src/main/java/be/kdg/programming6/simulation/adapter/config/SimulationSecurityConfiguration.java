package be.kdg.programming6.simulation.adapter.config;

import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

// disabled in production
@Profile("!prod")
@Configuration
class SimulationSecurityConfiguration {

    private static final String FLIGHT_PLANNER = "flight_planner";
    private static final String LOAD_PLANNER = "load_planner";
    private static final String ADMIN = "admin";

    @Bean
    @Order(3)
    SecurityFilterChain simulationSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher("/simulate/**")
                // a user is a flight planner, a load planner or an admin, nobody else gets in
                .authorizeHttpRequests(requests -> requests
                        .anyRequest().hasAnyRole(FLIGHT_PLANNER, LOAD_PLANNER, ADMIN))
                .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakAuthentication())))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                .build();
    }

    private static JwtAuthenticationConverter keycloakAuthentication() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter());
        converter.setPrincipalClaimName("preferred_username");
        return converter;
    }
}
