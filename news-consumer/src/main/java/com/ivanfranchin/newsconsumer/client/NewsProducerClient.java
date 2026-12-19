package com.ivanfranchin.newsconsumer.client;

import com.ivanfranchin.newsconsumer.news.News;
import java.util.List;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange("/api/news")
public interface NewsProducerClient {

  @GetExchange
  List<News> getNews();
}
