package org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler;

/**
 * 🧬	SpeciesModel
 * Base model storing the complete attribute configuration for a species.
 * <p>
 * Multiplier attributes use {@code 1.0} as their neutral value:
 * - {@code 1.25} = 25% stronger skill effectiveness
 * - {@code 1.00} = neutral skill effectiveness
 * - {@code 0.75} = 25% weaker skill effectiveness
 * <p>
 * Boolean attributes determine whether a species possesses a specific
 * passive property or capability.
 */
public abstract class SpeciesModel {

    private final SpeciesType speciesType;

    private final double miningMultiplier;
    private final double woodcuttingMultiplier;
    private final double speedMultiplier;
    private final double strengthMultiplier;
    private final double swimmingMultiplier;
    private final double staminaMultiplier;
    private final double durabilityMultiplier;
    private final double agilityMultiplier;
    private final double manaAffinityMultiplier;
    private final double forgingMultiplier;
    private final double cookingMultiplier;

    private final boolean canBeInSun;
    private final boolean aquaBreathing;
    private final boolean waterMining;

    /**
     * Creates a fully configured species model.
     *
     * @param speciesType species represented by this model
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
     * @param canBeInSun whether the species can safely exist in sunlight
     * @param aquaBreathing whether the species can breathe underwater
     * @param waterMining whether the species ignores underwater mining penalties
     */
    protected SpeciesModel(
            SpeciesType speciesType,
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

        if (speciesType == null) {
            throw new IllegalArgumentException(
                    "speciesType cannot be null."
            );
        }

        this.speciesType = speciesType;

        this.miningMultiplier = AttributeValidator.validateMultiplier(
                miningMultiplier,
                "miningMultiplier"
        );

        this.woodcuttingMultiplier = AttributeValidator.validateMultiplier(
                woodcuttingMultiplier,
                "woodcuttingMultiplier"
        );

        this.speedMultiplier = AttributeValidator.validateMultiplier(
                speedMultiplier,
                "speedMultiplier"
        );

        this.strengthMultiplier = AttributeValidator.validateMultiplier(
                strengthMultiplier,
                "strengthMultiplier"
        );

        this.swimmingMultiplier = AttributeValidator.validateMultiplier(
                swimmingMultiplier,
                "swimmingMultiplier"
        );

        this.staminaMultiplier = AttributeValidator.validateMultiplier(
                staminaMultiplier,
                "staminaMultiplier"
        );

        this.durabilityMultiplier = AttributeValidator.validateMultiplier(
                durabilityMultiplier,
                "durabilityMultiplier"
        );

        this.agilityMultiplier = AttributeValidator.validateMultiplier(
                agilityMultiplier,
                "agilityMultiplier"
        );

        this.manaAffinityMultiplier = AttributeValidator.validateMultiplier(
                manaAffinityMultiplier,
                "manaAffinityMultiplier"
        );

        this.forgingMultiplier = AttributeValidator.validateMultiplier(
                forgingMultiplier,
                "forgingMultiplier"
        );

        this.cookingMultiplier = AttributeValidator.validateMultiplier(
                cookingMultiplier,
                "cookingMultiplier"
        );

        this.canBeInSun = canBeInSun;
        this.aquaBreathing = aquaBreathing;
        this.waterMining = waterMining;
    }

    /**
     * Gets the represented species.
     *
     * @return species type
     */
    public SpeciesType getSpeciesType() {
        return speciesType;
    }

    public double getMiningMultiplier() {
        return miningMultiplier;
    }

    public double getWoodcuttingMultiplier() {
        return woodcuttingMultiplier;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public double getStrengthMultiplier() {
        return strengthMultiplier;
    }

    public double getSwimmingMultiplier() {
        return swimmingMultiplier;
    }

    public double getStaminaMultiplier() {
        return staminaMultiplier;
    }

    public double getDurabilityMultiplier() {
        return durabilityMultiplier;
    }

    public double getAgilityMultiplier() {
        return agilityMultiplier;
    }

    public double getManaAffinityMultiplier() {
        return manaAffinityMultiplier;
    }

    public double getForgingMultiplier() {
        return forgingMultiplier;
    }

    public double getCookingMultiplier() {
        return cookingMultiplier;
    }

    public boolean canBeInSun() {
        return canBeInSun;
    }

    public boolean hasAquaBreathing() {
        return aquaBreathing;
    }

    public boolean hasWaterMining() {
        return waterMining;
    }
}