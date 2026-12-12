package com.codehuntx.repository;

import com.codehuntx.model.SolutionVideo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SolutionVideoRepository extends MongoRepository<SolutionVideo, String> {
    Optional<SolutionVideo> findByProblemId(String problemId);
    Optional<SolutionVideo> findByProblemIdAndUserIdAndCloudinaryPublicId(String problemId, String userId, String cloudinaryPublicId);
    Optional<SolutionVideo> deleteByProblemId(String problemId);
}
