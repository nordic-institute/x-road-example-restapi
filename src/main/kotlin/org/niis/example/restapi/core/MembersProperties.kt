package org.niis.example.restapi.core

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "restapi")
class MembersProperties {
    var members: List<Member> = listOf()
}
