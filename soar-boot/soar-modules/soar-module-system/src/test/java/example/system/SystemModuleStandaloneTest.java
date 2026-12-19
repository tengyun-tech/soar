package example.system;

import com.soar.system.controller.SysUserSettingController;
import com.soar.cache.service.ICacheDataService;
import com.soar.cache.redis.ICacheService;
import com.soar.common.service.IEmailService;
import com.soar.sms.ISmsService;
import com.soar.auth.service.TokenService;
import com.soar.core.config.ServerConfig;
import com.soar.core.config.SecurityConfig;
import com.soar.kaptcha.adapter.Kaptcha;
import com.soar.kaptcha.adapter.impl.PhoneKaptchaImpl;
import com.soar.web.service.MessageService;
import com.soar.kernel.common.app.SoarModuleDescriptor;
import com.soar.system.mapper.SysUserSettingMapper;
import com.soar.system.service.ISysUserSettingService;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = SystemModuleStandaloneTest.Application.class, properties = {
        "spring.cloud.bootstrap.enabled=false",
        "spring.cloud.nacos.config.enabled=false",
        "spring.cloud.nacos.discovery.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:system-module",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "mybatis.mapper-locations=classpath*:mapper/*.xml",
        "mybatis.config-location=classpath:sql/mybatis-config.xml"
})
class SystemModuleStandaloneTest {

    @SpringBootApplication
    static class Application {
    }

    @Autowired
    ApplicationContext context;

    // The host provides these collaborators. System controllers, services and mappers are real beans.
    @MockBean
    ICacheDataService cacheDataService;
    @MockBean
    TokenService tokenService;
    @MockBean
    ServerConfig serverConfig;
    @MockBean
    SecurityConfig securityConfig;
    @MockBean(name = "kaptcha")
    Kaptcha kaptcha;
    @MockBean(name = "phoneKaptcha")
    PhoneKaptchaImpl phoneKaptcha;
    @MockBean
    MessageService messageService;
    @MockBean
    ICacheService cacheService;
    @MockBean
    IEmailService emailService;
    @MockBean
    ISmsService smsService;
    @MockBean
    AuthenticationManager authenticationManager;

    @Test
    void registersSystemModuleDescriptor() {
        SoarModuleDescriptor descriptor = context.getBean("soarSystemModuleDescriptor", SoarModuleDescriptor.class);
        assertThat(descriptor.getId()).isEqualTo("soar-module-system");
        assertThat(descriptor.getLegacyModule()).isEqualTo("soar-impl-system");
    }

    @Test
    void registersControllerServiceAndMapper() {
        assertThat(context.getBean(SysUserSettingController.class)).isNotNull();
        assertThat(context.getBean(ISysUserSettingService.class)).isNotNull();
        assertThat(context.getBean(SysUserSettingMapper.class)).isNotNull();
        assertThat(context.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class)
                .getHandlerMethods().keySet())
                .anyMatch(mapping -> mapping.getPatternValues().contains("/system/usersetting/byid"));
        assertThat(context.getBean(SqlSessionFactory.class).getConfiguration()
                .hasStatement(SysUserSettingMapper.class.getName() + ".selectById")).isTrue();
    }
}
