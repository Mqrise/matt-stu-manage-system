package com.example.studentmanagement.common.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

/**
 * 交付期静态资源托管：jar 内的前端构建产物（classpath:/static/）由后端直接提供。
 * 前端是单页应用，找不到真实文件时回退到 index.html 交给前端路由；
 * /api 前缀不参与回退，接口的未知路径仍由全局异常处理器返回统一 JSON 404。
 */
@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    private static final String STATIC_LOCATION = "classpath:/static/";
    private static final String INDEX_PAGE = "index.html";
    private static final String API_SEGMENT = "api";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations(STATIC_LOCATION)
                .resourceChain(true)
                .addResolver(new SpaFallbackResolver());
    }

    static class SpaFallbackResolver extends PathResourceResolver {

        @Override
        protected Resource getResource(String resourcePath, Resource location) throws IOException {
            String path = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
            if (path.equals(API_SEGMENT) || path.startsWith(API_SEGMENT + "/")) {
                return null;
            }
            if (!path.isEmpty()) {
                Resource resource = super.getResource(path, location);
                if (resource != null) {
                    return resource;
                }
            }
            Resource index = location.createRelative(INDEX_PAGE);
            return index.exists() && index.isReadable() ? index : null;
        }
    }
}
