package com.skillloop.assessment_service;

import com.skillloop.assessment_service.dto.*;
import com.skillloop.assessment_service.entity.*;
import com.skillloop.assessment_service.repository.AssessmentRepository;
import com.skillloop.assessment_service.repository.AttemptRepository;
import com.skillloop.assessment_service.repository.CertificationRepository;
import com.skillloop.assessment_service.service.AttemptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttemptServiceTest {

    @Mock AssessmentRepository assessmentRepository;
    @Mock AttemptRepository attemptRepository;
    @Mock CertificationRepository certificationRepository;
    @InjectMocks
    AttemptService service;

    private Assessment assessment;
    private Question q1;
    private Question q2;
    private AnswerOption q1Good;
    private AnswerOption q1Bad;
    private AnswerOption q2Good;
    private AnswerOption q2Bad;
    private Attempt attempt;

    @BeforeEach
    void setUp() {
        assessment = Assessment.builder()
                .id(UUID.randomUUID()).title("Java").skillId(UUID.randomUUID())
                .level(Level.INTERMEDIAIRE).durationMinutes(30).passingScore(70)
                .status(AssessmentStatus.PUBLIE).createdBy(UUID.randomUUID()).build();

        q1 = question(1, 2, QuestionType.QCM_UNIQUE);
        q1Good = option(q1, "Bonne", true, 1);
        q1Bad = option(q1, "Mauvaise", false, 2);

        q2 = question(2, 1, QuestionType.VRAI_FAUX);
        q2Good = option(q2, "Faux", true, 1);
        q2Bad = option(q2, "Vrai", false, 2);

        assessment.addQuestion(q1);
        assessment.addQuestion(q2);

        attempt = Attempt.builder()
                .id(UUID.randomUUID()).assessment(assessment).studentId(UUID.randomUUID())
                .startedAt(Instant.now()).expiresAt(Instant.now().plus(30, ChronoUnit.MINUTES))
                .build();
        when(attemptRepository.findById(attempt.getId())).thenReturn(java.util.Optional.of(attempt));
    }

    private Question question(int order, int points, QuestionType type) {
        return Question.builder().id(UUID.randomUUID()).statement("Q" + order)
                .type(type).difficulty(Difficulty.MOYEN).orderIndex(order).points(points).build();
    }

    private AnswerOption option(Question q, String text, boolean correct, int pos) {
        AnswerOption o = AnswerOption.builder().id(UUID.randomUUID()).text(text)
                .correct(correct).position(pos).build();
        q.addOption(o);
        return o;
    }

    private SubmitAttemptRequest answers(AnswerOption a1, AnswerOption a2) {
        return new SubmitAttemptRequest(List.of(
                new AnswerRequest(q1.getId(), Set.of(a1.getId())),
                new AnswerRequest(q2.getId(), Set.of(a2.getId()))));
    }

    @Test
    void toutJuste_donne100_etUneCertification() {
        when(certificationRepository.save(any(Certification.class))).thenAnswer(i -> i.getArgument(0));

        AttemptResultResponse r = service.submit(attempt.getId(), answers(q1Good, q2Good));

        assertEquals(100, r.score());
        assertTrue(r.passed());
        assertNotNull(r.certification());
        assertTrue(r.certification().code().startsWith("CERT-"));
        verify(certificationRepository).save(any(Certification.class));
    }

    @Test
    void deuxPointsSurTrois_donne67_sansCertification() {
        AttemptResultResponse r = service.submit(attempt.getId(), answers(q1Good, q2Bad));

        assertEquals(67, r.score());
        assertFalse(r.passed());
        assertNull(r.certification());
        verify(certificationRepository, never()).save(any());
    }

    @Test
    void toutFaux_donne0() {
        AttemptResultResponse r = service.submit(attempt.getId(), answers(q1Bad, q2Bad));

        assertEquals(0, r.score());
        assertFalse(r.passed());
    }

    @Test
    void tentativeDejaSoumise_donne409() {
        attempt.setStatus(AttemptStatus.SOUMISE);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.submit(attempt.getId(), answers(q1Good, q2Good)));

        assertEquals(409, ex.getStatusCode().value());
    }

    @Test
    void tentativeExpiree_donne410() {
        attempt.setExpiresAt(Instant.now().minus(5, ChronoUnit.MINUTES));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.submit(attempt.getId(), answers(q1Good, q2Good)));

        assertEquals(410, ex.getStatusCode().value());
        assertEquals(AttemptStatus.EXPIREE, attempt.getStatus());
    }

    @Test
    void choixDUneAutreQuestion_donne400() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.submit(attempt.getId(), answers(q2Good, q2Good)));

        assertEquals(400, ex.getStatusCode().value());
    }
}