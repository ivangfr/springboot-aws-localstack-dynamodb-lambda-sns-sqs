package com.ivanfranchin.newsproducer.news.dto;

import com.ivanfranchin.newsproducer.news.model.News;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CreateNewsRequest(
    @Schema(example = "Palmeiras win the Copa Libertadores for the fourth time") @NotBlank String title) {

  public News toDomain() {
    return new News(title);
  }
}
