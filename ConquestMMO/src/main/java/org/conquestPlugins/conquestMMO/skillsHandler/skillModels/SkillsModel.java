package org.conquestPlugins.conquestMMO.skillsHandler.skillModels;

import org.conquestPlugins.conquestMMO.skillsHandler.SkillType;
import org.conquestPlugins.conquestMMO.skillsHandler.milestoneModels.SkillMilestones;

import java.util.List;
import java.util.Objects;

/**
 * 📈	SkillsModel
 * Base model storing a player's progression for one ConquestMMO skill.
 * <p>
 * This model handles shared level changes and detects configured
 * milestones crossed while leveling. Concrete skills provide their
 * own YAML-backed milestone model and gameplay effect methods.
 */
public abstract class SkillsModel {

    private final SkillType skillType;
    private final SkillMilestones skillMilestones;

    private int level;

    /**
     * Creates a skill at its configured minimum level.
     *
     * @param skillType skill represented by this model
     * @param skillMilestones configured milestone progression
     */
    protected SkillsModel(
            SkillType skillType,
            SkillMilestones skillMilestones
    ) {
        this(
                skillType,
                requireMilestones(skillMilestones),
                skillMilestones.getMinimumLevel()
        );
    }

    /**
     * Creates a skill at the supplied level.
     *
     * @param skillType skill represented by this model
     * @param skillMilestones configured milestone progression
     * @param level initial skill level
     */
    protected SkillsModel(
            SkillType skillType,
            SkillMilestones skillMilestones,
            int level
    ) {
        this.skillType = Objects.requireNonNull(
                skillType,
                "skillType cannot be null."
        );

        this.skillMilestones = Objects.requireNonNull(
                skillMilestones,
                "skillMilestones cannot be null."
        );

        this.level = validateLevel(level);
    }

    /**
     * Gets the represented skill type.
     *
     * @return skill type
     */
    public final SkillType getSkillType() {
        return skillType;
    }

    /**
     * Gets the configured milestone progression.
     *
     * @return skill milestones
     */
    public final SkillMilestones getSkillMilestones() {
        return skillMilestones;
    }

    /**
     * Gets the player's actual skill level.
     *
     * @return actual skill level
     */
    public final int getLevel() {
        return level;
    }

    /**
     * Sets the player's actual skill level directly.
     * <p>
     * Intended primarily for loading saved player data. Use
     * {@link #increaseLevel(int)} during normal progression so newly
     * reached milestones are returned to the caller.
     *
     * @param level new actual skill level
     */
    public final void setLevel(int level) {
        this.level = validateLevel(level);
    }

    /**
     * Increases the player's skill level and reports every milestone crossed.
     * <p>
     * The resulting level is capped at the configured maximum level.
     *
     * @param amount number of levels to add
     * @return immutable list of newly reached milestone levels
     */
    public final List<Integer> increaseLevel(int amount) {
        validateAmount(amount);

        if (amount == 0 || isMaxLevel()) {
            return List.of();
        }

        int previousLevel = level;

        level = skillMilestones.clampLevel(
                safeAdd(
                        level,
                        amount
                )
        );

        return skillMilestones.getReachedMilestones(
                previousLevel,
                level
        );
    }

    /**
     * Decreases the player's skill level.
     * <p>
     * The resulting level cannot fall below the configured minimum level.
     *
     * @param amount number of levels to remove
     */
    public final void decreaseLevel(int amount) {
        validateAmount(amount);

        if (amount == 0 || isMinimumLevel()) {
            return;
        }

        level = skillMilestones.clampLevel(
                safeSubtract(
                        level,
                        amount
                )
        );
    }

    /**
     * Checks whether the skill is at its configured maximum level.
     *
     * @return true when at maximum level
     */
    public final boolean isMaxLevel() {
        return level >= skillMilestones.getMaximumLevel();
    }

    /**
     * Checks whether the skill is at its configured minimum level.
     *
     * @return true when at minimum level
     */
    public final boolean isMinimumLevel() {
        return level <= skillMilestones.getMinimumLevel();
    }

    /**
     * Checks whether the actual level is an exact milestone.
     *
     * @return true when the current level is a milestone
     */
    public final boolean isAtMilestone() {
        return skillMilestones.isMilestone(level);
    }

    /**
     * Gets the highest milestone reached by the actual level.
     *
     * @return current milestone
     */
    public final int getCurrentMilestone() {
        return skillMilestones.getCurrentMilestone(level);
    }

    /**
     * Gets the previous milestone relative to the actual level.
     *
     * @return previous milestone
     */
    public final int getPreviousMilestone() {
        return skillMilestones.getPreviousMilestone(level);
    }

    /**
     * Gets the next milestone after the actual level.
     *
     * @return next milestone, or {@code -1} when none remains
     */
    public final int getNextMilestone() {
        return skillMilestones.getNextMilestone(level);
    }

    /**
     * Gets the levels remaining until the next milestone.
     *
     * @return remaining levels, or {@code 0} when none remains
     */
    public final int getLevelsUntilNextMilestone() {
        return skillMilestones.getLevelsUntilNextMilestone(level);
    }

    /**
     * Gets the number of milestones unlocked by the actual level.
     *
     * @return unlocked milestone count
     */
    public final int getUnlockedMilestoneCount() {
        return skillMilestones.getUnlockedMilestoneCount(level);
    }

    /**
     * Gets the highest milestone reached by an effective skill level.
     * <p>
     * Effective levels are clamped to the configured skill bounds.
     *
     * @param effectiveLevel species-adjusted effective level
     * @return effective milestone
     */
    public final int getEffectiveMilestone(
            int effectiveLevel
    ) {
        return skillMilestones.getCurrentMilestone(
                skillMilestones.clampLevel(effectiveLevel)
        );
    }

    /**
     * Gets the number of milestones unlocked by an effective level.
     *
     * @param effectiveLevel species-adjusted effective level
     * @return unlocked effective milestone count
     */
    public final int getUnlockedMilestoneCount(
            int effectiveLevel
    ) {
        return skillMilestones.getUnlockedMilestoneCount(
                skillMilestones.clampLevel(effectiveLevel)
        );
    }

    /**
     * Gets the configured minimum level.
     *
     * @return minimum level
     */
    public final int getMinimumLevel() {
        return skillMilestones.getMinimumLevel();
    }

    /**
     * Gets the configured maximum level.
     *
     * @return maximum level
     */
    public final int getMaximumLevel() {
        return skillMilestones.getMaximumLevel();
    }

    /**
     * Validates an actual skill level.
     */
    private int validateLevel(int level) {
        if (level < skillMilestones.getMinimumLevel()
                || level > skillMilestones.getMaximumLevel()) {

            throw new IllegalArgumentException(
                    skillType
                            + " level must be between "
                            + skillMilestones.getMinimumLevel()
                            + " and "
                            + skillMilestones.getMaximumLevel()
                            + "."
            );
        }

        return level;
    }

    /**
     * Validates a level-change amount.
     */
    private static void validateAmount(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException(
                    "amount cannot be negative."
            );
        }
    }

    /**
     * Safely adds two integer values without overflowing.
     */
    private static int safeAdd(
            int value,
            int amount
    ) {
        long result = (long) value + amount;

        return result > Integer.MAX_VALUE
                ? Integer.MAX_VALUE
                : (int) result;
    }

    /**
     * Safely subtracts an amount without overflowing.
     */
    private static int safeSubtract(
            int value,
            int amount
    ) {
        long result = (long) value - amount;

        return result < Integer.MIN_VALUE
                ? Integer.MIN_VALUE
                : (int) result;
    }

    /**
     * Ensures milestone configuration is available before delegation.
     */
    private static SkillMilestones requireMilestones(
            SkillMilestones skillMilestones
    ) {
        return Objects.requireNonNull(
                skillMilestones,
                "skillMilestones cannot be null."
        );
    }
}