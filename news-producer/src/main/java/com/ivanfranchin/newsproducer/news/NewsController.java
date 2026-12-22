package com.ivanfranchin.newsproducer.news;

import com.ivanfranchin.newsproducer.news.dto.CreateNewsRequest;
import com.ivanfranchin.newsproducer.news.dto.NewsResponse;
import com.ivanfranchin.newsproducer.news.model.News;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/news")
public class NewsController {

  private final NewsService newsService;
  private final RandomNewsGenerator randomNewsGenerator;

  @ResponseStatus(HttpStatus.CREATED)
  @PostMapping
  public NewsResponse createNews(@Valid @RequestBody CreateNewsRequest request) {
    log.info("Create news {}", request);
    return NewsResponse.from(newsService.saveNews(request.toDomain()));
  }

  @ResponseStatus(HttpStatus.CREATED)
  @PostMapping("/randomly")
  public NewsResponse createNewsRandomly() {
    log.info("Create news randomly");
    return NewsResponse.from(newsService.saveNews(randomNewsGenerator.getRandomly()));
  }

  @GetMapping("/{id}")
  public NewsResponse getNews(@PathVariable String id) {
    log.info("Get news with id {}", id);
    return NewsResponse.from(newsService.validateAndGetNews(id));
  }

  @GetMapping
  public List<NewsResponse> getNews() {
    return newsService.getNews().stream().map(NewsResponse::from).toList();
  }

  @ResponseStatus(HttpStatus.NO_CONTENT)
  @DeleteMapping("/{id}")
  public void deleteNews(@PathVariable String id) {
    log.info("Delete news with id {}", id);
    News news = newsService.validateAndGetNews(id);
    newsService.deleteNews(news.getId());
  }
}
