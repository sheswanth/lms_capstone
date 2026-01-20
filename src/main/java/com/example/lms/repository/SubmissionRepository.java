
package com.example.lms.repository;

import com.example.lms.model.Submission;
import com.example.lms.model.Assignment;
import com.example.lms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssignmentId(Long assignmentId);
    List<Submission> findByStudentId(Long studentId);
    boolean existsByStudentIdAndAssignmentId(Long studentId, Long assignmentId);
}
