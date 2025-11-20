package com.jpmc.midascore.service;

import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class IncentiveService {
    private final RestTemplate restTemplate;
    private final String incentiveApiUrl;

    public IncentiveService(RestTemplateBuilder builder, @Value("${general.incentive-api-url}") String incentiveApiUrl) {
        this.restTemplate = builder.build();
        this.incentiveApiUrl = incentiveApiUrl;
    }

    public float getIncentive(Transaction transaction) {
        Incentive incentive = restTemplate.postForObject(incentiveApiUrl, transaction, Incentive.class);
        return incentive != null ? incentive.getAmount() : 0;
    }
}
