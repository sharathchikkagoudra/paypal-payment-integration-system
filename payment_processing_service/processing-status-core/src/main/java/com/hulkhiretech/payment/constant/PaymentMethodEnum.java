package com.hulkhiretech.payment.constant;

import lombok.Getter;

/**
 * Payment methods as present in DB master data (v2__paymentdb_masterdata_dml.sql).
 *
 * Only exposes id and name via Lombok's @Getter as requested.
 */
@Getter
public enum PaymentMethodEnum {
    APM(1, "APM");

    private final int id;
    private final String name;

    PaymentMethodEnum(int id, String name) {
        this.id = id;
        this.name = name;
    }
    
    public static PaymentMethodEnum getByName(String name) {
        if (name == null) {
            return null;
        }

        for (PaymentMethodEnum method : values()) {
            if (name.equalsIgnoreCase(method.name)) {
                return method;
            }
        }

        return null;
    }

    public static PaymentMethodEnum getById(int id) {
        for (PaymentMethodEnum method : values()) {
            if (method.id == id) {
                return method;
            }
        }

        return null;
    }
}
