package com.xiaojukeji.know.streaming.km.common.jmx;

import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.rmi.server.RMIClientSocketFactory;

/** RMI socket factory with bounded connect and read timeouts. */
public class TimeoutRMIClientSocketFactory implements RMIClientSocketFactory, Serializable {
    private static final long serialVersionUID = 1L;

    private final int timeoutMs;
    private final boolean ssl;

    public TimeoutRMIClientSocketFactory(int timeoutMs, boolean ssl) {
        this.timeoutMs = timeoutMs;
        this.ssl = ssl;
    }

    @Override
    public Socket createSocket(String host, int port) throws IOException {
        Socket socket = ssl ? ((SSLSocketFactory) SSLSocketFactory.getDefault()).createSocket() : new Socket();
        socket.connect(new InetSocketAddress(host, port), timeoutMs);
        socket.setSoTimeout(timeoutMs);
        return socket;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof TimeoutRMIClientSocketFactory)) {
            return false;
        }
        TimeoutRMIClientSocketFactory that = (TimeoutRMIClientSocketFactory) other;
        return timeoutMs == that.timeoutMs && ssl == that.ssl;
    }

    @Override
    public int hashCode() {
        return 31 * timeoutMs + (ssl ? 1 : 0);
    }
}
