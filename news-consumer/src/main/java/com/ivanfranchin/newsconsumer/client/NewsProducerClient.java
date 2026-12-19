package com.ivanfranchin.newsconsumer.client;

import com.ivanfranchin.newsconsumer.news.News;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.List;

@HttpExchange("/api/news")
public interface NewsProducerClient {

    @GetExchange
    List<News> getNews();
}
