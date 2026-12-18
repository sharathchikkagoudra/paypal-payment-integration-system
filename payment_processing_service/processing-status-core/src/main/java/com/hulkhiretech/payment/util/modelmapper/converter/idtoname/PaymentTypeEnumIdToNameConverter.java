package com.hulkhiretech.payment.util.modelmapper.converter.idtoname;

import org.modelmapper.AbstractConverter;

import com.hulkhiretech.payment.constant.PaymentTypeEnum;

public class PaymentTypeEnumIdToNameConverter extends AbstractConverter<Integer, String>{
	
	@Override
	protected String convert(Integer source) {
		PaymentTypeEnum paymentType = PaymentTypeEnum.getById(source);
		return paymentType != null ? paymentType.getName() : null;
	}
}
