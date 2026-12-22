package com.synerset.unitility.unitsystem.flow;

import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;
import com.synerset.unitility.unitsystem.util.StringTransformer;
import com.synerset.unitility.unitsystem.util.UnitPrefixCaseGuard;
import com.synerset.unitility.unitsystem.definitions.LinearScale;
import com.synerset.unitility.unitsystem.definitions.UnitDefinitions;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

public enum VolumetricFlowUnits implements VolumetricFlowUnit {

    CUBIC_METERS_PER_SECOND("m³/s", 1.0),
    CUBIC_METERS_PER_MINUTE("m³/min", UnitDefinitions.PER_MINUTE),
    CUBIC_METERS_PER_HOUR("m³/h", UnitDefinitions.PER_HOUR),
    // cfm is the fan and duct practice spelling of the cubic foot per minute.
    CUBIC_FEET_PER_MINUTE("ft³/min", UnitDefinitions.CUBIC_FOOT_PER_MINUTE, "cfm"),
    // cfs and cfh are the cubic foot per second and per hour, the hydrology and ventilation spellings.
    CUBIC_FEET_PER_SECOND("ft³/s", UnitDefinitions.CUBIC_FOOT_PER_SECOND, "cfs"),
    CUBIC_FEET_PER_HOUR("ft³/h", UnitDefinitions.CUBIC_FOOT_PER_HOUR, "cfh"),
    LITRE_PER_SECOND("l/s", UnitDefinitions.LITRE),
    LITRE_PER_MINUTE("l/min", UnitDefinitions.LITRE_PER_MINUTE),
    LITRE_PER_HOUR("l/h", UnitDefinitions.LITRE_PER_HOUR),
    GALLONS_PER_SECOND_US("gal/s_US", UnitDefinitions.US_GALLON),
    // gpm is the US gallon per minute, the unit the flow coefficient Cv is defined in. It is never the UK gallon.
    GALLONS_PER_MINUTE_US("gal/min_US", UnitDefinitions.US_GALLON_PER_MINUTE, "gpm", "usgpm"),
    GALLONS_PER_HOUR_US("gal/h_US", UnitDefinitions.US_GALLON_PER_HOUR),
    // A bare gal/s, gal/min or gal/h stays the UK gallon, as before.
    GALLONS_PER_SECOND_UK("gal/s_UK", UnitDefinitions.UK_GALLON, "gal/s"),
    GALLONS_PER_MINUTE_UK("gal/min_UK", UnitDefinitions.UK_GALLON_PER_MINUTE, "gal/min"),
    GALLONS_PER_HOUR_UK("gal/h_UK", UnitDefinitions.UK_GALLON_PER_HOUR, "gal/h");

    private final String symbol;
    private final List<String> alternativeSymbols;
    private final DoubleUnaryOperator toBaseConverter;
    private final DoubleUnaryOperator fromBaseToUnitConverter;

    /**
     * A linear unit, declared by its scale to the base unit ({@code base = value * scaleToBase}). Both
     * converters are built from that one number (see {@link LinearScale}), so the inverse cannot disagree
     * with the forward.
     */
    VolumetricFlowUnits(String symbol, double scaleToBase, String... alternativeSymbols) {
        this(symbol, LinearScale.toBase(scaleToBase), LinearScale.fromBase(scaleToBase), List.of(alternativeSymbols));
    }

    VolumetricFlowUnits(String symbol, DoubleUnaryOperator toBaseConverter, DoubleUnaryOperator fromBaseToUnitConverter,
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
    public VolumetricFlowUnit getBaseUnit() {
        return CUBIC_METERS_PER_SECOND;
    }

    @Override
    public double toValueInBaseUnit(double valueInThisUnit) {
        return toBaseConverter.applyAsDouble(valueInThisUnit);
    }

    @Override
    public double fromValueInBaseUnit(double valueInBaseUnit) {
        return fromBaseToUnitConverter.applyAsDouble(valueInBaseUnit);
    }

    public static VolumetricFlowUnit fromSymbol(String rawSymbol) {
        if (rawSymbol == null || rawSymbol.isBlank()) {
            return CUBIC_METERS_PER_SECOND;
        }
        UnitPrefixCaseGuard.refuse(List.of(values()), rawSymbol);

        String requestedSymbol = unifySymbol(rawSymbol);
        for (VolumetricFlowUnit unit : values()) {
            if (hasMatchBeenFound(unit, requestedSymbol)) {
                return unit;
            }
        }
        throw new UnitSystemParseException("Unsupported unit symbol: " + "{" + rawSymbol + "}." + " Target class: "
                                           + VolumetricFlowUnits.class.getSimpleName());
    }

    private static String unifySymbol(String inputString) {
        return StringTransformer.of(inputString)
                .trimLowerAndClean()
                .unifyMultiAndDiv()
                .unifyAerialAndVol()
                .toString();
    }

    /** The unit reads as the request when its own symbol or one of its alternative symbols does. */
    private static boolean hasMatchBeenFound(VolumetricFlowUnit currentUnit, String requestedSymbol) {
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
