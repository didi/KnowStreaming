package com.xiaojukeji.know.streaming.km.rest.config;

import com.google.common.base.Predicates;
import com.xiaojukeji.know.streaming.km.common.utils.GitPropUtil;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/** Swagger is an opt-in diagnostic surface and is disabled in shipped configs. */
@Configuration
@ConditionalOnProperty(name = "security.swagger.enabled", havingValue = "true", matchIfMissing = false)
@EnableSwagger2
public class SwaggerConfig implements WebMvcConfigurer {
    @Bean
    public Docket createRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                .apis(Predicates.or(
                        RequestHandlerSelectors.basePackage("com.xiaojukeji.know.streaming.km.rest.api"),
                        RequestHandlerSelectors.basePackage("com.didiglobal.logi.security.controller")))
                .paths(PathSelectors.any())
                .build()
                .enable(true);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/swagger-ui.html")
                .addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");
    }

    private ApiInfo apiInfo() {
        String version = GitPropUtil.getProps(GitPropUtil.VERSION_FIELD_NAME);
        String commitId = GitPropUtil.getProps(GitPropUtil.COMMIT_ID_FIELD_NAME);
        return new ApiInfoBuilder()
                .title("KS-KM 接口文档")
                .description("欢迎使用滴滴KS-KM")
                .contact(new Contact("zengqiao", "", "zengqiao@didiglobal.com"))
                .version(String.format("%s-%s", version == null ? "" : version, commitId == null ? "" : commitId))
                .build();
    }
}
