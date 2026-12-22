package com.synerset.unitility.unitsystem.common;

import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;
import com.synerset.unitility.unitsystem.util.StringTransformer;
import com.synerset.unitility.unitsystem.util.UnitPrefixCaseGuard;
import com.synerset.unitility.unitsystem.definitions.LinearScale;
import com.synerset.unitility.unitsystem.definitions.UnitDefinitions;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

public enum SpecificVolumeUnits implements SpecificVolumeUnit {

    CUBIC_METER_PER_KILOGRAM("m³/kg", 1.0),
    CUBIC_CENTIMETER_PER_KILOGRAM("cm³/kg", 1.0E-6),
    CUBIC_DECIMETER_PER_KILOGRAM("dm³/kg", 1.0E-3),
    LITER_PER_KILOGRAM("L/kg", UnitDefinitions.LITRE),
    HECTOLITER_PER_KILOGRAM("hL/kg", 0.1),
    MILLILITER_PER_KILOGRAM("mL/kg", 1.0E-6),

    CUBIC_FOOT_PER_POUND("ft³/lb", UnitDefinitions.CUBIC_FOOT_PER_POUND),
    GALLON_US_PER_POUND("gal_US/lb", UnitDefinitions.US_GALLON_PER_POUND),
    // A bare gal/lb stays the UK gallon, as before.
    GALLON_UK_PER_POUND("gal_UK/lb", UnitDefinitions.UK_GALLON_PER_POUND, "gal/lb"),
    OUNCE_PER_POUND("fl.oz/lb", UnitDefinitions.US_FLUID_OUNCE_PER_POUND);

    private final String symbol;
    private final List<String> alternativeSymbols;
    private final DoubleUnaryOperator toBaseConverter;
    private final DoubleUnaryOperator fromBaseToUnitConverter;

    /**
     * A linear unit, declared by its scale to the base unit ({@code base = value * scaleToBase}). Both
     * converters are built from that one number (see {@link LinearScale}), so the inverse cannot disagree
     * with the forward.
     */
    SpecificVolumeUnits(String symbol, double scaleToBase, String... alternativeSymbols) {
        this(symbol, LinearScale.toBase(scaleToBase), LinearScale.fromBase(scaleToBase), List.of(alternativeSymbols));
    }

    SpecificVolumeUnits(String symbol, DoubleUnaryOperator toBaseConverter, DoubleUnaryOperator fromBaseToUnitConverter,
                        List<String> alternativeSymbols) {
        this.symbol = symbol;
        this.toBaseConverter = toBaseConverter;
        this.fromBaseToUnitConverter = fromBaseToUnitConverter;
        this.alternativeSymbols = alternativeSymbols;
    }

    @Override
    public String getSymbol() {
        return symbol;
    }

    @Override
    public List<String> getAlternativeSymbols() {
        return alternativeSymbols;
    }

    @Override
    public SpecificVolumeUnits getBaseUnit() {
        return CUBIC_METER_PER_KILOGRAM;
    }

    @Override
    public double toValueInBaseUnit(double valueInThisUnit) {
        return toBaseConverter.applyAsDouble(valueInThisUnit);
    }

    @Override
    public double fromValueInBaseUnit(double valueInBaseUnit) {
        return fromBaseToUnitConverter.applyAsDouble(valueInBaseUnit);
    }

    public static SpecificVolumeUnit fromSymbol(String rawSymbol) {
        if (rawSymbol == null || rawSymbol.isBlank()) {
            return CUBIC_METER_PER_KILOGRAM;
        }
        UnitPrefixCaseGuard.refuse(List.of(values()), rawSymbol);
        String requestedSymbol = unifySymbol(rawSymbol);
        for (SpecificVolumeUnit unit : values()) {
            if (hasMatchBeenFound(unit, requestedSymbol)) {
                return unit;
            }
        }
        throw new UnitSystemParseException("Unsupported unit symbol: " + "{" + rawSymbol + "}." + " Target class: "
                                           + SpecificVolumeUnits.class.getSimpleName());
    }

    private static String unifySymbol(String inputString) {
        return StringTransformer.of(inputString)
                .trimLowerAndClean()
                .unifyMultiAndDiv()
                .unifyAerialAndVol()
                .toString();
    }

    /** The unit reads as the request when its own symbol or one of its alternative symbols does. */
    private static boolean hasMatchBeenFound(SpecificVolumeUnit currentUnit, String requestedSymbol) {
        if (unifySymbol(currentUnit.getSymbol()).equalsIgnoreCase(requestedSymbol)) {
            return true;
        }
        for (String alternative : currentUnit.getAlternativeSymbols()) {
            if (unifySymbol(alternative).equalsIgnoreCase(requestedSymbol)) {
                return true;
            }
        }
        return false;
    }
}