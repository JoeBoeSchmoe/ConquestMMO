package org.conquestPlugins.conquestMMO.speciesHandler.speciesModels;

import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesModel;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesType;

/**
 * 🪓	OrcModel
 * Represents the loaded Orc species configuration.
 * <p>
 * The values supplied to this model are loaded from
 * SpeciesConfiguration/Orc.yml during plugin startup.
 */
public final class OrcModel extends SpeciesModel {

    /**
     * Creates a configured Orc species model.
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
     * @param canBeInSun whether Orcs can safely exist in sunlight
     * @param aquaBreathing whether Orcs can breathe underwater
     * @param waterMining whether Orcs ignore underwater mining penalties
     */
    public OrcModel(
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
                SpeciesType.ORC,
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