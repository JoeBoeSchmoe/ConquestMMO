package org.conquestPlugins.conquestMMO.speciesHandler;

import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesModel;
import org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler.SpeciesType;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * 🧬	SpeciesManager
 * Stores and provides access to every loaded species model.
 * <p>
 * Species models are loaded from their configuration files during
 * plugin startup and retained in memory for fast runtime access.
 */
public final class SpeciesManager {

    private static final Map<SpeciesType, SpeciesModel> speciesModels =
            new EnumMap<>(SpeciesType.class);

    private SpeciesManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Registers a loaded species model.
     * <p>
     * Each species type may only have one active model. Registering
     * another model for the same species replaces the previous model.
     *
     * @param speciesModel species model being registered
     */
    public static void registerSpecies(SpeciesModel speciesModel) {
        Objects.requireNonNull(
                speciesModel,
                "speciesModel cannot be null."
        );

        SpeciesType speciesType = Objects.requireNonNull(
                speciesModel.getSpeciesType(),
                "speciesModel speciesType cannot be null."
        );

        speciesModels.put(
                speciesType,
                speciesModel
        );
    }

    /**
     * Gets the loaded model for a species.
     *
     * @param speciesType species being requested
     * @return loaded species model
     * @throws IllegalStateException when the species has not been loaded
     */
    public static SpeciesModel getSpecies(
            SpeciesType speciesType
    ) {
        Objects.requireNonNull(
                speciesType,
                "speciesType cannot be null."
        );

        SpeciesModel speciesModel = speciesModels.get(speciesType);

        if (speciesModel == null) {
            throw new IllegalStateException(
                    "Species " + speciesType + " has not been loaded."
            );
        }

        return speciesModel;
    }

    /**
     * Checks whether a species model is currently loaded.
     *
     * @param speciesType species being checked
     * @return true when the species is loaded
     */
    public static boolean isLoaded(
            SpeciesType speciesType
    ) {
        return speciesType != null
                && speciesModels.containsKey(speciesType);
    }

    /**
     * Gets the number of currently loaded species models.
     *
     * @return loaded species count
     */
    public static int getLoadedSpeciesCount() {
        return speciesModels.size();
    }

    /**
     * Checks whether every declared species has been loaded.
     *
     * @return true when all species models are loaded
     */
    public static boolean areAllSpeciesLoaded() {
        return speciesModels.size()
                == SpeciesType.values().length;
    }

    /**
     * Gets an immutable snapshot of every loaded species model.
     *
     * @return loaded species models mapped by species type
     */
    public static Map<SpeciesType, SpeciesModel> getLoadedSpecies() {
        return Collections.unmodifiableMap(
                new EnumMap<>(speciesModels)
        );
    }

    /**
     * Removes all loaded species models.
     * <p>
     * Intended for plugin shutdown or configuration reload handling.
     */
    public static void clear() {
        speciesModels.clear();
    }
}