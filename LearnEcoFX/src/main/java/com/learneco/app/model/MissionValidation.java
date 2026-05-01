package com.learneco.app.model;

import com.learneco.app.model.enums.MissionStatus;

import java.time.LocalDateTime;

/**
 * Demande de validation d'une mission enfant, relue ensuite par un adulte.
 */
public class MissionValidation {
    private final long id;
    private final long missionId;
    private final long childProfileId;
    private final MissionStatus status;
    private final LocalDateTime requestedAt;
    private final LocalDateTime reviewedAt;
    private final Long reviewedByUserId;
    private final String note;

    public MissionValidation(long id,
                             long missionId,
                             long childProfileId,
                             MissionStatus status,
                             LocalDateTime requestedAt,
                             LocalDateTime reviewedAt,
                             Long reviewedByUserId,
                             String note) {
        this.id = id;
        this.missionId = missionId;
        this.childProfileId = childProfileId;
        this.status = status;
        this.requestedAt = requestedAt;
        this.reviewedAt = reviewedAt;
        this.reviewedByUserId = reviewedByUserId;
        this.note = note;
    }

    public long getId() {
        return id;
    }

    public long getMissionId() {
        return missionId;
    }

    public long getChildProfileId() {
        return childProfileId;
    }

    public MissionStatus getStatus() {
        return status;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public Long getReviewedByUserId() {
        return reviewedByUserId;
    }

    public String getNote() {
        return note;
    }
}
