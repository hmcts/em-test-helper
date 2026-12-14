package uk.gov.hmcts.reform.em.test.ccddefinition;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import static java.util.Objects.requireNonNull;

@ConditionalOnProperty("ccd-def.api.url")
public class CcdDefImportApi {

    private final String url;
    private final RestClient restClient;

    public CcdDefImportApi(String url, RestClient restClient) {
        this.url = url;
        this.restClient = restClient;
    }

    public String importCaseDefinition(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorisation,
                                       @RequestHeader("ServiceAuthorization") String serviceAuth,
                                       @RequestPart MultipartFile file) {

        MultiValueMap<String, Object> parameters = new LinkedMultiValueMap<>();
        parameters.add("file", buildPartFromFile(file));

        return restClient.post()
            .uri(url + "/import")
            .header(HttpHeaders.AUTHORIZATION, authorisation)
            .header("ServiceAuthorization", serviceAuth)
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(parameters)
            .retrieve()
            .body(String.class);
    }

    private static HttpEntity<Resource> buildPartFromFile(MultipartFile file) {
        return new HttpEntity<>(buildByteArrayResource(file), buildPartHeaders(file));
    }

    private static HttpHeaders buildPartHeaders(MultipartFile file) {
        requireNonNull(file.getContentType());
        final HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.valueOf(file.getContentType()));
        return headers;
    }

    private static ByteArrayResource buildByteArrayResource(MultipartFile file) {
        try {
            return new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };
        } catch (IOException ioException) {
            throw new IllegalStateException(ioException);
        }
    }

}
