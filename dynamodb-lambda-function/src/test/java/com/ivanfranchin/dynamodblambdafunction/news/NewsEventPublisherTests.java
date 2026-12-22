package com.ivanfranchin.dynamodblambdafunction.news;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ivanfranchin.dynamodblambdafunction.properties.AwsProperties;
import io.awspring.cloud.sns.core.SnsTemplate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(NewsEventPublisher.class)
class NewsEventPublisherTests {

  @MockitoBean private SnsTemplate snsTemplate;

  @MockitoBean private AwsProperties awsProperties;

  @Autowired private NewsEventPublisher newsEventPublisher;

  @Test
  void publishShouldSendNewsEventToConfiguredDestination() {
    AwsProperties.SNS sns = new AwsProperties.SNS();
    sns.setDestination("news-topic");
    when(awsProperties.getSns()).thenReturn(sns);
    NewsEvent newsEvent =
        new NewsEvent("INSERT", new NewsEvent.News("1", "First", "2026-01-01T10:00:00Z"));

    newsEventPublisher.publish(newsEvent);

    verify(snsTemplate).convertAndSend("news-topic", newsEvent);
  }
}
