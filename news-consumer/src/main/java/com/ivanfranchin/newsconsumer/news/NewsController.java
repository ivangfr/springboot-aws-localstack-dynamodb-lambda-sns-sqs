package com.ivanfranchin.newsconsumer.news;

import com.ivanfranchin.newsconsumer.client.NewsProducerClient;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.client.RestClientException;

@Slf4j
@RequiredArgsConstructor
@Controller
public class NewsController {

  private final NewsProducerClient newsProducerClient;

  @GetMapping(value = {"/", "/news"})
  public String getNews(Model model) {
    try {
      model.addAttribute("newsList", newsProducerClient.getNews());
    } catch (RestClientException e) {
      log.error("Could not fetch news from news-producer", e);
      model.addAttribute("newsList", List.of());
      model.addAttribute("error", "Could not fetch news from news-producer");
    }
    return "news";
  }
}
