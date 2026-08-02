package org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler;

/**
 * 🛡️	AttributeValidator
 * Provides shared validation and calculations for species attributes.
 */
public final class AttributeValidator {

    private AttributeValidator() {
        // Utility class — prevent instantiation
    }

    /**
     * Validates a species multiplier.
     *
     * @param multiplier multiplier being validated
     * @param fieldName  name of the associated attribute
     * @return validated multiplier
     */
    public static double validateMultiplier(
            double multiplier,
            String fieldName
    ) {
        validateFieldName(fieldName);

        if (!Double.isFinite(multiplier)) {
            throw new IllegalArgumentException(
                    fieldName + " must be a finite number."
            );
        }

        if (multiplier <= 0.0D) {
            throw new IllegalArgumentException(
                    fieldName + " must be greater than 0."
            );
        }

        return multiplier;
    }

    /**
     * Calculates a whole effective skill level.
     * <p>
     * Partial effective levels are rounded down.
     *
     * @param level      player's actual skill level
     * @param multiplier species multiplier applied to the skill
     * @return whole effective skill level
     */
    public static int calculateEffectiveLevel(
            int level,
            double multiplier
    ) {
        validateLevel(level);
        validateMultiplier(multiplier, "multiplier");

        return (int) Math.floor(level * multiplier);
    }

    /**
     * Calculates a precise effective skill level.
     *
     * @param level      player's actual skill level
     * @param multiplier species multiplier applied to the skill
     * @return precise effective skill level
     */
    public static double calculateEffectiveLevel(
            double level,
            double multiplier
    ) {
        validateLevel(level);
        validateMultiplier(multiplier, "multiplier");

        return level * multiplier;
    }

    /**
     * Validates a whole skill level.
     *
     * @param level skill level being validated
     * @return validated skill level
     */
    public static int validateLevel(int level) {
        if (level < 0) {
            throw new IllegalArgumentException(
                    "level cannot be negative."
            );
        }

        return level;
    }

    /**
     * Validates a precise skill level.
     *
     * @param level skill level being validated
     * @return validated skill level
     */
    public static double validateLevel(double level) {
        if (!Double.isFinite(level)) {
            throw new IllegalArgumentException(
                    "level must be a finite number."
            );
        }

        if (level < 0.0D) {
            throw new IllegalArgumentException(
                    "level cannot be negative."
            );
        }

        return level;
    }

    /**
     * Validates an attribute field name.
     *
     * @param fieldName field name being validated
     */
    private static void validateFieldName(String fieldName) {
        if (fieldName == null || fieldName.isBlank()) {
            throw new IllegalArgumentException(
                    "fieldName cannot be null or blank."
            );
        }
    }
}