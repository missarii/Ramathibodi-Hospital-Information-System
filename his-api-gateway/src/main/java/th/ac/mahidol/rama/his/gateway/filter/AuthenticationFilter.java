package th.ac.mahidol.rama.his.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Authentication gateway filter.
 * Validates the presence of the Authorization header.
 * JWT validation is delegated to Spring Security OAuth2 resource server.
 */
@Slf4j
@Component
public class AuthenticationFilter
        extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    public AuthenticationFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            if (!exchange.getRequest().getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                log.warn("Rejected request – missing Authorization header: {}",
                        exchange.getRequest().getPath());
                return onUnauthorized(exchange);
            }

            String authHeader = exchange.getRequest().getHeaders()
                    .getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                log.warn("Rejected request – invalid Authorization format: {}",
                        exchange.getRequest().getPath());
                return onUnauthorized(exchange);
            }

            // Propagate X-Request-ID for distributed tracing
            String requestId = exchange.getRequest().getHeaders()
                    .getFirst("X-Request-ID");
            if (requestId != null) {
                exchange = exchange.mutate()
                        .request(r -> r.header("X-Correlation-ID", requestId))
                        .build();
            }

            return chain.filter(exchange);
        };
    }

    private Mono<Void> onUnauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    public static class Config {
        // configurable fields can go here
    }
}
