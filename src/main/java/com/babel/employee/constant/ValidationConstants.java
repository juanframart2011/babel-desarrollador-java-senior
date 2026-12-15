package com.babel.employee.constant;

/**
 * Data validation limits and messages shared by DTOs, entity mapping and database schema.
 */
public final class ValidationConstants {

    public static final int NAME_MAX_LENGTH = 50;
    public static final int POSITION_MAX_LENGTH = 100;
    public static final int SEARCH_MAX_LENGTH = 100;
    public static final int MIN_AGE = 18;
    public static final int MAX_AGE = 100;

    /** Letters (including accents), spaces, apostrophes and hyphens. */
    public static final String NAME_REGEX = "^[\\p{L}][\\p{L} '\\-]*$";

    public static final String NAME_REQUIRED = "must not be blank";
    public static final String NAME_INVALID = "must contain only letters, spaces, apostrophes or hyphens";
    public static final String AGE_RANGE = "must be between " + MIN_AGE + " and " + MAX_AGE;
    public static final String BIRTH_DATE_PAST = "must be a past date with format dd-MM-yyyy";

    private ValidationConstants() {
    }
}
