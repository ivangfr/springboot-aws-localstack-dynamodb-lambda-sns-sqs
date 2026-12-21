package com.ivanfranchin.newsproducer.news;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ivanfranchin.newsproducer.news.exception.NewsNotFoundException;
import com.ivanfranchin.newsproducer.news.model.News;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(NewsController.class)
class NewsControllerTest {

  @MockitoBean private NewsService newsService;

  @MockitoBean private RandomNewsGenerator randomNewsGenerator;

  @Autowired private MockMvc mockMvc;

  @Test
  void createNewsShouldReturnCreated() throws Exception {
    News news = new News("Championship final");
    when(newsService.saveNews(any(News.class))).thenReturn(news);

    mockMvc
        .perform(
            post("/api/news")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Championship final\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(news.getId()))
        .andExpect(jsonPath("$.title").value(news.getTitle()));
  }

  @Test
  void createNewsShouldReturnBadRequestWhenTitleIsBlank() throws Exception {
    mockMvc
        .perform(
            post("/api/news").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void createNewsRandomlyShouldReturnCreated() throws Exception {
    News news = new News("Random title");
    when(randomNewsGenerator.getRandomly()).thenReturn(news);
    when(newsService.saveNews(news)).thenReturn(news);

    mockMvc
        .perform(post("/api/news/randomly"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(news.getId()))
        .andExpect(jsonPath("$.title").value(news.getTitle()));
  }

  @Test
  void getNewsByIdShouldReturnNews() throws Exception {
    News news = new News("Championship final");
    when(newsService.validateAndGetNews(news.getId())).thenReturn(news);

    mockMvc
        .perform(get("/api/news/{id}", news.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(news.getId()))
        .andExpect(jsonPath("$.title").value(news.getTitle()));
  }

  @Test
  void getNewsByIdShouldReturnNotFoundWhenMissing() throws Exception {
    when(newsService.validateAndGetNews("missing"))
        .thenThrow(new NewsNotFoundException("News with id missing not found"));

    mockMvc.perform(get("/api/news/{id}", "missing")).andExpect(status().isNotFound());
  }

  @Test
  void getNewsShouldReturnList() throws Exception {
    News first = new News("First");
    News second = new News("Second");
    when(newsService.getNews()).thenReturn(List.of(first, second));

    mockMvc
        .perform(get("/api/news"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].id").value(first.getId()))
        .andExpect(jsonPath("$[1].id").value(second.getId()));
  }

  @Test
  void deleteNewsShouldReturnDeletedNews() throws Exception {
    News news = new News("Championship final");
    when(newsService.validateAndGetNews(news.getId())).thenReturn(news);

    mockMvc
        .perform(delete("/api/news/{id}", news.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(news.getId()))
        .andExpect(jsonPath("$.title").value(news.getTitle()));

    verify(newsService).deleteNews(news.getId());
  }
}
