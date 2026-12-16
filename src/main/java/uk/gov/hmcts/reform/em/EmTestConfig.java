package uk.gov.hmcts.reform.em;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
@ComponentScan({"uk.gov.hmcts.reform.em.test.**",
    "uk.gov.hmcts.reform.document",
    "uk.gov.hmcts.reform.ccd.document.am.config"})
@EnableAutoConfiguration
public class EmTestConfig {

    @Bean
    RestClient restClient() {
        return RestClient.builder()
            .requestFactory(new SimpleClientHttpRequestFactory())
            .build();
    }

}
