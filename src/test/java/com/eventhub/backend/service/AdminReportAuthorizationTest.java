package com.eventhub.backend.service;

import com.eventhub.backend.controller.AdminReportController;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/** No application context, datasource, Flyway, or live database is started by these tests. */
class AdminReportAuthorizationTest {
    @Configuration(proxyBeanMethods=false)
    @EnableMethodSecurity
    static class Config {
        @Bean AdminReportService reports() { return mock(AdminReportService.class); }
        @Bean AdminReportController controller(AdminReportService reports) { return new AdminReportController(reports); }
    }
    @Test void onlyAdminCanDownloadAndResponsesAreNotCached() throws Exception {
        try(var context=new AnnotationConfigApplicationContext(Config.class)) {
            var service=context.getBean(AdminReportService.class);
            var controller=context.getBean(AdminReportController.class);
            when(service.export(any())).thenReturn(new byte[]{0x50,0x4b});
            for(String role:List.of("CUSTOMER","STAFF","ORGANIZER")) {
                SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("user","unused",
                    List.of(new SimpleGrantedAuthority("ROLE_"+role))));
                assertThatThrownBy(()->controller.export("overview",null,null,null,null)).isInstanceOf(AccessDeniedException.class);
            }
            verifyNoInteractions(service);
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("admin","unused",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            var response=controller.export("overview",null,null,null,null);
            assertThat(response.getHeaders().getCacheControl()).isEqualTo("no-store");
            assertThat(response.getHeaders().getContentDisposition().getFilename()).endsWith(".xlsx");
            assertThat(response.getHeaders().getContentType().toString()).contains("spreadsheetml");
            verify(service).export(any());
        } finally { SecurityContextHolder.clearContext(); }
    }
}
