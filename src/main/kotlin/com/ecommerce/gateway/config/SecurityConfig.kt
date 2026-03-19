package com.ecommerce.gateway.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity
import org.springframework.security.config.web.server.ServerHttpSecurity
import org.springframework.security.web.server.SecurityWebFilterChain

@Configuration
@EnableWebFluxSecurity
class SecurityConfig(
    @Value("\${supabase.url}") private val supabaseUrl: String
) {

    @Bean
    fun securityWebFilterChain(http: ServerHttpSecurity): SecurityWebFilterChain =
        http
            .csrf { it.disable() }
            .authorizeExchange { auth ->
                // Auth endpoints and health check are public
                auth.pathMatchers("/auth/**", "/actuator/health", "/actuator/info").permitAll()
                // All other routes require a valid JWT
                auth.anyExchange().authenticated()
            }
            .oauth2ResourceServer { oauth2 ->
                // Delegates JWT validation to Spring Security using Supabase's JWKS endpoint.
                // This handles ES256 signature verification and token expiry automatically.
                oauth2.jwt { jwt ->
                    jwt.jwkSetUri("$supabaseUrl/auth/v1/.well-known/jwks.json")
                }
            }
            .build()
}
