package org.example.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author hull
 * @since 2025/9/17 11:34
 */
@Configuration // 声明这是一个 Spring 配置类
public class HttpClientConfig {

    @Bean // 将这个方法的返回值注册为一个 Spring Bean
    public CloseableHttpClient httpClient() {
        // 创建一个默认的 HttpClient 实例
        // 在实际项目中，可以在这里配置连接池、超时时间、重试策略等
        return HttpClients.createDefault();
    }

    // 2. 新增这个方法
    @Bean
    public ObjectMapper objectMapper() {
        // 创建并返回一个 ObjectMapper 实例
        // Spring 会将它注册为一个 Bean，这样其他地方就能注入了
        return new ObjectMapper();
    }
}
