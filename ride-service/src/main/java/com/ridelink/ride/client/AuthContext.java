package com.ridelink.ride.client;

public class AuthContext {
    private static final ThreadLocal<String> TOKEN = new ThreadLocal<>();

    public static void setToken(String t) { TOKEN.set(t); }
    public static String getToken() { return TOKEN.get(); }
    public static void clear() { TOKEN.remove(); }
}