package com.hulkhiretech.payment.constant;

import lombok.Getter;

/**
 * Payment type master data taken from v2__paymentdb_masterdata_dml.sql.
 * Only exposes id and name (type) via Lombok @Getter.
 */
@Getter
public enum PaymentTypeEnum {
    SALE(1, "SALE");

    private final int id;
    private final String name;

    PaymentTypeEnum(int id, String name) {
        this.id = id;
        this.name = name;
    }
    
    public static PaymentTypeEnum getByName(String name) {
        if (name == null) {
            return null;
        }

        for (PaymentTypeEnum type : values()) {
            if (name.equalsIgnoreCase(type.name)) {
                return type;
            }
        }

        return null;
    }

    public static PaymentTypeEnum getById(int id) {
        for (PaymentTypeEnum type : values()) {
            if (type.id == id) {
                return type;
            }
        }

        return null;
    }

}
