package be.kdg.programming6.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
class SecurityConfiguration {

    static final String FLIGHT_PLANNER = "flight_planner";
    static final String LOAD_PLANNER = "load_planner";
    static final String ADMIN = "admin";

    private static final String LOAD = "/api/flights/*/*/*/load";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(requests -> requests
                        // only the admin reads and changes the policy settings
                        .requestMatchers("/api/admin/**").hasRole(ADMIN)
                        // everyone in operations may look at the load, checking and changing it is load planning
                        .requestMatchers(HttpMethod.GET, LOAD).hasAnyRole(FLIGHT_PLANNER, LOAD_PLANNER, ADMIN)
                        .requestMatchers(LOAD + "/**").hasRole(LOAD_PLANNER)
                        // everyone in operations may look at flights, delays and actual times are flight planning
                        .requestMatchers(HttpMethod.GET, "/api/flights/**").hasAnyRole(FLIGHT_PLANNER, LOAD_PLANNER, ADMIN)
                        .requestMatchers("/api/flights/**").hasRole(FLIGHT_PLANNER)
                        // a user is a flight planner, a load planner or an admin, nobody else gets in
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
