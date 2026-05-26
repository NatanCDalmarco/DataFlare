package com.dataflare.platform.config;

import com.dataflare.platform.observability.CorrelationIdFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfiguration {

@Bean
SecurityFilterChain securityFilterChain(
HttpSecurity http,
CorrelationIdFilter correlationIdFilter,
JwtAuthenticationFilter jwtAuthenticationFilter,
RestAuthenticationEntryPoint restAuthenticationEntryPoint,
RestAccessDeniedHandler restAccessDeniedHandler
) throws Exception {
http
.csrf(AbstractHttpConfigurer::disable)
	.cors(Customizer.withDefaults())
.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
.exceptionHandling(exceptionHandling -> exceptionHandling
.authenticationEntryPoint(restAuthenticationEntryPoint)
.accessDeniedHandler(restAccessDeniedHandler))
.authorizeHttpRequests(authorize -> authorize
	.requestMatchers(HttpMethod.OPTIONS, "/api/v1/**").permitAll()
.requestMatchers(
"/actuator/health/**",
	"/actuator/health",
"/actuator/info",
"/v3/api-docs/**",
"/swagger-ui.html",
"/swagger-ui/**",
"/api/v1/auth/login",
"/api/v1/auth/refresh"
)
.permitAll()
		.requestMatchers("/actuator/**").hasRole("ADMIN")
.requestMatchers("/api/v1/**").authenticated()
.anyRequest().permitAll())
		.addFilterBefore(correlationIdFilter, UsernamePasswordAuthenticationFilter.class)
.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
.httpBasic(Customizer.withDefaults());

return http.build();
}

@Bean
PasswordEncoder passwordEncoder() {
return new BCryptPasswordEncoder();
}

@Bean
UserDetailsService userDetailsService() {
return username -> {
throw new UsernameNotFoundException("Interactive username lookup is not used in phase 1.");
};
}
}