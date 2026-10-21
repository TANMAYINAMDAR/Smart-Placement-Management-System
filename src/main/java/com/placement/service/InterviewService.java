package com.placement.service;

import com.placement.dto.InterviewResultRequest;
import com.placement.dto.InterviewScheduleRequest;
import com.placement.exception.ResourceNotFoundException;
import com.placement.model.Application;
import com.placement.model.Interview;
import com.placement.model.Student;
import com.placement.repository.ApplicationRepository;
import com.placement.repository.InterviewRepository;
import com.placement.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InterviewService {

    @Autowired
    private InterviewRepository interviewRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Transactional
    public Interview scheduleInterview(InterviewScheduleRequest req) {
        Application application = applicationRepository.findById(req.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + req.getApplicationId()));

        Interview interview = new Interview(
                application,
                (req.getRoundName() != null) ? req.getRoundName() : "Technical Round",
                req.getInterviewDate(),
                req.getInterviewTime(),
                req.getMode(),
                req.getMeetingLinkOrVenue(),
                req.getInterviewerName()
        );

        // Advance application status to INTERVIEW_SCHEDULED
        application.setStatus("INTERVIEW_SCHEDULED");
        applicationRepository.save(application);

        return interviewRepository.save(interview);
    }

    public List<Interview> getInterviewsByStudent(Long studentId) {
        return interviewRepository.findByApplicationStudentId(studentId);
    }

    public List<Interview> getInterviewsByJob(Long jobId) {
        return interviewRepository.findByApplicationJobId(jobId);
    }

    public List<Interview> getInterviewsByRecruiterEmail(String email) {
        return interviewRepository.findByApplicationJobCompanyRecruiterEmail(email);
    }

    public Interview getInterviewById(Long id) {
        return interviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found with id: " + id));
    }

    @Transactional
    public Interview recordInterviewResult(Long id, InterviewResultRequest req) {
        Interview interview = getInterviewById(id);
        interview.setResult(req.getResult().toUpperCase());
        interview.setStatus("COMPLETED");

        if (req.getFeedback() != null) {
            interview.setFeedback(req.getFeedback());
        }

        if (req.isUpdateApplicationStatus()) {
            Application application = interview.getApplication();
            if ("SELECTED".equalsIgnoreCase(req.getResult())) {
                application.setStatus("SELECTED");
                application.setNotes("Selected in " + interview.getRoundName() + ". Feedback: " + req.getFeedback());

                // Update student placement status
                Student student = application.getStudent();
                student.setPlacementStatus("PLACED");
                if (application.getJob() != null && application.getJob().getCompany() != null) {
                    student.setSelectedCompany(application.getJob().getCompany().getName());
                    student.setPackageLpa(application.getJob().getSalary());
                }
                studentRepository.save(student);
            } else if ("REJECTED".equalsIgnoreCase(req.getResult())) {
                application.setStatus("REJECTED");
                application.setNotes("Interview result: Not selected. Feedback: " + req.getFeedback());
            }
            applicationRepository.save(application);
        }

        return interviewRepository.save(interview);
    }

    public void cancelInterview(Long id) {
        Interview interview = getInterviewById(id);
        interview.setStatus("CANCELLED");
        interviewRepository.save(interview);
    }
}
