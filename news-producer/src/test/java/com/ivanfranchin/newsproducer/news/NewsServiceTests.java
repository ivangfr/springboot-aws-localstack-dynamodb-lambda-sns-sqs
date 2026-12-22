package com.ivanfranchin.newsproducer.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ivanfranchin.newsproducer.news.exception.NewsNotFoundException;
import com.ivanfranchin.newsproducer.news.model.News;
import io.awspring.cloud.dynamodb.DynamoDbTemplate;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.PageIterable;

@ExtendWith(SpringExtension.class)
@Import(NewsService.class)
class NewsServiceTests {

  @MockitoBean private DynamoDbTemplate dynamoDbTemplate;

  @Autowired private NewsService newsService;

  @Test
  void saveNewsShouldDelegateToDynamoDbTemplate() {
    News news = new News("Championship final");
    when(dynamoDbTemplate.save(news)).thenReturn(news);

    News saved = newsService.saveNews(news);

    assertThat(saved).isSameAs(news);
    verify(dynamoDbTemplate).save(news);
  }

  @Test
  void validateAndGetNewsShouldReturnNewsWhenFound() {
    News news = new News("Championship final");
    Key key = Key.builder().partitionValue(news.getId()).build();
    when(dynamoDbTemplate.load(eq(key), eq(News.class))).thenReturn(news);

    News result = newsService.validateAndGetNews(news.getId());

    assertThat(result).isSameAs(news);
  }

  @Test
  void validateAndGetNewsShouldThrowWhenNotFound() {
    Key key = Key.builder().partitionValue("missing").build();
    when(dynamoDbTemplate.load(eq(key), eq(News.class))).thenReturn(null);

    assertThatThrownBy(() -> newsService.validateAndGetNews("missing"))
        .isInstanceOf(NewsNotFoundException.class)
        .hasMessage("News with id missing not found");
  }

  @Test
  void deleteNewsShouldValidateAndDeleteNews() {
    News news = new News("Championship final");
    Key key = Key.builder().partitionValue(news.getId()).build();
    when(dynamoDbTemplate.load(eq(key), eq(News.class))).thenReturn(news);

    newsService.deleteNews(news.getId());

    verify(dynamoDbTemplate).delete(news);
  }

  @Test
  void deleteNewsShouldThrowWhenNotFound() {
    when(dynamoDbTemplate.load(any(Key.class), eq(News.class))).thenReturn(null);

    assertThatThrownBy(() -> newsService.deleteNews("missing"))
        .isInstanceOf(NewsNotFoundException.class);
  }

  @Test
  void getNewsShouldReturnNewsSortedByPublishedAtDescending() {
    News older = new News("Older");
    older.setPublishedAt(Instant.parse("2026-01-01T10:00:00Z"));
    News newer = new News("Newer");
    newer.setPublishedAt(Instant.parse("2026-01-02T10:00:00Z"));
    News middle = new News("Middle");
    middle.setPublishedAt(Instant.parse("2026-01-01T12:00:00Z"));

    Page<News> page = Page.create(List.of(older, newer, middle));
    PageIterable<News> pageIterable = () -> List.of(page).iterator();
    when(dynamoDbTemplate.scanAll(News.class)).thenReturn(pageIterable);

    List<News> result = newsService.getNews();

    assertThat(result).containsExactly(newer, middle, older);
  }
}
