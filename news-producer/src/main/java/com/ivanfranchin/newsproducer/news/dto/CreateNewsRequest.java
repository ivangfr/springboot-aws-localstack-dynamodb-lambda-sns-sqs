package com.ivanfranchin.newsproducer.news.dto;

import com.ivanfranchin.newsproducer.news.model.News;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CreateNewsRequest(
    @Schema(example = "Copa Libertadores: Brazil's Palmeiras win title for second year") @NotBlank String title) {

  public News toDomain() {
    return new News(title);
  }
}
