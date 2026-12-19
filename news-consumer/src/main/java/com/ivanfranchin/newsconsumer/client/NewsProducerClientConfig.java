package com.ivanfranchin.newsconsumer.client;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.HttpServiceGroup;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration
@ImportHttpServices(
        group = "news-producer",
        types = NewsProducerClient.class,
        clientType = HttpServiceGroup.ClientType.REST_CLIENT
)
public class NewsProducerClientConfig {
}
