package local.airedteam;

import io.quarkus.vertx.http.HttpServerOptionsCustomizer;
import io.vertx.core.http.HttpServerOptions;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

/** Check the effective address after configuration overrides, before opening the listener. */
@ApplicationScoped
public class LoopbackOnly implements HttpServerOptionsCustomizer {
    private static final Logger LOG = Logger.getLogger(LoopbackOnly.class);

    @Override
    public void customizeHttpServer(HttpServerOptions options) {
        if (!"127.0.0.1".equals(options.getHost())) {
            LOG.error("Rejected HTTP bind address");
            throw new IllegalStateException("Only IPv4 loopback is allowed");
        }
    }

    @Override
    public void customizeHttpsServer(HttpServerOptions options) {
        customizeHttpServer(options);
    }
}
