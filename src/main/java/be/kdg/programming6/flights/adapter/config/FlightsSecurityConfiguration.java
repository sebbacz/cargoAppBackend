package be.kdg.programming6.flights.adapter.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class FlightsSecurityConfiguration {

    private static final String FLIGHT_PLANNER = "flight_planner";
    private static final String LOAD_PLANNER = "load_planner";
    private static final String ADMIN = "admin";

    @Bean
    @Order(2)
    SecurityFilterChain flightsSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher("/api/flights/**", "/api/admin/flight-policy/**", "/api/admin/flight-overview/**")
                .authorizeHttpRequests(requests -> requests
                        // only the admin reads and changes the flight policy and rebuilds the flight overview
                        .requestMatchers("/api/admin/flight-policy/**", "/api/admin/flight-overview/**").hasRole(ADMIN)
                        // everyone in operations may look at flights, delays and actual times are flight planning
                        .requestMatchers(HttpMethod.GET, "/api/flights/**").hasAnyRole(FLIGHT_PLANNER, LOAD_PLANNER, ADMIN)
                        .anyRequest().hasRole(FLIGHT_PLANNER))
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
