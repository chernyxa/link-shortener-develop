package com.igor.linkshortener.dto;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class SortRequest {

    @NotEmpty(message = "Не задано поле для сортировки")
    private String field;

    @Builder.Default
    @Pattern(regexp = "ASC|DESC", message = "Недопустимое значение направления сортировки")
    private String direction = "ASC";
}
