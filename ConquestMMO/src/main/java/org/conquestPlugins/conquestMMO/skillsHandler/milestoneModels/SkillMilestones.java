package org.conquestPlugins.conquestMMO.skillsHandler.milestoneModels;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 🏆	SkillMilestones
 * Generic milestone progression shared by every ConquestMMO skill.
 * <p>
 * Concrete milestone classes supply their own configured milestone
 * levels and reward data loaded from the matching skill YAML file.
 */
public abstract class SkillMilestones {

    private final int minimumLevel;
    private final int maximumLevel;
    private final List<Integer> milestones;

    /**
     * Creates a configured milestone progression.
     *
     * @param minimumLevel lowest valid skill level
     * @param maximumLevel highest valid skill level
     * @param milestones configured milestone levels
     */
    protected SkillMilestones(
            int minimumLevel,
            int maximumLevel,
            List<Integer> milestones
    ) {
        validateLevelBounds(
                minimumLevel,
                maximumLevel
        );

        this.minimumLevel = minimumLevel;
        this.maximumLevel = maximumLevel;
        this.milestones = validateMilestones(
                milestones,
                minimumLevel,
                maximumLevel
        );
    }

    /**
     * Gets the minimum valid skill level.
     *
     * @return minimum level
     */
    public final int getMinimumLevel() {
        return minimumLevel;
    }

    /**
     * Gets the maximum valid skill level.
     *
     * @return maximum level
     */
    public final int getMaximumLevel() {
        return maximumLevel;
    }

    /**
     * Gets every configured milestone level.
     *
     * @return immutable ordered milestone list
     */
    public final List<Integer> getMilestones() {
        return milestones;
    }

    /**
     * Checks whether a level is an exact milestone.
     *
     * @param level level being checked
     * @return true when the level is a milestone
     */
    public final boolean isMilestone(int level) {
        validateLevel(level);

        return Collections.binarySearch(
                milestones,
                level
        ) >= 0;
    }

    /**
     * Gets the highest milestone reached by a level.
     *
     * @param currentLevel current skill level
     * @return highest reached milestone, or the minimum level when none is reached
     */
    public final int getCurrentMilestone(
            int currentLevel
    ) {
        validateLevel(currentLevel);

        int index = Collections.binarySearch(
                milestones,
                currentLevel
        );

        if (index >= 0) {
            return milestones.get(index);
        }

        int insertionPoint = -index - 1;

        if (insertionPoint == 0) {
            return minimumLevel;
        }

        return milestones.get(insertionPoint - 1);
    }

    /**
     * Gets the milestone immediately before the supplied level.
     *
     * @param currentLevel current skill level
     * @return previous milestone, or the minimum level when none exists
     */
    public final int getPreviousMilestone(
            int currentLevel
    ) {
        validateLevel(currentLevel);

        int index = Collections.binarySearch(
                milestones,
                currentLevel
        );

        int previousIndex = index >= 0
                ? index - 1
                : (-index - 1) - 1;

        if (previousIndex < 0) {
            return minimumLevel;
        }

        return milestones.get(previousIndex);
    }

    /**
     * Gets the next milestone after the supplied level.
     *
     * @param currentLevel current skill level
     * @return next milestone, or {@code -1} when none remains
     */
    public final int getNextMilestone(
            int currentLevel
    ) {
        validateLevel(currentLevel);

        int index = Collections.binarySearch(
                milestones,
                currentLevel
        );

        int nextIndex = index >= 0
                ? index + 1
                : -index - 1;

        if (nextIndex >= milestones.size()) {
            return -1;
        }

        return milestones.get(nextIndex);
    }

    /**
     * Gets the number of milestones unlocked at a level.
     *
     * @param currentLevel current skill level
     * @return unlocked milestone count
     */
    public final int getUnlockedMilestoneCount(
            int currentLevel
    ) {
        validateLevel(currentLevel);

        int index = Collections.binarySearch(
                milestones,
                currentLevel
        );

        return index >= 0
                ? index + 1
                : -index - 1;
    }

    /**
     * Gets every milestone crossed between two levels.
     * <p>
     * The previous level is exclusive and the new level is inclusive.
     *
     * @param previousLevel level before progression
     * @param newLevel resulting level
     * @return immutable list of crossed milestone levels
     */
    public final List<Integer> getReachedMilestones(
            int previousLevel,
            int newLevel
    ) {
        validateLevel(previousLevel);
        validateLevel(newLevel);

        if (newLevel < previousLevel) {
            throw new IllegalArgumentException(
                    "newLevel cannot be lower than previousLevel."
            );
        }

        if (newLevel == previousLevel) {
            return List.of();
        }

        List<Integer> reachedMilestones =
                new ArrayList<>();

        for (int milestone : milestones) {
            if (milestone > newLevel) {
                break;
            }

            if (milestone > previousLevel) {
                reachedMilestones.add(milestone);
            }
        }

        return List.copyOf(reachedMilestones);
    }

    /**
     * Gets the number of levels remaining until the next milestone.
     *
     * @param currentLevel current skill level
     * @return levels remaining, or {@code 0} when none remains
     */
    public final int getLevelsUntilNextMilestone(
            int currentLevel
    ) {
        int nextMilestone =
                getNextMilestone(currentLevel);

        if (nextMilestone == -1) {
            return 0;
        }

        return nextMilestone - currentLevel;
    }

    /**
     * Clamps any level into this skill's configured bounds.
     *
     * @param level level being clamped
     * @return valid clamped level
     */
    public final int clampLevel(int level) {
        return Math.max(
                minimumLevel,
                Math.min(
                        maximumLevel,
                        level
                )
        );
    }

    /**
     * Validates a level against this skill's configured bounds.
     *
     * @param level level being validated
     */
    protected final void validateLevel(int level) {
        if (level < minimumLevel
                || level > maximumLevel) {

            throw new IllegalArgumentException(
                    "level must be between "
                            + minimumLevel
                            + " and "
                            + maximumLevel
                            + "."
            );
        }
    }

    /**
     * Validates configured level bounds.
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

    /**
     * Validates, sorts, and copies configured milestone levels.
     */
    private static List<Integer> validateMilestones(
            List<Integer> milestones,
            int minimumLevel,
            int maximumLevel
    ) {
        Objects.requireNonNull(
                milestones,
                "milestones cannot be null."
        );

        if (milestones.isEmpty()) {
            throw new IllegalArgumentException(
                    "milestones cannot be empty."
            );
        }

        List<Integer> validatedMilestones =
                new ArrayList<>(milestones.size());

        Set<Integer> uniqueMilestones =
                new HashSet<>();

        for (Integer milestone : milestones) {
            if (milestone == null) {
                throw new IllegalArgumentException(
                        "milestones cannot contain null values."
                );
            }

            if (milestone <= minimumLevel
                    || milestone > maximumLevel) {

                throw new IllegalArgumentException(
                        "Milestone "
                                + milestone
                                + " must be greater than "
                                + minimumLevel
                                + " and no greater than "
                                + maximumLevel
                                + "."
                );
            }

            if (!uniqueMilestones.add(milestone)) {
                throw new IllegalArgumentException(
                        "Duplicate milestone level: "
                                + milestone
                                + "."
                );
            }

            validatedMilestones.add(milestone);
        }

        Collections.sort(validatedMilestones);

        return List.copyOf(validatedMilestones);
    }
}