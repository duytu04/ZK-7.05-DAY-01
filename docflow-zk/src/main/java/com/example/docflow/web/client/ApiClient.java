package com.example.docflow.web.client;

import com.example.docflow.web.client.dto.CurrentUserDto;
import com.example.docflow.web.client.dto.DocumentDetailDto;
import com.example.docflow.web.client.dto.DocumentDto;
import com.example.docflow.web.client.dto.DocumentRequestDto;
import com.example.docflow.web.client.dto.NotificationDto;
import com.example.docflow.web.client.dto.PageResult;
import com.example.docflow.web.client.dto.UserDto;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.Executions;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ApiClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private String baseUrl;
    private String authHeader;

    public ApiClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        this.objectMapper.registerModule(new JavaTimeModule());
        this.baseUrl = resolveBaseUrl();
    }

    private String resolveBaseUrl() {
        String configured = Executions.getCurrent().getDesktop().getWebApp().getConfiguration().getPreference("docflow.api.base", null);
        if (configured != null && !configured.isBlank()) {
            return configured;
        }
        String initParam = Executions.getCurrent().getDesktop().getWebApp().getInitParameter("docflow.api.base");
        if (initParam != null && !initParam.isBlank()) {
            return initParam;
        }
        return "http://localhost:8080";
    }

    public void setCredentials(String username, String password) {
        String basic = username + ":" + password;
        String encoded = java.util.Base64.getEncoder().encodeToString(basic.getBytes(StandardCharsets.UTF_8));
        this.authHeader = "Basic " + encoded;
    }

    public String getAuthHeader() {
        return authHeader;
    }

    public void clearCredentials() {
        this.authHeader = null;
    }

    public void setAuthHeader(String authHeader) {
        this.authHeader = authHeader;
    }

    public CurrentUserDto fetchCurrentUser() {
        HttpRequest request = builder("/api/auth/me")
                .GET()
                .build();
        return send(request, CurrentUserDto.class);
    }

    public PageResult<DocumentDto> searchDocuments(Map<String, String> params) {
        StringBuilder uri = new StringBuilder("/api/documents");
        if (!params.isEmpty()) {
            uri.append("?");
            params.entrySet().stream()
                    .filter(e -> e.getValue() != null && !e.getValue().isBlank())
                    .forEach(e -> uri.append(encode(e.getKey())).append("=").append(encode(e.getValue())).append("&"));
            if (uri.charAt(uri.length() - 1) == '&') {
                uri.setLength(uri.length() - 1);
            }
        }
        HttpRequest request = builder(uri.toString())
                .GET()
                .build();
        return send(request, new TypeReference<PageResult<DocumentDto>>() {
        });
    }

    public DocumentDetailDto getDocumentDetail(Long id) {
        HttpRequest request = builder("/api/documents/" + id)
                .GET()
                .build();
        return send(request, DocumentDetailDto.class);
    }

    public DocumentDetailDto createDocument(DocumentRequestDto requestDto, List<Media> attachments) {
        HttpRequest request = multipartRequest("/api/documents", "POST", requestDto, attachments);
        return send(request, DocumentDetailDto.class);
    }

    public DocumentDetailDto updateDocument(Long id, DocumentRequestDto requestDto, List<Media> attachments) {
        HttpRequest request = multipartRequest("/api/documents/" + id, "PUT", requestDto, attachments);
        return send(request, DocumentDetailDto.class);
    }

    public DocumentDetailDto approve(Long documentId, String remark) {
        Map<String, Object> payload = Map.of(
                "remark", remark
        );
        HttpRequest request = builder("/api/documents/" + documentId + "/approve")
                .POST(jsonBody(payload))
                .build();
        return send(request, DocumentDetailDto.class);
    }

    public DocumentDetailDto reject(Long documentId, String remark) {
        Map<String, Object> payload = Map.of(
                "remark", remark
        );
        HttpRequest request = builder("/api/documents/" + documentId + "/reject")
                .POST(jsonBody(payload))
                .build();
        return send(request, DocumentDetailDto.class);
    }

    public DocumentDetailDto forward(Long documentId, String remark, Long targetUserId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("remark", remark);
        payload.put("targetUserId", targetUserId);
        HttpRequest request = builder("/api/documents/" + documentId + "/forward")
                .POST(jsonBody(payload))
                .build();
        return send(request, DocumentDetailDto.class);
    }

    public List<UserDto> listUsers() {
        HttpRequest request = builder("/api/users")
                .GET()
                .build();
        return send(request, new TypeReference<List<UserDto>>() {
        });
    }

    public Map<String, Map<String, Long>> dashboardSummary() {
        HttpRequest request = builder("/api/dashboard/summary")
                .GET()
                .build();
        return send(request, new TypeReference<Map<String, Map<String, Long>>>() {
        });
    }

    public List<NotificationDto> notifications() {
        HttpRequest request = builder("/api/notifications")
                .GET()
                .build();
        return send(request, new TypeReference<List<NotificationDto>>() {
        });
    }

    public void markNotificationRead(Long id) {
        HttpRequest request = builder("/api/notifications/" + id + "/read")
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        send(request, Void.class);
    }

    private HttpRequest.Builder builder(String path) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(15));
        if (authHeader != null) {
            builder.header("Authorization", authHeader);
        }
        builder.header("Accept", "application/json");
        return builder;
    }

    private HttpRequest.BodyPublisher jsonBody(Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            return HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private HttpRequest multipartRequest(String path, String method, DocumentRequestDto document, List<Media> attachments) {
        try {
            String boundary = "----DocflowBoundary" + UUID.randomUUID();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            writePart(baos, boundary, "document", "document.json", "application/json",
                    objectMapper.writeValueAsBytes(document));

            for (int i = 0; i < attachments.size(); i++) {
                Media media = attachments.get(i);
                byte[] data = media.isBinary() ? media.getByteData() : media.getStringData().getBytes(StandardCharsets.UTF_8);
                String filename = media.getName() != null ? media.getName() : "attachment-" + (i + 1);
                String contentType = media.getContentType() != null ? media.getContentType() : "application/octet-stream";
                writePart(baos, boundary, "attachments", filename, contentType, data);
            }
            baos.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

            HttpRequest.BodyPublisher bodyPublisher = HttpRequest.BodyPublishers.ofByteArray(baos.toByteArray());
            HttpRequest.Builder builder = builder(path)
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary);
            if ("POST".equalsIgnoreCase(method)) {
                builder.POST(bodyPublisher);
            } else {
                builder.PUT(bodyPublisher);
            }
            return builder.build();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void writePart(ByteArrayOutputStream baos, String boundary, String fieldName, String fileName,
                           String contentType, byte[] data) throws IOException {
        baos.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
        if (fileName != null) {
            baos.write(("Content-Disposition: form-data; name=\"" + fieldName + "\"; filename=\"" + fileName + "\"\r\n").getBytes(StandardCharsets.UTF_8));
        } else {
            baos.write(("Content-Disposition: form-data; name=\"" + fieldName + "\"\r\n").getBytes(StandardCharsets.UTF_8));
        }
        baos.write(("Content-Type: " + contentType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
        baos.write(data);
        baos.write("\r\n".getBytes(StandardCharsets.UTF_8));
    }

    private <T> T send(HttpRequest request, Class<T> type) {
        try {
            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                if (type == Void.class) {
                    return null;
                }
                if (type == InputStream.class) {
                    // no usage currently
                    return null;
                }
                try (InputStream body = response.body()) {
                    return objectMapper.readValue(body, type);
                }
            }
            throw new IllegalStateException("Unexpected response: " + response.statusCode());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Request interrupted", e);
        }
    }

    private <T> T send(HttpRequest request, TypeReference<T> type) {
        try {
            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                try (InputStream body = response.body()) {
                    return objectMapper.readValue(body, type);
                }
            }
            throw new IllegalStateException("Unexpected response: " + response.statusCode());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Request interrupted", e);
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
