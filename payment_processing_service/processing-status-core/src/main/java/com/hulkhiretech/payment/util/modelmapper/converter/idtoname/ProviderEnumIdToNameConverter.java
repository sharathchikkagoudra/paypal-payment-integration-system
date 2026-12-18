package com.hulkhiretech.payment.util.modelmapper.converter.idtoname;

import org.modelmapper.AbstractConverter;

import com.hulkhiretech.payment.constant.ProviderEnum;

public class ProviderEnumIdToNameConverter extends AbstractConverter<Integer, String>{
	
	@Override
	protected String convert(Integer source) {
		ProviderEnum provider = ProviderEnum.getById(source);
		return provider != null ? provider.getName() : null;
	}
}
