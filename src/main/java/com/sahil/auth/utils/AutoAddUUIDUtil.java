package com.sahil.auth.utils;

import jakarta.persistence.PrePersist;
import java.lang.reflect.Field;
import java.util.UUID;

public class AutoAddUUIDUtil {

    @PrePersist
    public void generateUUIDs(Object object) {
        for (Field field : object.getClass().getDeclaredFields()) {   // <-- changed
            if (field.isAnnotationPresent(AutoUUID.class)) {
                field.setAccessible(true);
                try {
                    if (field.get(object) == null) {
                        field.set(object, UUID.randomUUID().toString());
                    }
                } catch (IllegalAccessException exception) {
                    throw new RuntimeException(exception);
                }
            }
        }
    }
}
