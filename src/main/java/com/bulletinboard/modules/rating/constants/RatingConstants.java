package com.bulletinboard.modules.rating.constants;

public final class RatingConstants {

    private RatingConstants() {
    }

    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;
    public static final double DEFAULT_RATING = 0.0;

    public static final String RATING_TYPE_SELLER = "SELLER";
    public static final String RATING_TYPE_BULLETIN = "BULLETIN";

    public static final String REVIEW_STATUS_PENDING = "PENDING";
    public static final String REVIEW_STATUS_APPROVED = "APPROVED";
    public static final String REVIEW_STATUS_REJECTED = "REJECTED";
}