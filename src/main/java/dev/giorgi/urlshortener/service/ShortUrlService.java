package dev.giorgi.urlshortener.service;

import dev.giorgi.urlshortener.domain.ShortUrl;
import dev.giorgi.urlshortener.dto.ShortUrlResponse;
import dev.giorgi.urlshortener.exception.ResourceNotFoundException;
import dev.giorgi.urlshortener.repository.ShortUrlRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShortUrlService {

    private static final int CODE_LENGTH = 7;

    private final ShortUrlRepository repository;
    private final CodeGenerator codeGenerator;
    private final String baseUrl;

    public ShortUrlService(ShortUrlRepository repository,
                           CodeGenerator codeGenerator,
                           @Value("${app.base-url}") String baseUrl) {
        this.repository = repository;
        this.codeGenerator = codeGenerator;
        this.baseUrl = baseUrl;
    }

    @Transactional
    public ShortUrlResponse create(String originalUrl) {
        ShortUrl saved = repository.save(new ShortUrl(uniqueCode(), originalUrl));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ShortUrlResponse get(String code) {
        return toResponse(require(code));
    }

    @Transactional
    public String resolve(String code) {
        ShortUrl shortUrl = require(code);
        shortUrl.registerHit();
        return shortUrl.getOriginalUrl();
    }

    private ShortUrl require(String code) {
        return repository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No short URL found for code '" + code + "'"));
    }

    private String uniqueCode() {
        String code;
        do {
            code = codeGenerator.generate(CODE_LENGTH);
        } while (repository.existsByCode(code));
        return code;
    }

    private ShortUrlResponse toResponse(ShortUrl url) {
        return new ShortUrlResponse(
                url.getCode(),
                baseUrl + "/" + url.getCode(),
                url.getOriginalUrl(),
                url.getCreatedAt(),
                url.getHitCount());
    }
}
