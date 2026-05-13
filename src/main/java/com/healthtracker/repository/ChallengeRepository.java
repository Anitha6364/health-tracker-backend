package com.healthtracker.repository;

import com.healthtracker.model.Challenge;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface ChallengeRepository extends MongoRepository<Challenge, String> {
    List<Challenge> findByIsPublic(Boolean isPublic);

    @Query("{'participants.userId': ?0}")
    List<Challenge> findByParticipantUserId(String userId);
}
