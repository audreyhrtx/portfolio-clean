package com.porfolio.portfolio.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

// Stocké en base sous son nom (AVAILABLE, SOLD), exposé en JSON en minuscules ("available", "sold")
public enum PaintStatus {
    AVAILABLE, SOLD;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static PaintStatus fromJson(String value) {
        return PaintStatus.valueOf(value.trim().toUpperCase());
    }
}
