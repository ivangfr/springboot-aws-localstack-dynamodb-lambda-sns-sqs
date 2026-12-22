package com.ivanfranchin.newsconsumer.news;

import static org.mockito.Mockito.verify;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(NewsEventListener.class)
class NewsEventListenerTests {

  @MockitoBean private SimpMessagingTemplate simpMessagingTemplate;

  @Autowired private NewsEventListener newsEventListener;

  @Test
  void sqsListenerShouldSendNewsEventToTopic() {
    NewsEvent newsEvent =
        new NewsEvent(
            NewsAction.INSERT, new News("1", "First", Instant.parse("2026-01-01T10:00:00Z")));

    newsEventListener.sqsListener(newsEvent);

    verify(simpMessagingTemplate).convertAndSend("/topic/news", newsEvent);
  }
}
