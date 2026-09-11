package com.rest.server.domain.whatis.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.rest.server.domain.whatis.service.WhatIsArticleService;

class WhatIsArticleControllerTest {
    @Test
    void rejectsBlankAndOversizedTopicBeforeServiceInvocation() throws Exception {
        var service = mock(WhatIsArticleService.class);
        var mvc = MockMvcBuilders.standaloneSetup(new WhatIsArticleController(service))
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver()).build();
        for (String topic : new String[] {"   ", "가".repeat(301)}) {
            mvc.perform(post("/api/admin/what-is/articles").contentType(MediaType.APPLICATION_JSON)
                    .content("{\"topic\":\"" + topic + "\"}"))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }
}
