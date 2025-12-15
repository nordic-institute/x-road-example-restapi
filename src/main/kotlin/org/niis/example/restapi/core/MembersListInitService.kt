package org.niis.example.restapi.core

import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.annotation.Configuration
import org.springframework.context.event.EventListener

@Configuration
class MembersListInitConfig(
    private val memberService: MemberService,
    private val membersProperties: MembersProperties
) {
    @EventListener(ApplicationReadyEvent::class)
    fun initMembersList() {
        membersProperties.members.forEach { member ->
            memberService.addMember(member)
        }
    }
}