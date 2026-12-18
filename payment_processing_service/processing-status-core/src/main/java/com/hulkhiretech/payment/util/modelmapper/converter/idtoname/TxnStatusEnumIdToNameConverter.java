package com.hulkhiretech.payment.util.modelmapper.converter.idtoname;

import org.modelmapper.AbstractConverter;

import com.hulkhiretech.payment.constant.TxnStatusEnum;

public class TxnStatusEnumIdToNameConverter extends AbstractConverter<Integer, String>{
	
	@Override
	protected String convert(Integer source) {
		TxnStatusEnum txnStatus = TxnStatusEnum.getById(source);
		return txnStatus != null ? txnStatus.getName() : null;
	}
}
