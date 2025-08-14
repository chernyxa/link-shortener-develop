package com.igor.linkshortener.controller;

import com.igor.linkshortener.AbstractTest;
import com.igor.linkshortener.dto.CreateShortLinkRequest;
import com.igor.linkshortener.dto.FilterLinkInfoRequest;
import com.igor.linkshortener.dto.PageableRequest;
import com.igor.linkshortener.dto.UpdateShortLinkRequest;
import com.igor.linkshortener.dto.common.CommonRequest;
import com.igor.linkshortener.model.LinkInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LinkInfoControllerTest extends AbstractTest {

    private static final String TOKEN = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJleHAiOjE3MzI0NTc4MzgsImlhdCI6MTczMjQ1NzUzOCwianRpIjoiZjVhYmNmNmEtYjI3Mi00YWE1LTg1NTYtMzZiODg1M2I2YmQ3IiwiaXNzIjoiaHR0cDovL2xvY2FsaG9zdDo4MDg1L3JlYWxtcy9wYW55dWtvdm5uIiwiYXVkIjoiYWNjb3VudCIsInN1YiI6IjljZDJhYWY0LThjNDYtNGQ4NC05MGUwLTZlYjdlNTM2YTU3ZSIsInR5cCI6IkJlYXJlciIsImF6cCI6Imxpbmstc2hvcnRlbmVyIiwic2lkIjoiNjYwNWVjNjgtYmE0YS00NGU2LTg5Y2MtZDNiY2M4OWVmNWYyIiwiYWNyIjoiMSIsImdyb3VwcyI6Imxpbmtfc2hvcnRlbmVyX2VkaXRvcixsaW5rX3Nob3J0ZW5lcl9yZWFkZXIiLCJzY29wZSI6ImVtYWlsIHByb2ZpbGUiLCJsb2dpbiI6Imxlb24iLCJlbWFpbF92ZXJpZmllZCI6dHJ1ZSwibmFtZSI6Ikxlb24gS2VubmVkeSIsInByZWZlcnJlZF91c2VybmFtZSI6Imxlb24iLCJnaXZlbl9uYW1lIjoiTGVvbiIsImZhbWlseV9uYW1lIjoiS2VubmVkeSIsImVtYWlsIjoibGVvbkBnbWFpbC5jb20ifQ.Bcrwn_kBEnuoT6P-FwjzejKn0YR3TIrZgSI03nfhJeU";

    @Test
    @Transactional
    @DisplayName("Успешный поиск по короткой ссылке с фильтром")
    void when_filter_expect_success() throws Exception {
        FilterLinkInfoRequest filterRequest = FilterLinkInfoRequest.builder()
                .linkPart("abc")
                .active(true)
                .page(PageableRequest.builder()
                        .number(1)
                        .size(10)
                        .build())
                .build();

        CommonRequest<FilterLinkInfoRequest> request = new CommonRequest<>();
        request.setBody(filterRequest);

        LinkInfo linkInfo = LinkInfo.builder()
                .link("abcde")
                .active(true)
                .build();
        linkInfoRepository.save(linkInfo);

        mockMvc.perform(post("/api/v1/link-infos/filter")
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body", hasSize(1)))
                .andExpect(jsonPath("$.body[0].id").isNotEmpty())
                .andExpect(jsonPath("$.body[0].link").value("abcde"));
    }

    @Test
    @Transactional
    @DisplayName("Успешное обновление короткой ссылки")
    void when_update_expect_success() throws Exception {
        LinkInfo saved = linkInfoRepository.save(new LinkInfo());

        UpdateShortLinkRequest updateShortLinkRequest = UpdateShortLinkRequest.builder()
                .id(saved.getId().toString())
                .link("http://google.com")
                .endTime(LocalDateTime.now().plusDays(1))
                .description("description")
                .active(true)
                .build();

        CommonRequest<UpdateShortLinkRequest> request = new CommonRequest<>();
        request.setBody(updateShortLinkRequest);

        mockMvc.perform(patch("/api/v1/link-infos")
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body").isNotEmpty())
                .andExpect(jsonPath("$.body.id").value(request.getBody().id()))
                .andExpect(jsonPath("$.body.link").value(request.getBody().link()))
                .andExpect(jsonPath("$.body.active").value(request.getBody().active()))
                .andExpect(jsonPath("$.body.description").value(request.getBody().description()));
    }

    @Test
    @Transactional
    @DisplayName("Удаление короткой ссылки")
    void when_delete_expect_success() throws Exception {
        LinkInfo saved = linkInfoRepository.save(new LinkInfo());

        mockMvc.perform(delete("/api/v1/link-infos/" + saved.getId())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk());

        Mockito.verify(linkInfoRepository)
                .deleteById(saved.getId());
    }

    @Test
    @Transactional
    @DisplayName("Успешное создание короткой ссылки")
    void when_create_expect_success() throws Exception {
        CreateShortLinkRequest createShortLinkRequest = CreateShortLinkRequest.builder()
                .link("http://google.com")
                .endTime(LocalDateTime.now().plusDays(1))
                .description("description")
                .active(true)
                .build();

        CommonRequest<CreateShortLinkRequest> request = new CommonRequest<>();
        request.setBody(createShortLinkRequest);

        mockMvc.perform(post("/api/v1/link-infos")
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body").isNotEmpty())
                .andExpect(jsonPath("$.body.link").value(request.getBody().link()))
                .andExpect(jsonPath("$.body.active").value(request.getBody().active()))
                .andExpect(jsonPath("$.body.description").value(request.getBody().description()));
    }

    @ParameterizedTest(name = "Ошибка создания: {1}")
    @MethodSource("invalidCreateRequests")
    void createShortLinkValidationErrors(CreateShortLinkRequest invalidBody, String validationMessage) throws Exception {
        CommonRequest<CreateShortLinkRequest> request = new CommonRequest<>();
        request.setBody(invalidBody);

        mockMvc.perform(post("/api/v1/link-infos")
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value("Ошибка валидации"))
                .andExpect(jsonPath("$.validationErrors[?(@.message=='" + validationMessage + "')]").exists());
    }

    @ParameterizedTest(name = "Ошибка обновления: {1}")
    @MethodSource("invalidUpdateRequests")
    void updateShortLinkValidationErrors(UpdateShortLinkRequest invalidBody, String validationMessage) throws Exception {
        CommonRequest<UpdateShortLinkRequest> request = new CommonRequest<>();
        request.setBody(invalidBody);

        mockMvc.perform(patch("/api/v1/link-infos")
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TOKEN)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value("Ошибка валидации"))
                .andExpect(jsonPath("$.validationErrors[?(@.message=='" + validationMessage + "')]").exists());
    }

    private static Stream<Arguments> invalidCreateRequests() {
        return Stream.of(
                Arguments.of(CreateShortLinkRequest.builder().link(null).endTime(LocalDateTime.now().plusDays(1)).description("desc").active(true).build(), "Ссылка не может быть пустой"),
                Arguments.of(CreateShortLinkRequest.builder().link("not-a-url").endTime(LocalDateTime.now().plusDays(1)).description("desc").active(true).build(), "Некорректный формат ссылки"),
                Arguments.of(CreateShortLinkRequest.builder().link("http://ok.com").endTime(LocalDateTime.now().minusDays(1)).description("desc").active(true).build(), "Время окончания активности должно быть в будущем"),
                Arguments.of(CreateShortLinkRequest.builder().link("http://ok.com").endTime(LocalDateTime.now().plusDays(1)).description("").active(true).build(), "Описание не может быть пустым"),
                Arguments.of(CreateShortLinkRequest.builder().link("http://ok.com").endTime(LocalDateTime.now().plusDays(1)).description("desc").active(null).build(), "Признак активности не может быть пустым")
        );
    }

    private static Stream<Arguments> invalidUpdateRequests() {
        String validUuid = UUID.randomUUID().toString();
        return Stream.of(
                Arguments.of(UpdateShortLinkRequest.builder().id(null).link("http://ok.com").endTime(LocalDateTime.now().plusDays(1)).description("desc").active(true).build(), "id не может быть null"),
                Arguments.of(UpdateShortLinkRequest.builder().id("not-a-uuid").link("http://ok.com").endTime(LocalDateTime.now().plusDays(1)).description("desc").active(true).build(), "Некорректный uuid"),
                Arguments.of(UpdateShortLinkRequest.builder().id(validUuid).link("bad-url").endTime(LocalDateTime.now().plusDays(1)).description("desc").active(true).build(), "Некорректный формат ссылки"),
                Arguments.of(UpdateShortLinkRequest.builder().id(validUuid).link("http://ok.com").endTime(LocalDateTime.now().minusDays(1)).description("desc").active(true).build(), "Время окончания активности должно быть в будущем")
        );
    }
}
