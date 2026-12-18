package com.hulkhiretech.payment.constant;

import lombok.Getter;

/**
 * Provider master data from v2__paymentdb_masterdata_dml.sql.
 * Only exposes id and name via Lombok @Getter.
 */
@Getter
public enum ProviderEnum {
    PAYPAL(1, "PAYPAL");

    private final int id;
    private final String name;

    ProviderEnum(int id, String name) {
        this.id = id;
        this.name = name;
    }
    
    public static ProviderEnum getByName(String name) {
		if (name == null) {
			return null;
		}

		for (ProviderEnum provider : values()) {
			if (name.equalsIgnoreCase(provider.name)) {
				return provider;
			}
		}

		return null;
	}
    
    
	public static ProviderEnum getById(int id) {
		for (ProviderEnum provider : values()) {
			if (provider.id == id) {
				return provider;
			}
		}

		return null;
	}

}
