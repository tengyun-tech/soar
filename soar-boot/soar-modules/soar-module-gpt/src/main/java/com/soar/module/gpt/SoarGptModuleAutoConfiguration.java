package com.soar.module.gpt;

import com.soar.gpt.controller.ConversationController;
import com.soar.kernel.common.app.SoarModuleDescriptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(ConversationController.class)
public class SoarGptModuleAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "soarGptModuleDescriptor")
    public SoarModuleDescriptor soarGptModuleDescriptor() {
        return new SoarModuleDescriptor(
                "soar-module-gpt",
                "GPT Module",
                "GPT conversation and model integration capabilities",
                "soar-impl-gpt"
        );
    }
}
