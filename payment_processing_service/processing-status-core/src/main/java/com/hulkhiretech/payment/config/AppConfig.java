package com.hulkhiretech.payment.config;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.util.TimeValue;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import com.hulkhiretech.payment.dto.TransactionDTO;
import com.hulkhiretech.payment.entity.TransactionEntity;
import com.hulkhiretech.payment.util.modelmapper.converter.idtoname.PaymentMethodEnumIdToNameConverter;
import com.hulkhiretech.payment.util.modelmapper.converter.idtoname.PaymentTypeEnumIdToNameConverter;
import com.hulkhiretech.payment.util.modelmapper.converter.idtoname.ProviderEnumIdToNameConverter;
import com.hulkhiretech.payment.util.modelmapper.converter.idtoname.TxnStatusEnumIdToNameConverter;
import com.hulkhiretech.payment.util.modelmapper.converter.nametoid.PaymentMethodEnumConverter;
import com.hulkhiretech.payment.util.modelmapper.converter.nametoid.PaymentTypeEnumConverter;
import com.hulkhiretech.payment.util.modelmapper.converter.nametoid.ProviderEnumConverter;
import com.hulkhiretech.payment.util.modelmapper.converter.nametoid.TxnStatusEnumConverter;

@Configuration
public class AppConfig {

    @Bean
    public ModelMapper modelMapper() {

        ModelMapper modelMapper = new ModelMapper();

        // Only map fields with exactly matching names
        modelMapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT);
        
        // Name to ID converters (DTO to Entity)
        Converter<String, Integer> paymentMethodEnumConverter = new PaymentMethodEnumConverter();
        Converter<String, Integer> paymentTypeEnumConverter = new PaymentTypeEnumConverter();
        Converter<String, Integer> providerEnumConverter = new ProviderEnumConverter();
        Converter<String, Integer> txnStatusEnumConverter = new TxnStatusEnumConverter();
        
        // ID to Name converters (Entity to DTO)
        Converter<Integer, String> paymentMethodEnumIdToNameConverter = new PaymentMethodEnumIdToNameConverter();
        Converter<Integer, String> paymentTypeEnumIdToNameConverter = new PaymentTypeEnumIdToNameConverter();
        Converter<Integer, String> providerEnumIdToNameConverter = new ProviderEnumIdToNameConverter();
        Converter<Integer, String> txnStatusEnumIdToNameConverter = new TxnStatusEnumIdToNameConverter();
        
        // Mapping from DTO to Entity (Name to ID)
        modelMapper.addMappings(new PropertyMap<TransactionDTO, TransactionEntity>() {
			@Override
			protected void configure() {
				using(paymentMethodEnumConverter).map(source.getPaymentMethod(), destination.getPaymentMethodId());
				using(paymentTypeEnumConverter).map(source.getPaymentType(), destination.getPaymentTypeId());
				using(providerEnumConverter).map(source.getProvider(), destination.getProviderId());
				using(txnStatusEnumConverter).map(source.getTxnStatus(), destination.getTxnStatusId());
			}
		});
        
        // Mapping from Entity to DTO (ID to Name)
        modelMapper.addMappings(new PropertyMap<TransactionEntity, TransactionDTO>() {
			@Override
			protected void configure() {
				using(paymentMethodEnumIdToNameConverter).map(source.getPaymentMethodId(), destination.getPaymentMethod());
				using(paymentTypeEnumIdToNameConverter).map(source.getPaymentTypeId(), destination.getPaymentType());
				using(providerEnumIdToNameConverter).map(source.getProviderId(), destination.getProvider());
				using(txnStatusEnumIdToNameConverter).map(source.getTxnStatusId(), destination.getTxnStatus());
			}
		});

        return modelMapper;
    }
    
    @Bean
	RestClient restClient(RestClient.Builder builder) {
		PoolingHttpClientConnectionManager connectionManager =
				new PoolingHttpClientConnectionManager();
		connectionManager.setMaxTotal(200);
		connectionManager.setDefaultMaxPerRoute(50);
		connectionManager.setConnectionConfigResolver(
				route -> ConnectionConfig.custom()
				.setValidateAfterInactivity(TimeValue.ofSeconds(5))
				.build()
				);
		CloseableHttpClient httpClient = HttpClients.custom()
				.setConnectionManager(connectionManager)
				.evictIdleConnections(TimeValue.ofSeconds(30))
				.build();
		HttpComponentsClientHttpRequestFactory requestFactory =
				new HttpComponentsClientHttpRequestFactory(httpClient);
		requestFactory.setConnectTimeout(10000);
		requestFactory.setReadTimeout(15000);
		requestFactory.setConnectionRequestTimeout(10000);
		return builder
				.requestFactory(requestFactory)
				.build();
	}
}
