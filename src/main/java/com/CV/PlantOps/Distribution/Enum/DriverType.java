package com.CV.PlantOps.Distribution.Enum;

import java.math.BigDecimal;

public enum DriverType {
    BAJA("20"),
    MEDIA("40"),
    ALTA("60");

    private final BigDecimal rate;

    DriverType(String rate) {
        this.rate = new BigDecimal(rate);
    }

    public BigDecimal getRate() {
        return rate;
    }
}
