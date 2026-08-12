package com.example.decoration.common;

import java.util.*;

public enum RequirementStatus {
    DRAFT, OPEN, CONFIRMED, CANCELLED;

    private static final Map<RequirementStatus, Set<RequirementStatus>> ALLOWED_TRANSITIONS;

    static {
        ALLOWED_TRANSITIONS = new EnumMap<>(RequirementStatus.class);
        ALLOWED_TRANSITIONS.put(DRAFT, EnumSet.of(OPEN));
        ALLOWED_TRANSITIONS.put(OPEN, EnumSet.of(CONFIRMED, CANCELLED));
        ALLOWED_TRANSITIONS.put(CONFIRMED, EnumSet.noneOf(RequirementStatus.class));
        ALLOWED_TRANSITIONS.put(CANCELLED, EnumSet.noneOf(RequirementStatus.class));
    }

    public static RequirementStatus fromString(String value) {
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }

    public boolean canTransitionTo(RequirementStatus target) {
        return ALLOWED_TRANSITIONS.getOrDefault(this, Collections.emptySet()).contains(target);
    }
}
