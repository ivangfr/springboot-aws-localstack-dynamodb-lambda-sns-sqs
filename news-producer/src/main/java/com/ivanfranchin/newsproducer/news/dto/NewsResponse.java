package com.ivanfranchin.newsproducer.news.dto;

import com.ivanfranchin.newsproducer.news.model.News;
import java.time.Instant;

public record NewsResponse(String id, String title, Instant publishedAt) {

  public static NewsResponse from(News news) {
    return new NewsResponse(news.getId(), news.getTitle(), news.getPublishedAt());
  }
}
