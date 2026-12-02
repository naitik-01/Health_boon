package com.dietcare.service;

import java.util.List;
import java.util.Objects;

public record DietComparison(
        DietField breakfast,
        DietField lunch,
        DietField dinner,
        DietField snacks,
        DietField restrictions,
        DietField notes
) {
    public record DietField(String previousValue, String currentValue, boolean changed) {
        public static DietField of(String previousValue, String currentValue) {
            String prev = previousValue == null ? "" : previousValue;
            String curr = currentValue == null ? "" : currentValue;
            return new DietField(prev, curr, !Objects.equals(prev.trim(), curr.trim()));
        }
    }

    public static DietComparison compare(com.dietcare.domain.DietPlan previous, com.dietcare.domain.DietPlan current) {
        if (previous == null) {
            return new DietComparison(
                    DietField.of("", current.getBreakfast()),
                    DietField.of("", current.getLunch()),
                    DietField.of("", current.getDinner()),
                    DietField.of("", current.getSnacks()),
                    DietField.of("", current.getRestrictions()),
                    DietField.of("", current.getNotes())
            );
        }
        return new DietComparison(
                DietField.of(previous.getBreakfast(), current.getBreakfast()),
                DietField.of(previous.getLunch(), current.getLunch()),
                DietField.of(previous.getDinner(), current.getDinner()),
                DietField.of(previous.getSnacks(), current.getSnacks()),
                DietField.of(previous.getRestrictions(), current.getRestrictions()),
                DietField.of(previous.getNotes(), current.getNotes())
        );
    }

    public List<DietField> changedFields() {
        return List.of(breakfast, lunch, dinner, snacks, restrictions, notes).stream()
                .filter(DietField::changed)
                .toList();
    }
}
