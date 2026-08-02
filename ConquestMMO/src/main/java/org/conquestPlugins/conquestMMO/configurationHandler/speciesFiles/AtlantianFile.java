package org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles;

import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesModel;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesType;
import org.conquestPlugins.conquestMMO.speciesHandler.speciesModels.AtlantianModel;

/**
 * 🌊	AtlantianFile
 * Loads and creates the Atlantian species configuration.
 */
public final class AtlantianFile extends AbstractSpeciesFile {

    public AtlantianFile() {
        super(
                "Atlantian.yml",
                SpeciesType.ATLANTIAN,
                true,
                true,
                true
        );
    }

    @Override
    protected SpeciesModel createSpeciesModel(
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
        return new AtlantianModel(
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