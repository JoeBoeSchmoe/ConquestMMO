package org.conquestPlugins.conquestMMO.configurationHandler.speciesFiles;

import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesModel;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesType;
import org.conquestPlugins.conquestMMO.speciesHandler.speciesModels.ElfModel;

/**
 * 🧝	ElfFile
 * Loads and creates the Elf species configuration.
 */
public final class ElfFile extends AbstractSpeciesFile {

    public ElfFile() {
        super(
                "Elf.yml",
                SpeciesType.ELF,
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
        return new ElfModel(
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