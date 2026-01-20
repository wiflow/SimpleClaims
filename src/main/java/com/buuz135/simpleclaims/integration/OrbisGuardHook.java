package com.buuz135.simpleclaims.integration;

import java.lang.reflect.Method;

public final class OrbisGuardHook {

    private static Object hookInstance;
    private static Method canClaimMethod;
    private static Method getDenialMessageMethod;
    private static boolean initialized;
    private static boolean available;

    private OrbisGuardHook() {
    }

    private static void init() {
        if (initialized) return;
        initialized = true;

        hookInstance = System.getProperties().get("orbisguard.claim.hook");
        if (hookInstance == null) {
            available = false;
            return;
        }

        try {
            canClaimMethod = hookInstance.getClass().getMethod("canClaim", String.class, int.class, int.class);
            getDenialMessageMethod = hookInstance.getClass().getMethod("getDenialMessage");
            available = true;
        } catch (Exception e) {
            available = false;
        }
    }

    public static boolean isAvailable() {
        init();
        return available;
    }

    public static boolean canClaim(String worldName, int chunkX, int chunkZ) {
        init();
        if (!available) return true;

        try {
            return (Boolean) canClaimMethod.invoke(hookInstance, worldName, chunkX, chunkZ);
        } catch (Exception e) {
            return true;
        }
    }

    public static boolean isProtected(String worldName, int chunkX, int chunkZ) {
        return !canClaim(worldName, chunkX, chunkZ);
    }

    public static String getDenialMessage() {
        init();
        if (!available) return "This area is protected.";

        try {
            return (String) getDenialMessageMethod.invoke(hookInstance);
        } catch (Exception e) {
            return "This area is protected.";
        }
    }

    public static void reset() {
        initialized = false;
        available = false;
        hookInstance = null;
        canClaimMethod = null;
        getDenialMessageMethod = null;
    }
}
