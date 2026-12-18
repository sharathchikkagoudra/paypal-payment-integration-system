package com.hulkhiretech.payment.util.modelmapper.converter.idtoname;

import org.modelmapper.AbstractConverter;

import com.hulkhiretech.payment.constant.PaymentMethodEnum;

public class PaymentMethodEnumIdToNameConverter extends AbstractConverter<Integer, String>{
	
	@Override
	protected String convert(Integer source) {
		PaymentMethodEnum paymentMethod = PaymentMethodEnum.getById(source);
		return paymentMethod != null ? paymentMethod.getName() : null;
	}
}
