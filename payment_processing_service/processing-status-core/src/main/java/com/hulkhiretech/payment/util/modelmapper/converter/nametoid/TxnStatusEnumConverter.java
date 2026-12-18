package com.hulkhiretech.payment.util.modelmapper.converter.nametoid;

import org.modelmapper.AbstractConverter;

import com.hulkhiretech.payment.constant.TxnStatusEnum;

public class TxnStatusEnumConverter extends AbstractConverter<String, Integer>{
	
	@Override
	protected Integer convert(String source) {
		return TxnStatusEnum.getByName(source).getId();
	}
}
