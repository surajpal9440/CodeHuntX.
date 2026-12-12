package com.codehuntx.repository;

import com.codehuntx.model.Submission;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubmissionRepository extends MongoRepository<Submission, String> {
    List<Submission> findByUserIdAndProblemIdOrderByCreatedAtDesc(String userId, String problemId);
    void deleteByUserId(String userId);
}
