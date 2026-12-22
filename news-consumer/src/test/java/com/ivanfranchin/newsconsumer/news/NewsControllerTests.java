package com.ivanfranchin.newsconsumer.news;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.ivanfranchin.newsconsumer.client.NewsProducerClient;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClientException;

@WebMvcTest(NewsController.class)
class NewsControllerTests {

  @MockitoBean private NewsProducerClient newsProducerClient;

  @Autowired private MockMvc mockMvc;

  @Test
  void getNewsShouldRenderNewsViewWithNewsList() throws Exception {
    List<News> newsList = List.of(new News("1", "First", Instant.parse("2026-01-01T10:00:00Z")));
    when(newsProducerClient.getNews()).thenReturn(newsList);

    mockMvc
        .perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(view().name("news"))
        .andExpect(model().attribute("newsList", newsList))
        .andExpect(model().attributeDoesNotExist("error"));
  }

  @Test
  void getNewsFromNewsPathShouldRenderNewsViewWithNewsList() throws Exception {
    List<News> newsList = List.of(new News("1", "First", Instant.parse("2026-01-01T10:00:00Z")));
    when(newsProducerClient.getNews()).thenReturn(newsList);

    mockMvc
        .perform(get("/news"))
        .andExpect(status().isOk())
        .andExpect(view().name("news"))
        .andExpect(model().attribute("newsList", newsList));
  }

  @Test
  void getNewsShouldRenderEmptyListAndErrorWhenClientFails() throws Exception {
    when(newsProducerClient.getNews()).thenThrow(new RestClientException("Connection refused"));

    mockMvc
        .perform(get("/"))
        .andExpect(status().isOk())
        .andExpect(view().name("news"))
        .andExpect(model().attribute("newsList", List.of()))
        .andExpect(model().attribute("error", "Could not fetch news from news-producer"));
  }
}
