package com.jackmarvels.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing      // ← activates @CreatedDate and @LastModifiedDate
public class JpaConfig {

}
