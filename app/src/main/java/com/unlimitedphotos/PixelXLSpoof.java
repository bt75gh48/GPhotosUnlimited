package com.unlimitedphotos;

import android.os.Build;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Minimal in-framework hook for spoofing a 2016 Pixel XL (marlin) inside Google Photos.
 */
public final class PixelXLSpoof {

    private static final String TAG = "GPhotosSpoof";
    private static final String PHOTOS_PACKAGE = "com.google.android.apps.photos";
    private static final String PROP_SPOOF_ENABLED = "persist.sys.unlimitedphotos.spoof";

    private static volatile boolean sIsPhotos = false;

    private PixelXLSpoof() {
    }

    /**
     * Called from ActivityThread.handleBindApplication() with the binding process name.
     */
    public static void init(String processName) {
        if (!PHOTOS_PACKAGE.equals(processName) || !isSpoofEnabled()) {
            return;
        }
        sIsPhotos = true;
        spoofBuild();
    }

    private static boolean isSpoofEnabled() {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            Method getBoolean = sp.getMethod("getBoolean", String.class, boolean.class);
            return Boolean.TRUE.equals(getBoolean.invoke(null, PROP_SPOOF_ENABLED, true));
        } catch (Throwable e) {
            return true;
        }
    }

    /**
     * Called from ApplicationPackageManager.hasSystemFeature(String, int).
     */
    public static boolean shouldSpoofFeature(String feature) {
        if (!sIsPhotos || feature == null) {
            return false;
        }
        switch (feature) {
            case "com.google.android.feature.PIXEL_EXPERIENCE":
            case "com.google.android.feature.GOOGLE_BUILD":
            case "com.google.android.feature.GOOGLE_EXPERIENCE":
            case "com.google.android.apps.photos.NEXUS_PRELOAD":
            case "com.google.android.apps.photos.PIXEL_PRELOAD":
            case "com.google.android.apps.photos.PIXEL_2016_PRELOAD":
                return true;
            default:
                return false;
        }
    }

    private static void spoofBuild() {
        // Original 2016 Pixel XL (marlin) on Android 10 (QP1A.191005.007.A3)
        setField(Build.class, "MANUFACTURER", "Google");
        setField(Build.class, "MODEL", "Pixel XL");
        setField(Build.class, "FINGERPRINT", "google/marlin/marlin:10/QP1A.191005.007.A3/5972272:user/release-keys");
        setField(Build.class, "BRAND", "google");
        setField(Build.class, "PRODUCT", "marlin");
        setField(Build.class, "DEVICE", "marlin");
        setField(Build.class, "ID", "QP1A.191005.007.A3");
        setField(Build.class, "TYPE", "user");
        setField(Build.class, "TAGS", "release-keys");
        setField(Build.class, "HARDWARE", "marlin");
        setField(Build.class, "BOARD", "marlin");
        setField(Build.class, "DISPLAY", "QP1A.191005.007.A3");

        setField(Build.VERSION.class, "RELEASE", "10");
        setField(Build.VERSION.class, "INCREMENTAL", "5972272");
        setField(Build.VERSION.class, "SDK", "29");
        setField(Build.VERSION.class, "SECURITY_PATCH", "2019-10-06");
        setField(Build.VERSION.class, "DEVICE_INITIAL_SDK_INT", 25);
    }

    private static void setField(Class<?> targetClass, String fieldName, Object value) {
        try {
            Field field = targetClass.getDeclaredField(fieldName);
            field.setAccessible(true);
            try {
                Field accessFlagsField = Field.class.getDeclaredField("accessFlags");
                accessFlagsField.setAccessible(true);
                accessFlagsField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
            } catch (Throwable ignored) {
                // Ignored if final modifier is already removed in framework Build smali
            }
            field.set(null, value);
        } catch (Throwable e) {
            Log.w(TAG, "Failed to set " + targetClass.getSimpleName() + "." + fieldName, e);
        }
    }
}
