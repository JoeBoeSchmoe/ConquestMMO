package org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles;

import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesModel;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesType;
import org.conquestPlugins.conquestMMO.speciesHandler.speciesModels.DwarfModel;

/**
 * ⛏️	DwarfFile
 * Loads and creates the Dwarf species configuration.
 */
public final class DwarfFile extends AbstractSpeciesFile {

    public DwarfFile() {
        super(
                "Dwarf.yml",
                SpeciesType.DWARF,
                true,
                false,
                false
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
        return new DwarfModel(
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