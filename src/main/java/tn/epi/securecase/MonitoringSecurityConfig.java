package tn.epi.securecase;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Profile("monitoring")
public class MonitoringSecurityConfig {

    @Bean
    @Order(1)
    SecurityFilterChain metricsSecurity(
            HttpSecurity http,
            @Value("${monitoring.password}") String password) throws Exception {
        var encoder = new BCryptPasswordEncoder();
        var prometheus = User.withUsername("prometheus")
                .password(encoder.encode(password.strip()))
                .roles("METRICS")
                .build();

        var provider = new DaoAuthenticationProvider(
                new InMemoryUserDetailsManager(prometheus));
        provider.setPasswordEncoder(encoder);

        return http
                .securityMatcher("/actuator/prometheus")
                .authenticationManager(new ProviderManager(provider))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/actuator/prometheus").hasRole("METRICS")
                        .anyRequest().denyAll())
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain appSecurity(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .anyRequest().authenticated())
                .formLogin(Customizer.withDefaults())
                .httpBasic(Customizer.withDefaults())
                .build();
    }
}