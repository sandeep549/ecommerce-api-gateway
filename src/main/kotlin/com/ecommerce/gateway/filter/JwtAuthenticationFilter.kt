package com.ecommerce.gateway.filter

import org.slf4j.LoggerFactory
import org.springframework.cloud.gateway.filter.GatewayFilterChain
import org.springframework.cloud.gateway.filter.GlobalFilter
import org.springframework.core.Ordered
import org.springframework.security.core.context.ReactiveSecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono

// JWT validation is handled by Spring Security (SecurityConfig.oauth2ResourceServer).
// This filter runs after validation and forwards the authenticated user ID to downstream services.
@Component
class JwtAuthenticationFilter : GlobalFilter, Ordered {

    private val logger = LoggerFactory.getLogger(javaClass)

    override fun getOrder(): Int = -1 // run early, after Spring Security

    override fun filter(exchange: ServerWebExchange, chain: GatewayFilterChain): Mono<Void> {
        return ReactiveSecurityContextHolder.getContext()
            .map { ctx -> ctx.authentication?.name ?: "" }
            .defaultIfEmpty("")
            .flatMap { userId ->
                if (userId.isNotEmpty()) {
                    logger.debug("Forwarding userId={} to downstream", userId)
                    val mutated = exchange.request.mutate().header("X-User-Id", userId).build()
                    chain.filter(exchange.mutate().request(mutated).build())
                } else {
                    chain.filter(exchange)
                }
            }
    }
}
