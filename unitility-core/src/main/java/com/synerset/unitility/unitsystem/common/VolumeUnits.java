package com.synerset.unitility.unitsystem.common;

import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;
import com.synerset.unitility.unitsystem.util.StringTransformer;
import com.synerset.unitility.unitsystem.util.UnitPrefixCaseGuard;
import com.synerset.unitility.unitsystem.definitions.LinearScale;
import com.synerset.unitility.unitsystem.definitions.UnitDefinitions;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

public enum VolumeUnits implements VolumeUnit {

    CUBIC_METER("m³", 1.0),
    CUBIC_CENTIMETER("cm³", 1.0E-6),
    CUBIC_DECIMETER("dm³", 1.0E-3),
    CUBIC_FOOT("ft³", UnitDefinitions.CUBIC_FOOT),
    CUBIC_INCH("in³", UnitDefinitions.CUBIC_INCH),
    LITRE("l", UnitDefinitions.LITRE),
    HECTOLITRE("hl", 0.1),
    MILLILITRE("ml", 1.0E-6),
    OUNCE("fl.oz", UnitDefinitions.US_FLUID_OUNCE),
    PINT("pt", UnitDefinitions.US_PINT),
    GALLON_US("gal_US", UnitDefinitions.US_GALLON),
    // A bare gal stays the UK gallon, as before.
    GALLON_UK("gal_UK", UnitDefinitions.UK_GALLON, "gal");

    private final String symbol;
    private final List<String> alternativeSymbols;
    private final DoubleUnaryOperator toBaseConverter;
    private final DoubleUnaryOperator fromBaseToUnitConverter;

    /**
     * A linear unit, declared by its scale to the base unit ({@code base = value * scaleToBase}). Both
     * converters are built from that one number (see {@link LinearScale}), so the inverse cannot disagree
     * with the forward.
     */
    VolumeUnits(String symbol, double scaleToBase, String... alternativeSymbols) {
        this(symbol, LinearScale.toBase(scaleToBase), LinearScale.fromBase(scaleToBase), List.of(alternativeSymbols));
    }

    VolumeUnits(String symbol, DoubleUnaryOperator toBaseConverter, DoubleUnaryOperator fromBaseToUnitConverter,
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
    public VolumeUnit getBaseUnit() {
        return CUBIC_METER;
    }

    @Override
    public double toValueInBaseUnit(double valueInThisUnit) {
        return toBaseConverter.applyAsDouble(valueInThisUnit);
    }

    @Override
    public double fromValueInBaseUnit(double valueInBaseUnit) {
        return fromBaseToUnitConverter.applyAsDouble(valueInBaseUnit);
    }

    public static VolumeUnit fromSymbol(String rawSymbol) {
        if (rawSymbol == null || rawSymbol.isBlank()) {
            return CUBIC_METER;
        }
        UnitPrefixCaseGuard.refuse(List.of(values()), rawSymbol);
        String requestedSymbol = unifySymbol(rawSymbol);
        for (VolumeUnit unit : values()) {
            if (hasMatchBeenFound(unit, requestedSymbol)) {
                return unit;
            }
        }
        throw new UnitSystemParseException("Unsupported unit symbol: " + "{" + rawSymbol + "}." + " Target class: "
                                           + VolumeUnits.class.getSimpleName());
    }

    private static String unifySymbol(String inputString) {
        return StringTransformer.of(inputString)
                .trimLowerAndClean()
                .unifyMultiAndDiv()
                .unifyAerialAndVol()
                .toString();
    }

    /** The unit reads as the request when its own symbol or one of its alternative symbols does. */
    private static boolean hasMatchBeenFound(VolumeUnit currentUnit, String requestedSymbol) {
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
