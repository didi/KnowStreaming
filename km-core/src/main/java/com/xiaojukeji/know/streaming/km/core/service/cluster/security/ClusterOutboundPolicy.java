package com.xiaojukeji.know.streaming.km.core.service.cluster.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Validates every address that the cluster integration code may use for an
 * outbound connection. The policy is deliberately deny-by-default when it is
 * enabled. Internal Kafka deployments can be retained by explicitly adding
 * their host names or CIDR ranges to the application configuration.
 */
@Component
public class ClusterOutboundPolicy {
    private static final int MAX_TARGETS = 16;
    private static final int MAX_ADDRESS_LENGTH = 512;

    @Value("${security.outbound.cluster.enabled:true}")
    private boolean enabled;

    @Value("${security.outbound.cluster.allowed-hosts:}")
    private String allowedHostsValue;

    @Value("${security.outbound.cluster.allowed-cidrs:}")
    private String allowedCidrsValue;

    @Value("${security.outbound.cluster.allowed-ports:}")
    private String allowedPortsValue;

    private Set<String> allowedHosts = Collections.emptySet();
    private List<CidrRule> allowedCidrs = Collections.emptyList();
    private Set<Integer> allowedPorts = Collections.emptySet();

    public ClusterOutboundPolicy() {
    }

    public ClusterOutboundPolicy(boolean enabled, String allowedHosts, String allowedCidrs, String allowedPorts) {
        this.enabled = enabled;
        this.allowedHostsValue = allowedHosts;
        this.allowedCidrsValue = allowedCidrs;
        this.allowedPortsValue = allowedPorts;
        reload();
    }

    @PostConstruct
    public void init() {
        reload();
    }

    public void validateAddressList(String addresses, String fieldName) {
        if (!enabled || addresses == null || addresses.trim().isEmpty()) {
            return;
        }
        if (addresses.length() > MAX_ADDRESS_LENGTH) {
            throw new IllegalArgumentException(fieldName + " exceeds the maximum length");
        }

        String[] targets = addresses.split(",");
        if (targets.length == 0 || targets.length > MAX_TARGETS) {
            throw new IllegalArgumentException(fieldName + " contains too many targets");
        }
        for (String target : targets) {
            validateTarget(target, fieldName);
        }
    }

    public void validateBroker(String host, Integer port, String fieldName) {
        if (!enabled) {
            return;
        }
        if (host == null || host.trim().isEmpty() || port == null) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        validateTarget(formatHostPort(host.trim(), port), fieldName);
    }

    private void validateTarget(String target, String fieldName) {
        HostPort hostPort = parseHostPort(target);
        if (!allowedPorts.contains(hostPort.port)) {
            throw new IllegalArgumentException(fieldName + " port is not allowlisted");
        }

        boolean hostAllowed = allowedHosts.contains(hostPort.host.toLowerCase(Locale.ROOT));
        InetAddress[] addresses;
        try {
            addresses = InetAddress.getAllByName(hostPort.host);
        } catch (UnknownHostException e) {
            throw new IllegalArgumentException(fieldName + " host cannot be resolved", e);
        }
        if (addresses.length == 0) {
            throw new IllegalArgumentException(fieldName + " host cannot be resolved");
        }

        for (InetAddress address : addresses) {
            if (!hostAllowed && !matchesAny(address)) {
                throw new IllegalArgumentException(fieldName + " host is not allowlisted");
            }
        }
    }

    private boolean matchesAny(InetAddress address) {
        for (CidrRule cidr : allowedCidrs) {
            if (cidr.matches(address)) {
                return true;
            }
        }
        return false;
    }

    private HostPort parseHostPort(String rawTarget) {
        String target = rawTarget == null ? "" : rawTarget.trim();
        int slash = target.indexOf('/');
        if (slash >= 0) {
            target = target.substring(0, slash);
        }
        if (target.isEmpty()) {
            throw new IllegalArgumentException("target is empty");
        }

        String host;
        String portValue;
        if (target.startsWith("[")) {
            int close = target.indexOf(']');
            if (close <= 1 || close + 2 > target.length() || target.charAt(close + 1) != ':') {
                throw new IllegalArgumentException("target must use host:port format");
            }
            host = target.substring(1, close);
            portValue = target.substring(close + 2);
        } else {
            int colon = target.lastIndexOf(':');
            if (colon <= 0 || colon == target.length() - 1 || target.indexOf(':') != colon) {
                throw new IllegalArgumentException("target must use host:port format");
            }
            host = target.substring(0, colon);
            portValue = target.substring(colon + 1);
        }

        int port;
        try {
            port = Integer.parseInt(portValue);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("target port is invalid", e);
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("target port is invalid");
        }
        return new HostPort(host, port);
    }

    private String formatHostPort(String host, int port) {
        return host.contains(":") ? "[" + host + "]:" + port : host + ":" + port;
    }

    private void reload() {
        this.allowedHosts = parseHosts(allowedHostsValue);
        this.allowedCidrs = parseCidrs(allowedCidrsValue);
        this.allowedPorts = parsePorts(allowedPortsValue);
    }

    private Set<String> parseHosts(String value) {
        Set<String> result = new HashSet<>();
        if (value == null) {
            return result;
        }
        for (String host : value.split(",")) {
            if (!host.trim().isEmpty()) {
                result.add(host.trim().toLowerCase(Locale.ROOT));
            }
        }
        return result;
    }

    private Set<Integer> parsePorts(String value) {
        Set<Integer> result = new HashSet<>();
        if (value == null) {
            return result;
        }
        for (String portValue : value.split(",")) {
            if (portValue.trim().isEmpty()) {
                continue;
            }
            try {
                int port = Integer.parseInt(portValue.trim());
                if (port < 1 || port > 65535) {
                    throw new IllegalArgumentException("invalid allowlist port");
                }
                result.add(port);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("invalid allowlist port", e);
            }
        }
        return result;
    }

    private List<CidrRule> parseCidrs(String value) {
        List<CidrRule> result = new ArrayList<>();
        if (value == null) {
            return result;
        }
        for (String cidr : value.split(",")) {
            if (!cidr.trim().isEmpty()) {
                result.add(new CidrRule(cidr.trim()));
            }
        }
        return result;
    }

    private static class HostPort {
        private final String host;
        private final int port;

        private HostPort(String host, int port) {
            this.host = host;
            this.port = port;
        }
    }

    private static class CidrRule {
        private final byte[] network;
        private final int prefixLength;

        private CidrRule(String value) {
            String[] parts = value.split("/", -1);
            if (parts.length != 2) {
                throw new IllegalArgumentException("invalid CIDR");
            }
            try {
                this.network = InetAddress.getByName(parts[0]).getAddress();
                this.prefixLength = Integer.parseInt(parts[1]);
            } catch (Exception e) {
                throw new IllegalArgumentException("invalid CIDR", e);
            }
            if (prefixLength < 0 || prefixLength > network.length * 8) {
                throw new IllegalArgumentException("invalid CIDR prefix length");
            }
        }

        private boolean matches(InetAddress address) {
            byte[] candidate = address.getAddress();
            if (candidate.length != network.length) {
                return false;
            }
            int fullBytes = prefixLength / 8;
            int remainingBits = prefixLength % 8;
            for (int i = 0; i < fullBytes; i++) {
                if (candidate[i] != network[i]) {
                    return false;
                }
            }
            if (remainingBits == 0) {
                return true;
            }
            int mask = 0xff << (8 - remainingBits);
            return (candidate[fullBytes] & mask) == (network[fullBytes] & mask);
        }
    }
}
