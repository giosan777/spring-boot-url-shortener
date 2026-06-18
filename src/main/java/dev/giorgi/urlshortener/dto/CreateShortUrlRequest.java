package dev.giorgi.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record CreateShortUrlRequest(
        @NotBlank
        @URL(message = "must be a valid http(s) URL")
        @Size(max = 2048)
        String url) {
}
