package be.kdg.programming6.cargo.adapter.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class CargoSecurityConfiguration {

    // realm roles
    private static final String FLIGHT_PLANNER = "flight_planner";
    private static final String LOAD_PLANNER = "load_planner";
    private static final String ADMIN = "admin";

    // the load of one flight: number, date and departure airport
    private static final String LOAD = "/api/flights/*/*/*/load";


    // goes before flights, which also matches the load urls but would let the wrong role in
    @Bean
    @Order(1)
    SecurityFilterChain cargoSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher(LOAD + "/**", "/api/admin/cargo-policy/**")
                .authorizeHttpRequests(requests -> requests
                        // only the admin reads and changes the cargo policy
                        .requestMatchers("/api/admin/cargo-policy/**").hasRole(ADMIN)
                        // everyone in  may look at the load, checking and changing it is load planning
                        .requestMatchers(HttpMethod.GET, LOAD).hasAnyRole(FLIGHT_PLANNER, LOAD_PLANNER, ADMIN)
                        .anyRequest().hasRole(LOAD_PLANNER))
                // every request proves who it is with a keycloak token
                .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakAuthentication())))
                // no sessions or cookies, so no csrf protection is needed
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                .build();
    }

    // reads the operations roles from the token and names the user by their keycloak username
    private static JwtAuthenticationConverter keycloakAuthentication() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter());
        converter.setPrincipalClaimName("preferred_username");
        return converter;
    }
}
