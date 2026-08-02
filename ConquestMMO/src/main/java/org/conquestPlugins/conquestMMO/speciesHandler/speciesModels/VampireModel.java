package org.conquestPlugins.conquestMMO.speciesHandler.speciesModels;

import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesModel;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesType;

/**
 * 🧛	VampireModel
 * Represents the loaded Vampire species configuration.
 * <p>
 * The values supplied to this model are loaded from
 * SpeciesConfiguration/Vampire.yml during plugin startup.
 */
public final class VampireModel extends SpeciesModel {

    /**
     * Creates a configured Vampire species model.
     *
     * @param miningMultiplier Mining effective-level multiplier
     * @param woodcuttingMultiplier Woodcutting effective-level multiplier
     * @param speedMultiplier Speed effective-level multiplier
     * @param strengthMultiplier Strength effective-level multiplier
     * @param swimmingMultiplier Swimming effective-level multiplier
     * @param staminaMultiplier Stamina effective-level multiplier
     * @param durabilityMultiplier Durability effective-level multiplier
     * @param agilityMultiplier Agility effective-level multiplier
     * @param manaAffinityMultiplier Mana Affinity effective-level multiplier
     * @param forgingMultiplier Forging effective-level multiplier
     * @param cookingMultiplier Cooking effective-level multiplier
     * @param canBeInSun whether Vampires can safely exist in sunlight
     * @param aquaBreathing whether Vampires can breathe underwater
     * @param waterMining whether Vampires ignore underwater mining penalties
     */
    public VampireModel(
            double miningMultiplier,
            double woodcuttingMultiplier,
            double speedMultiplier,
            double strengthMultiplier,
            double swimmingMultiplier,
            double staminaMultiplier,
            double durabilityMultiplier,
            double agilityMultiplier,
            double manaAffinityMultiplier,
            double forgingMultiplier,
            double cookingMultiplier,
            boolean canBeInSun,
            boolean aquaBreathing,
            boolean waterMining
    ) {
        super(
                SpeciesType.VAMPIRE,
                miningMultiplier,
                woodcuttingMultiplier,
                speedMultiplier,
                strengthMultiplier,
                swimmingMultiplier,
                staminaMultiplier,
                durabilityMultiplier,
                agilityMultiplier,
                manaAffinityMultiplier,
                forgingMultiplier,
                cookingMultiplier,
                canBeInSun,
                aquaBreathing,
                waterMining
        );
    }
}