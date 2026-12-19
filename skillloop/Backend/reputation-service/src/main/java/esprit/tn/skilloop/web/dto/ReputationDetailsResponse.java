package esprit.tn.skilloop.web.dto;

import esprit.tn.skilloop.domain.ReputationLevel;

import java.time.LocalDateTime;
import java.util.List;

public record ReputationDetailsResponse(
        String userId,
        double averageRating,
        int reviewsCount,
        int completedSessions,
        int score,
        ReputationLevel level,
        LocalDateTime updatedAt,
        List<Review> reviews) {

    public record Review(
            String id,
            String sessionId,
            String authorId,
            int rating,
            String comment,
            LocalDateTime createdAt) {
    }
}
