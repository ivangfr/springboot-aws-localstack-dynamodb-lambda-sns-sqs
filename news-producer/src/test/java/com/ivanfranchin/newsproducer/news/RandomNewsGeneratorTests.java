package com.ivanfranchin.newsproducer.news;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.newsproducer.news.model.News;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(RandomNewsGenerator.class)
class RandomNewsGeneratorTests {

  @Autowired private RandomNewsGenerator randomNewsGenerator;

  @Test
  void getRandomlyShouldReturnNewsWithGeneratedFields() {
    News news = randomNewsGenerator.getRandomly();

    assertThat(news).isNotNull();
    assertThat(news.getId()).isNotBlank();
    assertThat(news.getTitle()).isNotBlank();
    assertThat(news.getPublishedAt()).isNotNull();
  }
}
