package org.twiglau.lease.web.admin.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfiguration {

    @Bean
    public OpenAPI customopenAPI() {
        return new OpenAPI()
                .info(
                        new Info().title("后台管理系统API").version("1.0").description("Lease 后台管理 API")
                ).components(
                        new Components().addSecuritySchemes(
                                "access-token",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("access-token"))
                )
                .addSecurityItem(new SecurityRequirement().addList("access-token"));
    }


    @Bean
    public GroupedOpenApi systemAPI() {
        return GroupedOpenApi.builder().group("系统信息管理")
                .pathsToMatch(
                        "/admin/system/**"
                )
                .build();
    }



    @Bean
    public GroupedOpenApi loginAPI() {
        return GroupedOpenApi.builder().group("后台登录管理")
                .pathsToMatch(
                        "/admin/login/**",
                        "/admin/info"
                )
                .build();
    }



    @Bean
    public GroupedOpenApi apartmentAPI() {
        return GroupedOpenApi.builder().group("公寓信息管理")
                .pathsToMatch(
                        "/admin/apartment/**",
                        "/admin/room/**",
                        "/admin/facility/**",
                        "/admin/fee/**",
                        "/admin/label/**",
                        "/admin/attr/**",
                        "/admin/payment/**",
                        "/admin/region/**",
                        "/admin/term/**",
                        "/admin/file/**"
                )
                .build();
    }

    @Bean
    public GroupedOpenApi leaseAPI() {
        return GroupedOpenApi.builder().group("租赁信息管理")
                .pathsToMatch(
                        "/admin/appointment/**",
                        "/admin/agreement/**"
                )
                .build();
    }




    @Bean
    public GroupedOpenApi userAPI() {
        return GroupedOpenApi.builder().group("平台用户管理")
                .pathsToMatch(
                        "/admin/user/**"
                )
                .build();
    }
}
