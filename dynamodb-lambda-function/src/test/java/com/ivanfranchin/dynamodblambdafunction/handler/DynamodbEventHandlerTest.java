package com.ivanfranchin.dynamodblambdafunction.handler;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.AttributeValue;
import com.amazonaws.services.lambda.runtime.events.models.dynamodb.StreamRecord;
import com.ivanfranchin.dynamodblambdafunction.news.NewsEvent;
import com.ivanfranchin.dynamodblambdafunction.news.NewsEventPublisher;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(DynamodbEventHandler.class)
class DynamodbEventHandlerTest {

  @MockitoBean private NewsEventPublisher newsEventPublisher;

  @Autowired private DynamodbEventHandler dynamodbEventHandler;

  @Test
  void acceptShouldPublishNewsEventFromNewImage() {
    Map<String, AttributeValue> image = image("1", "First", "2026-01-01T10:00:00Z");
    DynamodbEvent event = event(record("INSERT", image, null));

    dynamodbEventHandler.accept(event);

    verify(newsEventPublisher)
        .publish(new NewsEvent("INSERT", new NewsEvent.News("1", "First", "2026-01-01T10:00:00Z")));
    verifyNoMoreInteractions(newsEventPublisher);
  }

  @Test
  void acceptShouldPublishNewsEventFromOldImageWhenNewImageIsMissing() {
    Map<String, AttributeValue> image = image("1", "First", "2026-01-01T10:00:00Z");
    DynamodbEvent event = event(record("REMOVE", null, image));

    dynamodbEventHandler.accept(event);

    verify(newsEventPublisher)
        .publish(new NewsEvent("REMOVE", new NewsEvent.News("1", "First", "2026-01-01T10:00:00Z")));
    verifyNoMoreInteractions(newsEventPublisher);
  }

  @Test
  void acceptShouldPublishAllRecords() {
    Map<String, AttributeValue> firstImage = image("1", "First", "2026-01-01T10:00:00Z");
    Map<String, AttributeValue> secondImage = image("2", "Second", "2026-01-02T10:00:00Z");
    DynamodbEvent event =
        event(record("INSERT", firstImage, null), record("MODIFY", secondImage, null));

    dynamodbEventHandler.accept(event);

    verify(newsEventPublisher)
        .publish(new NewsEvent("INSERT", new NewsEvent.News("1", "First", "2026-01-01T10:00:00Z")));
    verify(newsEventPublisher)
        .publish(
            new NewsEvent("MODIFY", new NewsEvent.News("2", "Second", "2026-01-02T10:00:00Z")));
  }

  private static Map<String, AttributeValue> image(String id, String title, String publishedAt) {
    return Map.of(
        "id", new AttributeValue().withS(id),
        "title", new AttributeValue().withS(title),
        "publishedAt", new AttributeValue().withS(publishedAt));
  }

  private static DynamodbEvent.DynamodbStreamRecord record(
      String eventName,
      Map<String, AttributeValue> newImage,
      Map<String, AttributeValue> oldImage) {
    StreamRecord streamRecord = new StreamRecord();
    if (newImage != null) {
      streamRecord.setNewImage(newImage);
    }
    if (oldImage != null) {
      streamRecord.setOldImage(oldImage);
    }
    DynamodbEvent.DynamodbStreamRecord record = new DynamodbEvent.DynamodbStreamRecord();
    record.setEventName(eventName);
    record.setDynamodb(streamRecord);
    return record;
  }

  private static DynamodbEvent event(DynamodbEvent.DynamodbStreamRecord... records) {
    DynamodbEvent event = new DynamodbEvent();
    event.setRecords(List.of(records));
    return event;
  }
}
