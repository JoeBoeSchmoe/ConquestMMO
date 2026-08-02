package org.conquestPlugins.conquestMMO.skillsHandler;

import org.conquestPlugins.conquestMMO.skillsHandler.milestoneModels.AgilityMilestones;
import org.conquestPlugins.conquestMMO.skillsHandler.milestoneModels.SkillMilestones;
import org.conquestPlugins.conquestMMO.skillsHandler.skillModels.AgilitySkill;
import org.conquestPlugins.conquestMMO.skillsHandler.skillModels.SkillsModel;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * 📚	SkillsManager
 * Stores and provides access to loaded skill milestone configurations.
 * <p>
 * Only skills enabled in config.yml and successfully loaded from their
 * SkillsConfiguration files are registered in memory.
 * <p>
 * The manager stores shared milestone configurations, not player-specific
 * skill progression. Each PlayerModel creates its own SkillsModel objects
 * using the milestone configuration registered here.
 */
public final class SkillsManager {

    private static final Map<SkillType, SkillMilestones> skillMilestones =
            new EnumMap<>(SkillType.class);

    private SkillsManager() {
        // Utility class — prevent instantiation
    }

    /**
     * Registers a loaded milestone configuration for a skill.
     * <p>
     * Registering another milestone model for the same skill replaces
     * the previously loaded configuration.
     *
     * @param skillType skill represented by the milestone model
     * @param milestones loaded milestone configuration
     */
    public static void registerSkill(
            SkillType skillType,
            SkillMilestones milestones
    ) {
        Objects.requireNonNull(
                skillType,
                "skillType cannot be null."
        );

        Objects.requireNonNull(
                milestones,
                "milestones cannot be null."
        );

        skillMilestones.put(
                skillType,
                milestones
        );
    }

    /**
     * Gets the loaded milestone configuration for a skill.
     *
     * @param skillType requested skill
     * @return loaded milestone configuration
     * @throws IllegalStateException when the skill has not been loaded
     */
    public static SkillMilestones getSkillMilestones(
            SkillType skillType
    ) {
        Objects.requireNonNull(
                skillType,
                "skillType cannot be null."
        );

        SkillMilestones milestones =
                skillMilestones.get(skillType);

        if (milestones == null) {
            throw new IllegalStateException(
                    "Skill "
                            + skillType
                            + " has not been loaded."
            );
        }

        return milestones;
    }

    /**
     * Gets the loaded Agility milestone configuration.
     *
     * @return loaded Agility milestones
     * @throws IllegalStateException when Agility has not been loaded
     */
    public static AgilityMilestones getAgilityMilestones() {
        SkillMilestones milestones =
                getSkillMilestones(
                        SkillType.AGILITY
                );

        if (!(milestones instanceof AgilityMilestones agilityMilestones)) {
            throw new IllegalStateException(
                    "Registered AGILITY milestones are not an "
                            + "AgilityMilestones model."
            );
        }

        return agilityMilestones;
    }

    /**
     * Creates a new player-specific skill model at its configured
     * minimum level.
     *
     * @param skillType skill being created
     * @return new player-specific skill model
     * @throws IllegalStateException when the skill has not been loaded
     */
    public static SkillsModel createSkill(
            SkillType skillType
    ) {
        Objects.requireNonNull(
                skillType,
                "skillType cannot be null."
        );

        return switch (skillType) {
            case AGILITY -> new AgilitySkill(
                    getAgilityMilestones()
            );

            case COOKING,
                 DURABILITY,
                 FORGING,
                 MAGIC,
                 MINING,
                 SPEED,
                 STAMINA,
                 STRENGTH,
                 SWIMMING,
                 SWORDSMANSHIP,
                 WOODCUTTING -> throw new UnsupportedOperationException(
                    "Skill model creation is not implemented for "
                            + skillType
                            + "."
            );
        };
    }

    /**
     * Creates a new player-specific skill model at a saved level.
     *
     * @param skillType skill being created
     * @param level saved player skill level
     * @return new player-specific skill model
     * @throws IllegalStateException when the skill has not been loaded
     */
    public static SkillsModel createSkill(
            SkillType skillType,
            int level
    ) {
        Objects.requireNonNull(
                skillType,
                "skillType cannot be null."
        );

        return switch (skillType) {
            case AGILITY -> new AgilitySkill(
                    getAgilityMilestones(),
                    level
            );

            case COOKING,
                 DURABILITY,
                 FORGING,
                 MAGIC,
                 MINING,
                 SPEED,
                 STAMINA,
                 STRENGTH,
                 SWIMMING,
                 SWORDSMANSHIP,
                 WOODCUTTING -> throw new UnsupportedOperationException(
                    "Skill model creation is not implemented for "
                            + skillType
                            + "."
            );
        };
    }

    /**
     * Checks whether a skill configuration is loaded.
     *
     * @param skillType skill being checked
     * @return true when the skill has a registered milestone model
     */
    public static boolean isLoaded(
            SkillType skillType
    ) {
        return skillType != null
                && skillMilestones.containsKey(skillType);
    }

    /**
     * Gets the number of loaded skill configurations.
     *
     * @return loaded skill count
     */
    public static int getLoadedSkillCount() {
        return skillMilestones.size();
    }

    /**
     * Checks whether any skills are currently loaded.
     *
     * @return true when at least one skill is loaded
     */
    public static boolean hasLoadedSkills() {
        return !skillMilestones.isEmpty();
    }

    /**
     * Gets an immutable snapshot of all loaded skill configurations.
     *
     * @return skill milestone models mapped by skill type
     */
    public static Map<SkillType, SkillMilestones> getLoadedSkills() {
        return Collections.unmodifiableMap(
                new EnumMap<>(skillMilestones)
        );
    }

    /**
     * Removes every loaded skill milestone configuration.
     * <p>
     * Intended for plugin shutdown or a successful configuration reload.
     */
    public static void clear() {
        skillMilestones.clear();
    }
}