package com.example.backend.controller;

import com.example.backend.config.SecurityConfig;
import com.example.backend.model.entity.Member;
import com.example.backend.model.enums.MemberRole;
import com.example.backend.security.CookieManager;
import com.example.backend.security.JwtProvider;
import com.example.backend.service.AdminService;
import com.example.backend.service.HostService;
import com.example.backend.service.MemberService;
import com.example.backend.service.VerificationService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 주선자 신청 관리 API의 인가 규칙을 실제 JWT 필터까지 거쳐 검증한다. */
@WebMvcTest({AdminApiController.class, HostApiController.class})
@Import({SecurityConfig.class, JwtProvider.class})
@TestPropertySource(properties = "jwt.secret=dGVzdC1vbmx5LXNlY3JldC10ZXN0LW9ubHktc2VjcmV0LTEyMzQ1Ng==")
class AdminApiSecurityTest {

    private static final Long MEMBER_ID = 2L;
    private static final Long APPLICATION_ID = 10L;
    private static final String HOST_APPLICATIONS_API = "/api/admin/hostApplications";
    private static final String HOSTS_API = "/api/admin/hosts";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtProvider jwtProvider;
    @MockitoBean
    private VerificationService verificationService;
    @MockitoBean
    private HostService hostService;
    @MockitoBean
    private MemberService memberService;
    @MockitoBean
    private AdminService adminService;
    @MockitoBean
    private StringRedisTemplate redisTemplate;

    /** 해당 역할의 회원에게 발급된 access 토큰 쿠키를 만든다. */
    private Cookie tokenOf(MemberRole role) {
        Member member = Member.create("a@test.com", "pw", "회원", "회원", "FEMALE",
                LocalDate.of(1999, 1, 1), "010-0000-0000");
        ReflectionTestUtils.setField(member, "id", MEMBER_ID);
        member.updateRole(role);
        return new Cookie(CookieManager.ACCESS_COOKIE, jwtProvider.createAccessToken(member));
    }

    private static MockHttpServletRequestBuilder list(String api) {
        return get(api).param("pageNumber", "0").param("pageSize", "10");
    }

    private static MockHttpServletRequestBuilder approve(String api) {
        return patch(api + "/" + APPLICATION_ID + "/approve");
    }

    /** 두 API 의 사유 필드명이 달라 API 에 맞춰 보낸다. */
    private static MockHttpServletRequestBuilder reject(String api) {
        String field = api.equals(HOST_APPLICATIONS_API) ? "reason" : "rejectReason";
        return patch(api + "/" + APPLICATION_ID + "/reject")
                .contentType(MediaType.APPLICATION_JSON).content("{\"" + field + "\":\"사유\"}");
    }

    /** 신청 관리 요청 전체. 역할 검사보다 CSRF 에 먼저 막히지 않도록 PATCH 에는 토큰을 붙인다. */
    private static List<MockHttpServletRequestBuilder> requests(String api) {
        return List.of(list(api), get(api + "/" + APPLICATION_ID),
                approve(api).with(csrf()), reject(api).with(csrf()));
    }

    @ParameterizedTest
    @ValueSource(strings = {HOST_APPLICATIONS_API, HOSTS_API})
    void 비로그인이면_401(String api) throws Exception {
        for (MockHttpServletRequestBuilder request : requests(api)) {
            mockMvc.perform(request).andExpect(status().isUnauthorized());
        }
        verifyNoInteractions(hostService);
    }

    @ParameterizedTest
    @EnumSource(value = MemberRole.class, names = {"USER", "HOST"})
    void 관리자가_아니면_403(MemberRole role) throws Exception {
        for (String api : List.of(HOST_APPLICATIONS_API, HOSTS_API)) {
            for (MockHttpServletRequestBuilder request : requests(api)) {
                mockMvc.perform(request.cookie(tokenOf(role)))
                        .andExpect(status().isForbidden())
                        .andExpect(jsonPath("$.message").value("접근 권한이 없습니다."));
            }
        }
        verifyNoInteractions(hostService);
    }

    @ParameterizedTest
    @ValueSource(strings = {HOST_APPLICATIONS_API, HOSTS_API})
    void 관리자는_목록을_보고_본인_ID로_승인_거절한다(String api) throws Exception {
        when(hostService.findAllToEntity(0, 10)).thenReturn(Page.empty());
        Cookie token = tokenOf(MemberRole.ADMIN);

        for (MockHttpServletRequestBuilder request : List.of(
                list(api), approve(api).with(csrf()), reject(api).with(csrf()))) {
            mockMvc.perform(request.cookie(token)).andExpect(status().isOk());
        }

        verify(hostService).approve(APPLICATION_ID, MEMBER_ID);
        verify(hostService).reject(APPLICATION_ID, MEMBER_ID, "사유");
    }

    @Test
    void 관리자라도_CSRF_토큰이_없으면_403() throws Exception {
        mockMvc.perform(approve(HOST_APPLICATIONS_API).cookie(tokenOf(MemberRole.ADMIN)))
                .andExpect(status().isForbidden());
        verifyNoInteractions(hostService);
    }
}
