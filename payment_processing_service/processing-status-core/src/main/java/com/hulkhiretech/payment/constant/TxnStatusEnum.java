package com.hulkhiretech.payment.constant;

import lombok.Getter;

@Getter
public enum TxnStatusEnum {

    CREATED(1, "CREATED"),
    INITIATED(2, "INITIATED"),
    PENDING(3, "PENDING"),
    APPROVED(4, "APPROVED"),
    SUCCESS(5, "SUCCESS"),
    FAILED(6, "FAILED");

    private final int id;
    private final String name;

    TxnStatusEnum(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Get transaction status by name.
     *
     * @param name transaction status name
     * @return matching TxnStatusEnum or null when not found or name is null
     */
    public static TxnStatusEnum getByName(String name) {
        if (name == null) {
            return null;
        }

        for (TxnStatusEnum status : values()) {
            if (name.equalsIgnoreCase(status.name)) {
                return status;
            }
        }

        return null;
    }

    /**
     * Get transaction status by id.
     *
     * @param id transaction status id
     * @return matching TxnStatusEnum or null when not found
     */
    public static TxnStatusEnum getById(int id) {
        for (TxnStatusEnum status : values()) {
            if (status.id == id) {
                return status;
            }
        }

        return null;
    }
}