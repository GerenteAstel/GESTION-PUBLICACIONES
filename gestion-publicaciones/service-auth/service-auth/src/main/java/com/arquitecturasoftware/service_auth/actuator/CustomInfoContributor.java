package com.arquitecturasoftware.service_auth.actuator;

import com.arquitecturasoftware.service_auth.security.JwtProperties;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Component
public class CustomInfoContributor implements InfoContributor {

    private final JwtProperties jwtProperties;
    private final JdbcTemplate jdbcTemplate;
    private final ConnectionFactory rabbitConnectionFactory;
    private final DiscoveryClient discoveryClient;

    @Autowired
    public CustomInfoContributor(JwtProperties jwtProperties,
                                 JdbcTemplate jdbcTemplate,
                                 ConnectionFactory rabbitConnectionFactory,
                                 DiscoveryClient discoveryClient) {
        this.jwtProperties = jwtProperties;
        this.jdbcTemplate = jdbcTemplate;
        this.rabbitConnectionFactory = rabbitConnectionFactory;
        this.discoveryClient = discoveryClient;
    }

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail("app", Map.of(
            "name", "service-auth",
            "description", "Servicio de autenticación con JWT",
            "version", "1.0.0",
            "owner", "Javier"
        ));

        builder.withDetail("jwt", Map.of(
            "algorithm", "HS256",
            "expirationMs", jwtProperties.getExpiration(),
            "secretLength", jwtProperties.getSecret().length()
        ));

        builder.withDetail("connectivity", Map.of(
            "cockroachdb", checkCockroachDb(),
            "rabbitmq", checkRabbitMq()
        ));

        builder.withDetail("eureka", Map.of(
            "registeredServices", discoveryClient.getServices(),
            "localInstance", getLocalInstanceInfo()
        ));

        builder.withDetail("uptime", getUptime());
    }

    private String checkCockroachDb() {
        try (var conn = jdbcTemplate.getDataSource().getConnection()) {
            return conn.isValid(2) ? "OK" : "INVALID";
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String checkRabbitMq() {
        try {
            rabbitConnectionFactory.createConnection().close();
            return "OK";
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private Map<String, Object> getLocalInstanceInfo() {
        List<ServiceInstance> instances = discoveryClient.getInstances("service-auth");
        if (instances.isEmpty()) {
            return Map.of("status", "NOT REGISTERED");
        }
        ServiceInstance instance = instances.get(0);
        return Map.of(
            "instanceId", instance.getInstanceId(),
            "host", instance.getHost(),
            "port", instance.getPort(),
            "uri", instance.getUri().toString()
        );
    }

    private String getUptime() {
        long startTime = ManagementFactory.getRuntimeMXBean().getStartTime();
        return Instant.ofEpochMilli(startTime).toString();
    }
}