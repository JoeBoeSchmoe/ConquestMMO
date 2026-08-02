package org.conquestPlugins.conquestMMO.speciesHandler.attributeHandler;

/**
 * 🧬	AttributeType
 * Defines the supported categories of species attributes.
 */
public enum AttributeType {

    /**
     * A decimal multiplier applied to a player's effective skill level.
     *
     * Examples:
     * - Mining
     * - Woodcutting
     * - Speed
     * - Strength
     * - Swimming
     * - Stamina
     * - Durability
     * - Agility
     * - Mana Affinity
     * - Forging
     * - Cooking
     */
    MULTIPLIER(Double.class, 1.0D),

    /**
     * A passive species trait that is either enabled or disabled.
     *
     * Examples:
     * - Can Be In Sun
     * - Aqua Breathing
     * - Water Mining
     */
    TRAIT(Boolean.class, false);

    private final Class<?> valueClass;
    private final Object defaultValue;

    AttributeType(
            Class<?> valueClass,
            Object defaultValue
    ) {
        this.valueClass = valueClass;
        this.defaultValue = defaultValue;
    }

    /**
     * Gets the expected Java value type.
     *
     * @return value class
     */
    public Class<?> getValueClass() {
        return valueClass;
    }

    /**
     * Gets the default value for this attribute category.
     *
     * @return default value
     */
    public Object getDefaultValue() {
        return defaultValue;
    }

    /**
     * Checks whether a value belongs to this attribute category.
     *
     * @param value value being checked
     * @return true when the value is valid
     */
    public boolean accepts(Object value) {
        return value != null
                && valueClass.isInstance(value);
    }
}