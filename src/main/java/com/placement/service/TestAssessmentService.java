package com.placement.service;

import com.placement.dto.TestResultResponse;
import com.placement.dto.TestSubmitRequest;
import com.placement.exception.ResourceNotFoundException;
import com.placement.model.*;
import com.placement.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TestAssessmentService {

    @Autowired
    private TestAssessmentRepository testAssessmentRepository;

    @Autowired
    private TestQuestionRepository testQuestionRepository;

    @Autowired
    private TestAttemptRepository testAttemptRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    public List<TestAssessment> getAllTests() {
        return testAssessmentRepository.findAll();
    }

    public TestAssessment getTestById(Long id) {
        return testAssessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test Assessment not found with id: " + id));
    }

    public List<TestAssessment> getTestsByJob(Long jobId) {
        return testAssessmentRepository.findByJobId(jobId);
    }

    public TestAssessment saveTest(TestAssessment test) {
        if (test.getQuestions() != null) {
            for (TestQuestion q : test.getQuestions()) {
                q.setTestAssessment(test);
            }
        }
        return testAssessmentRepository.save(test);
    }

    @Transactional
    public TestResultResponse evaluateAndSubmitTest(Long testId, TestSubmitRequest req) {
        TestAssessment test = getTestById(testId);
        Student student = studentRepository.findById(req.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + req.getStudentId()));

        Application application = null;
        if (req.getApplicationId() != null) {
            application = applicationRepository.findById(req.getApplicationId()).orElse(null);
        }

        List<TestQuestion> questions = testQuestionRepository.findByTestAssessmentId(testId);
        if (questions.isEmpty()) {
            questions = test.getQuestions();
        }

        int total = questions.size();
        int correctCount = 0;
        List<TestResultResponse.QuestionFeedback> feedbackList = new ArrayList<>();
        Map<Long, String> userAnswers = req.getAnswers();

        for (TestQuestion q : questions) {
            String selectedOption = userAnswers.get(q.getId());
            boolean isCorrect = selectedOption != null && selectedOption.trim().equalsIgnoreCase(q.getCorrectOption().trim());
            if (isCorrect) {
                correctCount++;
            }
            feedbackList.add(new TestResultResponse.QuestionFeedback(
                    q.getId(),
                    q.getQuestionText(),
                    selectedOption,
                    q.getCorrectOption(),
                    isCorrect,
                    q.getExplanation()
            ));
        }

        int scorePercentage = (total > 0) ? (int) Math.round(((double) correctCount / total) * 100) : 0;
        boolean passed = scorePercentage >= test.getPassingScore();

        // Save Attempt Record
        TestAttempt attempt = new TestAttempt(student, test, application, scorePercentage, correctCount, total, passed);
        testAttemptRepository.save(attempt);

        // Update application status if tied to an application
        if (application != null) {
            if (passed) {
                application.setStatus("TEST_CLEARED");
            } else {
                application.setStatus("REJECTED");
                application.setNotes("Assessment score (" + scorePercentage + "%) did not meet passing criteria (" + test.getPassingScore() + "%).");
            }
            applicationRepository.save(application);
        }

        TestResultResponse response = new TestResultResponse();
        response.setTestId(test.getId());
        response.setTestTitle(test.getTitle());
        response.setTotalQuestions(total);
        response.setCorrectCount(correctCount);
        response.setScorePercentage(scorePercentage);
        response.setPassingScore(test.getPassingScore());
        response.setPassed(passed);
        response.setFeedback(passed
                ? String.format("Congratulations! You passed with %d%% score.", scorePercentage)
                : String.format("Assessment not cleared. You scored %d%% (passing score: %d%%).", scorePercentage, test.getPassingScore()));
        response.setQuestionResults(feedbackList);

        return response;
    }

    public List<TestAttempt> getAttemptsByStudent(Long studentId) {
        return testAttemptRepository.findByStudentId(studentId);
    }
}
