package com.example.cinechord.Config;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Redis cache-də saxlanılan səhifə.
 * "pageable" adı ilə ignore olunur: Jackson PageRequest-i qura bilmir, Pageable isə number/size-dan yenidən qurulur.
 * Qalan artıq sahələr (first, last, sort, ...) ignoreUnknown ilə atlanır.
 */
@JsonIgnoreProperties(value = {"pageable"}, ignoreUnknown = true)
public class RestPage<T> extends PageImpl<T> {

    // Redis-dən oxuyanda Jackson bunu istifadə edir
    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public RestPage(@JsonProperty("content") List<T> content,
                    @JsonProperty("number") int number,
                    @JsonProperty("size") int size,
                    @JsonProperty("totalElements") long totalElements) {
        super(content, PageRequest.of(Math.max(number, 0), Math.max(size, 1)), totalElements);
    }

    // Service-də yaratmaq üçün
    public RestPage(List<T> content, Pageable pageable, long total) {
        super(content, pageable, total);
    }
}