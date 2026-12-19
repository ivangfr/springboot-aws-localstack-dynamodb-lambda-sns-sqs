package com.ivanfranchin.newsconsumer.news;

import java.time.Instant;

public record News(String id, String title, Instant publishedAt) {
}
