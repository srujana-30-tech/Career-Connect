package com.careerconnect.model;

/**
 * Represents the category of a job or internship opportunity.
 *
 * // ADVANCED JAVA CONCEPT: Enum
 * Using an enum instead of raw Strings restricts job types to a fixed,
 * type-safe set of constants (INTERNSHIP, FULL_TIME, PART_TIME, REMOTE)
 * and prevents invalid values in models, validation, and search filtering.
 */
public enum JobType {
    INTERNSHIP("Internship"),
    FULL_TIME("Full Time"),
    PART_TIME("Part Time"),
    REMOTE("Remote");

    private final String displayName;

    JobType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Converts a user-supplied string (e.g., "internship", "full time", "FULL_TIME")
     * into a matching JobType enum constant.
     *
     * Returns null if the input is null, blank, or represents "ALL".
     * Throws IllegalArgumentException for unrecognized job types.
     */
    public static JobType fromString(String value) {
        if (value == null) {
            return null;
        }
        // ADVANCED JAVA CONCEPT: String Handling (trim, toUpperCase, equalsIgnoreCase)
        String cleaned = value.trim();
        if (cleaned.isEmpty() || cleaned.equalsIgnoreCase("ALL")) {
            return null;
        }

        String normalized = cleaned.toUpperCase().replace("-", "_").replace(" ", "_");
        for (JobType type : JobType.values()) {
            if (type.name().equalsIgnoreCase(normalized)
                    || type.getDisplayName().equalsIgnoreCase(cleaned)) {
                return type;
            }
        }
        throw new IllegalArgumentException(
                "Invalid job type: '" + cleaned + "'. Allowed values: INTERNSHIP, FULL_TIME, PART_TIME, REMOTE.");
    }
}
