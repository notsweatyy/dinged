package org.dimdev.riftloader;

public class RiftLoader {
    public static RiftLoader instance;
    public native <T> void addListener(Class<T> type, T listener);
}
