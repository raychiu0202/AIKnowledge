package cn.iocoder.aios.module.ai.framework.ai.core.webserch.bocha;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.module.ai.framework.ai.core.webserch.AiWebSearchClient;
import cn.iocoder.aios.module.ai.framework.ai.core.webserch.AiWebSearchRequest;
import cn.iocoder.aios.module.ai.framework.ai.core.webserch.AiWebSearchResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import static cn.iocoder.aios.framework.common.util.collection.CollectionUtils.convertList;

/**
 * 博查 {@link AiWebSearchClient} 实现类
 *
 * @see <a href="https://open.bochaai.com/overview">博查 AI 开放平台</a>
 *
 * @author 芋道源码
 */
@Slf4j
public class AiBoChaWebSearchClient implements AiWebSearchClient {

    public static final String BASE_URL = "https://api.bochaai.com";
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final WebClient webClient;

    private final Predicate<HttpStatusCode> STATUS_PREDICATE = status -> !status.is2xxSuccessful();

    private final Function<Object, Function<ClientResponse, Mono<? extends Throwable>>> EXCEPTION_FUNCTION =
            reqParam -> response -> response.bodyToMono(String.class).handle((responseBody, sink) -> {
                log.error("[AiBoChaWebSearchClient] 调用失败！请求参数:[{}]，响应数据: [{}]", reqParam, responseBody);
                sink.error(new IllegalStateException("[AiBoChaWebSearchClient] 调用失败！"));
            });

    public AiBoChaWebSearchClient(String apiKey) {
        this.webClient = WebClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeaders((headers) -> {
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add(AUTHORIZATION_HEADER, BEARER_PREFIX + apiKey);
                })
                .build();
    }

    @Override
    public AiWebSearchResponse search(AiWebSearchRequest request) {
        // 转换请求参数
        WebSearchRequest webSearchRequest = new WebSearchRequest(
                request.getQuery(),
                request.getSummary(),
                request.getCount()
        );
        // 调用博查 API
        CommonResult<WebSearchResponse> response = this.webClient.post()
                .uri("/v1/web-search")
                .bodyValue(webSearchRequest)
                .retrieve()
                .onStatus(STATUS_PREDICATE, EXCEPTION_FUNCTION.apply(webSearchRequest))
                .bodyToMono(new ParameterizedTypeReference<CommonResult<WebSearchResponse>>() {})
                .block();
        if (response == null) {
            throw new IllegalStateException("[search][搜索结果为空]");
        }
        if (response.getData() == null) {
            throw new IllegalStateException(String.format("[search][搜索失败，code = %s, msg = %s]",
                    response.getCode(), response.getMsg()));
        }
        WebSearchResponse data = response.getData();

        // 转换结果
        AiWebSearchResponse result = new AiWebSearchResponse();
        if (data.getWebPages() == null || CollUtil.isEmpty(data.getWebPages().getValue())) {
            return result.setTotal(0L).setLists(List.of());
        }
        return result.setTotal(data.getWebPages().getTotalEstimatedMatches())
                .setLists(convertList(data.getWebPages().getValue(), page -> new AiWebSearchResponse.WebPage()
                        .setName(page.getSiteName()).setIcon(page.getSiteIcon())
                        .setTitle(page.getName()).setUrl(page.getUrl())
                        .setSnippet(page.getSnippet()).setSummary(page.getSummary())));
    }

    /**
     * 网页搜索请求参数
     */
    @Data
    @NoArgsConstructor
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    public static class WebSearchRequest {
        private String query;
        private Boolean summary;
        private Integer count;

        public WebSearchRequest(String query, Boolean summary, Integer count) {
            Assert.notBlank(query, "query 不能为空");
            this.query = query;
            this.summary = summary;
            this.count = count;
        }
    }

    /**
     * 网页搜索响应
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    public static class WebSearchResponse {
        private WebSearchWebPages webPages;
    }

    /**
     * 网页搜索结果
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(value = JsonInclude.Include.NON_NULL)
    public static class WebSearchWebPages {
        private String webSearchUrl;
        private Long totalEstimatedMatches;
        private List<WebPageValue> value;
        private Boolean someResultsRemoved;

        /**
         * 网页结果值
         */
        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @JsonInclude(value = JsonInclude.Include.NON_NULL)
        public static class WebPageValue {
            private String id;
            private String name;
            private String url;
            private String displayUrl;
            private String snippet;
            private String summary;
            private String siteName;
            private String siteIcon;
            private String datePublished;
            private String dateLastCrawled;
            private String cachedPageUrl;
            private String language;
            private Boolean isFamilyFriendly;
            private Boolean isNavigational;
        }

    }

}
