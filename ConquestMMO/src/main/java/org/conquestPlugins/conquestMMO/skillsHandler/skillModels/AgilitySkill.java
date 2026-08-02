package org.conquestPlugins.conquestMMO.skillsHandler.skillModels;

import org.conquestPlugins.conquestMMO.skillsHandler.SkillType;
import org.conquestPlugins.conquestMMO.skillsHandler.milestoneModels.AgilityMilestones;

/**
 * 🏃	AgilitySkill
 * Represents a player's Agility progression and resolves configured
 * Agility effects for a species-adjusted effective level.
 * <p>
 * Agility affects A, S, D, S + A, S + D movement and fall damage.
 * Forward movement remains the responsibility of the Speed skill.
 */
public final class AgilitySkill extends SkillsModel {

    /**
     * Creates Agility at its configured minimum level.
     *
     * @param agilityMilestones loaded Agility milestone configuration
     */
    public AgilitySkill(
            AgilityMilestones agilityMilestones
    ) {
        super(
                SkillType.AGILITY,
                agilityMilestones
        );
    }

    /**
     * Creates Agility at a supplied saved level.
     *
     * @param agilityMilestones loaded Agility milestone configuration
     * @param level initial actual Agility level
     */
    public AgilitySkill(
            AgilityMilestones agilityMilestones,
            int level
    ) {
        super(
                SkillType.AGILITY,
                agilityMilestones,
                level
        );
    }

    /**
     * Gets the configured Agility milestone model.
     *
     * @return Agility milestones
     */
    public AgilityMilestones getAgilityMilestones() {
        return (AgilityMilestones) getSkillMilestones();
    }

    /**
     * Gets the configured movement increase percentage for an effective level.
     *
     * @param effectiveLevel species-adjusted effective Agility level
     * @return total movement increase percentage
     */
    public double getMovementIncreasePercent(
            int effectiveLevel
    ) {
        return getAgilityMilestones().getMovementIncreasePercent(
                effectiveLevel
        );
    }

    /**
     * Gets the configured movement multiplier for an effective level.
     *
     * @param effectiveLevel species-adjusted effective Agility level
     * @return movement multiplier
     */
    public double getMovementMultiplier(
            int effectiveLevel
    ) {
        return getAgilityMilestones().getMovementMultiplier(
                effectiveLevel
        );
    }

    /**
     * Applies configured Agility movement to a base movement value.
     *
     * @param baseMovement original movement value
     * @param effectiveLevel species-adjusted effective Agility level
     * @return modified movement value
     */
    public double applyMovementIncrease(
            double baseMovement,
            int effectiveLevel
    ) {
        validateNonNegative(
                baseMovement,
                "baseMovement"
        );

        return baseMovement
                * getMovementMultiplier(effectiveLevel);
    }

    /**
     * Gets the configured fall-damage reduction percentage.
     *
     * @param effectiveLevel species-adjusted effective Agility level
     * @return total fall-damage reduction percentage
     */
    public double getFallDamageReductionPercent(
            int effectiveLevel
    ) {
        return getAgilityMilestones().getFallDamageReductionPercent(
                effectiveLevel
        );
    }

    /**
     * Gets the configured fall-damage multiplier.
     *
     * @param effectiveLevel species-adjusted effective Agility level
     * @return fall-damage multiplier
     */
    public double getFallDamageMultiplier(
            int effectiveLevel
    ) {
        return getAgilityMilestones().getFallDamageMultiplier(
                effectiveLevel
        );
    }

    /**
     * Applies configured Agility reduction to incoming fall damage.
     *
     * @param originalDamage original fall damage
     * @param effectiveLevel species-adjusted effective Agility level
     * @return reduced fall damage
     */
    public double applyFallDamageReduction(
            double originalDamage,
            int effectiveLevel
    ) {
        validateNonNegative(
                originalDamage,
                "originalDamage"
        );

        return originalDamage
                * getFallDamageMultiplier(effectiveLevel);
    }

    /**
     * Validates a nonnegative finite numeric value.
     */
    private static void validateNonNegative(
            double value,
            String fieldName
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
    }
}