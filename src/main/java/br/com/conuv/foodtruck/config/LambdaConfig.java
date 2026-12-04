package br.com.conuv.foodtruck.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.lambda.LambdaClient;

@Configuration
public class LambdaConfig {

    @Bean
    public LambdaClient lambdaClient(
            @Value("${aws.regiao}") String regiao) {

        return LambdaClient.builder()
                .region(Region.of(regiao))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }
}
