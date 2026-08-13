package com.rest.server.domain.codeexecution.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.rest.server.domain.codeexecution.dto.request.CodeExecutionRequest;
import com.rest.server.domain.codeexecution.entity.CodeExecution;
import com.rest.server.domain.codeexecution.entity.CodeExecutionLanguage;
import com.rest.server.domain.codeexecution.exception.CodeExecutionErrorCode;
import com.rest.server.domain.codeexecution.repository.CodeExecutionRepository;
import com.rest.server.domain.studygroup.entity.StudyGroupMember;
import com.rest.server.domain.studygroup.entity.enums.StudyGroupMemberStatus;
import com.rest.server.domain.studygroup.repository.StudyGroupMemberRepository;
import com.rest.server.global.exception.RestApiException;

class CodeExecutionPersistenceServiceTest {

    private CodeExecutionRepository codeExecutionRepository;
    private StudyGroupMemberRepository memberRepository;
    private CodeExecutionPersistenceService service;

    @BeforeEach
    void setUp() {
        codeExecutionRepository = mock(CodeExecutionRepository.class);
        memberRepository = mock(StudyGroupMemberRepository.class);
        service = new CodeExecutionPersistenceService(codeExecutionRepository, memberRepository);
    }

    @Test
    void activeMemberCanCreateRunningExecutionLog() {
        StudyGroupMember member = mock(StudyGroupMember.class);
        when(member.getStatus()).thenReturn(StudyGroupMemberStatus.ACTIVE);
        when(memberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 20L))
                .thenReturn(Optional.of(member));
        when(codeExecutionRepository.save(any(CodeExecution.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        CodeExecutionRequest request = new CodeExecutionRequest(
                CodeExecutionLanguage.JAVA,
                "class Main {}",
                "");

        CodeExecution result = service.start(20L, 10L, request);

        ArgumentCaptor<CodeExecution> captor = ArgumentCaptor.forClass(CodeExecution.class);
        verify(codeExecutionRepository).save(captor.capture());
        assertThat(result).isSameAs(captor.getValue());
        assertThat(result.getUserId()).isEqualTo(20L);
        assertThat(result.getStudyGroupId()).isEqualTo(10L);
        assertThat(result.getSourceCode()).isEqualTo("class Main {}");
    }

    @Test
    void inactiveMemberCannotCreateExecutionLog() {
        StudyGroupMember member = mock(StudyGroupMember.class);
        when(member.getStatus()).thenReturn(StudyGroupMemberStatus.PENDING);
        when(memberRepository.findByStudyGroupIdAndUserIdAndDeletedAtIsNull(10L, 20L))
                .thenReturn(Optional.of(member));

        assertThatThrownBy(() -> service.start(
                20L,
                10L,
                new CodeExecutionRequest(CodeExecutionLanguage.PYTHON, "print(1)", "")))
                .isInstanceOf(RestApiException.class)
                .extracting(exception -> ((RestApiException) exception).getErrorCode())
                .isEqualTo(CodeExecutionErrorCode.FORBIDDEN);
    }
}
