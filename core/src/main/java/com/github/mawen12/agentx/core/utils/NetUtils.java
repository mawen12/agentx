package com.github.mawen12.agentx.core.utils;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.util.Enumeration;
import java.util.Objects;

public class NetUtils {

    public static String getHostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            String host = e.getMessage();
            if (host != null) {
                int colon = host.indexOf(':');
                if (colon > 0) {
                    return host.substring(0, colon);
                }
            }
        }
        return "UnknownHost";
    }

    public static String getHostIpV4() {
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface net = networkInterfaces.nextElement();
                // exclude loopback, virtual, unstarted
                if (net.isLoopback() || net.isVirtual() || !net.isUp()) {
                    continue;
                }

                if (net.getName().startsWith("en") || net.getName().startsWith("eth")) {
                    String ip = ipaddress(net);
                    if (!StringUtils.isEmpty(ip)) {
                        return ip;
                    }
                }
            }
        } catch (Exception e) {
        }

        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
        }
        return "UnknownIP";
    }

    private static String ipaddress(NetworkInterface net) {
        Enumeration<InetAddress> inetAddresses = net.getInetAddresses();
        while (inetAddresses.hasMoreElements()) {
            InetAddress a = inetAddresses.nextElement();
            if (a instanceof Inet4Address) {
                if (!a.isMulticastAddress() && !a.isLoopbackAddress()) {
                    return a.getHostAddress();
                }
            }
        }
        return null;
    }
}
