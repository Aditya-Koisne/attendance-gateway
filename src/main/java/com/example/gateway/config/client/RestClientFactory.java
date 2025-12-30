package com.example.gateway.config.client;

import com.example.gateway.config.ApiConfigProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@RequiredArgsConstructor
public class RestClientFactory {

    private final ApiConfigProperties apiConfig;

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        SimpleClientHttpRequestFactory rf = new SimpleClientHttpRequestFactory();
        rf.setConnectTimeout(apiConfig.getTimeouts().getConnect() * 1000);
        rf.setReadTimeout(apiConfig.getTimeouts().getRead() * 1000);
        return builder.requestFactory(rf).build();
    }
}
