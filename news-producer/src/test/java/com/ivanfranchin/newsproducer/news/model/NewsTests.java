package com.ivanfranchin.newsproducer.news.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class NewsTests {

  @Test
  void constructorShouldInitializeFields() {
    Instant before = Instant.now();

    News news = new News("Championship final");

    Instant after = Instant.now();
    assertThat(news.getId()).isNotBlank();
    assertThat(news.getTitle()).isEqualTo("Championship final");
    assertThat(news.getPublishedAt()).isBetween(before, after);
  }
}
