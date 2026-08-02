package org.conquestPlugins.conquestMMO.skillsHandler.milestoneModels;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * 🏃	AgilityMilestones
 * Stores the configured Agility milestone progression and rewards.
 * <p>
 * Values are loaded from SkillsConfiguration/Agility.yml.
 * Each configured reward represents the total effect active at that
 * milestone, not an amount added to all previous rewards.
 */
public final class AgilityMilestones extends SkillMilestones {

    private final NavigableMap<Integer, AgilityMilestoneReward> rewards;

    /**
     * Creates an Agility milestone model from a completed builder.
     */
    private AgilityMilestones(
            int minimumLevel,
            int maximumLevel,
            NavigableMap<Integer, AgilityMilestoneReward> rewards
    ) {
        super(
                minimumLevel,
                maximumLevel,
                extractMilestoneLevels(rewards)
        );

        this.rewards = Collections.unmodifiableNavigableMap(
                new TreeMap<>(rewards)
        );
    }

    /**
     * Creates a builder used by Agility.yml loading logic.
     *
     * @param minimumLevel configured minimum Agility level
     * @param maximumLevel configured maximum Agility level
     * @return new Agility milestone builder
     */
    public static Builder builder(
            int minimumLevel,
            int maximumLevel
    ) {
        return new Builder(
                minimumLevel,
                maximumLevel
        );
    }

    /**
     * Gets the active movement increase percentage.
     *
     * @param effectiveLevel effective Agility level
     * @return total movement increase percentage
     */
    public double getMovementIncreasePercent(
            int effectiveLevel
    ) {
        return getRewardForLevel(effectiveLevel)
                .movementIncreasePercent;
    }

    /**
     * Gets the active movement multiplier.
     *
     * @param effectiveLevel effective Agility level
     * @return movement multiplier
     */
    public double getMovementMultiplier(
            int effectiveLevel
    ) {
        return getRewardForLevel(effectiveLevel)
                .getMovementMultiplier();
    }

    /**
     * Gets the active fall-damage reduction percentage.
     *
     * @param effectiveLevel effective Agility level
     * @return total fall-damage reduction percentage
     */
    public double getFallDamageReductionPercent(
            int effectiveLevel
    ) {
        return getRewardForLevel(effectiveLevel)
                .fallDamageReductionPercent;
    }

    /**
     * Gets the active fall-damage multiplier.
     *
     * @param effectiveLevel effective Agility level
     * @return fall-damage multiplier
     */
    public double getFallDamageMultiplier(
            int effectiveLevel
    ) {
        return getRewardForLevel(effectiveLevel)
                .getFallDamageMultiplier();
    }

    /**
     * Gets the exact movement increase configured at a milestone.
     *
     * @param milestoneLevel exact milestone level
     * @return configured movement increase percentage
     */
    public double getMilestoneMovementIncreasePercent(
            int milestoneLevel
    ) {
        return getExactReward(milestoneLevel)
                .movementIncreasePercent;
    }

    /**
     * Gets the exact fall-damage reduction configured at a milestone.
     *
     * @param milestoneLevel exact milestone level
     * @return configured fall-damage reduction percentage
     */
    public double getMilestoneFallDamageReductionPercent(
            int milestoneLevel
    ) {
        return getExactReward(milestoneLevel)
                .fallDamageReductionPercent;
    }

    /**
     * Gets the reward configured at an exact milestone.
     */
    private AgilityMilestoneReward getExactReward(
            int milestoneLevel
    ) {
        validateLevel(milestoneLevel);

        AgilityMilestoneReward reward =
                rewards.get(milestoneLevel);

        if (reward == null) {
            throw new IllegalArgumentException(
                    milestoneLevel
                            + " is not an Agility milestone."
            );
        }

        return reward;
    }

    /**
     * Gets the highest configured reward reached by an effective level.
     * <p>
     * Effective levels are clamped to the configured Agility level bounds.
     * Before the first milestone, a neutral reward is returned.
     */
    private AgilityMilestoneReward getRewardForLevel(
            int effectiveLevel
    ) {
        int clampedLevel = clampLevel(
                effectiveLevel
        );

        var rewardEntry =
                rewards.floorEntry(clampedLevel);

        if (rewardEntry == null) {
            return AgilityMilestoneReward.neutral(
                    getMinimumLevel()
            );
        }

        return rewardEntry.getValue();
    }

    /**
     * Extracts milestone levels from configured reward entries.
     */
    private static List<Integer> extractMilestoneLevels(
            NavigableMap<Integer, AgilityMilestoneReward> rewards
    ) {
        if (rewards == null || rewards.isEmpty()) {
            throw new IllegalArgumentException(
                    "Agility rewards cannot be null or empty."
            );
        }

        return List.copyOf(
                new ArrayList<>(rewards.keySet())
        );
    }

    /**
     * 🧱	Builder
     * Builds Agility milestone rewards without exposing the private
     * reward implementation outside this class.
     */
    public static final class Builder {

        private final int minimumLevel;
        private final int maximumLevel;

        private final NavigableMap<Integer, AgilityMilestoneReward> rewards =
                new TreeMap<>();

        private Builder(
                int minimumLevel,
                int maximumLevel
        ) {
            validateLevelBounds(
                    minimumLevel,
                    maximumLevel
            );

            this.minimumLevel = minimumLevel;
            this.maximumLevel = maximumLevel;
        }

        /**
         * Adds one explicitly configured Agility milestone reward.
         *
         * @param level milestone level
         * @param movementIncreasePercent total movement increase percentage
         * @param fallDamageReductionPercent total fall-damage reduction percentage
         * @return this builder
         */
        public Builder addMilestone(
                int level,
                double movementIncreasePercent,
                double fallDamageReductionPercent
        ) {
            if (level <= minimumLevel
                    || level > maximumLevel) {

                throw new IllegalArgumentException(
                        "Agility milestone "
                                + level
                                + " must be greater than "
                                + minimumLevel
                                + " and no greater than "
                                + maximumLevel
                                + "."
                );
            }

            AgilityMilestoneReward reward =
                    new AgilityMilestoneReward(
                            level,
                            movementIncreasePercent,
                            fallDamageReductionPercent
                    );

            AgilityMilestoneReward previous =
                    rewards.putIfAbsent(
                            level,
                            reward
                    );

            if (previous != null) {
                throw new IllegalArgumentException(
                        "Duplicate Agility milestone reward at level "
                                + level
                                + "."
                );
            }

            return this;
        }

        /**
         * Creates the immutable Agility milestone model.
         *
         * @return configured Agility milestones
         */
        public AgilityMilestones build() {
            if (rewards.isEmpty()) {
                throw new IllegalStateException(
                        "At least one Agility milestone reward is required."
                );
            }

            return new AgilityMilestones(
                    minimumLevel,
                    maximumLevel,
                    rewards
            );
        }

        /**
         * Validates builder level bounds before rewards are added.
         */
        private static void validateLevelBounds(
                int minimumLevel,
                int maximumLevel
        ) {
            if (minimumLevel < 0) {
                throw new IllegalArgumentException(
                        "minimumLevel cannot be negative."
                );
            }

            if (maximumLevel <= minimumLevel) {
                throw new IllegalArgumentException(
                        "maximumLevel must be greater than minimumLevel."
                );
            }
        }
    }

    /**
     * 🏆	AgilityMilestoneReward
     * Stores the total Agility effects active at one milestone.
     */
    private static final class AgilityMilestoneReward {

        private final int level;
        private final double movementIncreasePercent;
        private final double fallDamageReductionPercent;

        private AgilityMilestoneReward(
                int level,
                double movementIncreasePercent,
                double fallDamageReductionPercent
        ) {
            this.level = level;

            this.movementIncreasePercent =
                    validatePercentage(
                            movementIncreasePercent,
                            "movementIncreasePercent",
                            false
                    );

            this.fallDamageReductionPercent =
                    validatePercentage(
                            fallDamageReductionPercent,
                            "fallDamageReductionPercent",
                            true
                    );
        }

        /**
         * Creates the neutral reward used before the first milestone.
         */
        private static AgilityMilestoneReward neutral(
                int level
        ) {
            return new AgilityMilestoneReward(
                    level,
                    0.0D,
                    0.0D
            );
        }

        /**
         * Converts the movement percentage into a multiplier.
         */
        private double getMovementMultiplier() {
            return 1.0D
                    + movementIncreasePercent / 100.0D;
        }

        /**
         * Converts the reduction percentage into a damage multiplier.
         */
        private double getFallDamageMultiplier() {
            return Math.max(
                    0.0D,
                    1.0D
                            - fallDamageReductionPercent / 100.0D
            );
        }

        /**
         * Validates a configured percentage.
         */
        private static double validatePercentage(
                double value,
                String fieldName,
                boolean maximumOneHundred
        ) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(
                        fieldName + " must be finite."
                );
            }

            if (value < 0.0D) {
                throw new IllegalArgumentException(
                        fieldName + " cannot be negative."
                );
            }

            if (maximumOneHundred
                    && value > 100.0D) {

                throw new IllegalArgumentException(
                        fieldName + " cannot exceed 100."
                );
            }

            return value;
        }
    }
}