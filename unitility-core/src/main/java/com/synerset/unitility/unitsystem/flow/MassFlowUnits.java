package com.synerset.unitility.unitsystem.flow;

import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;
import com.synerset.unitility.unitsystem.util.StringTransformer;
import com.synerset.unitility.unitsystem.util.UnitPrefixCaseGuard;
import com.synerset.unitility.unitsystem.definitions.LinearScale;
import com.synerset.unitility.unitsystem.definitions.UnitDefinitions;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

public enum MassFlowUnits implements MassFlowUnit {

    KILOGRAM_PER_SECOND("kg/s", 1.0),
    KILOGRAM_PER_HOUR("kg/h", UnitDefinitions.PER_HOUR),
    KILOGRAM_PER_MINUTE("kg/min", UnitDefinitions.PER_MINUTE),
    TONNE_PER_HOUR("t/h", UnitDefinitions.TONNE_PER_HOUR),
    // The pound is written lbm in engineering data, and pounds per hour is written pph.
    POUND_PER_SECOND("lb/s", UnitDefinitions.POUND, "lbm/s"),
    POUND_PER_MINUTE("lb/min", UnitDefinitions.POUND_PER_MINUTE, "lbm/min"),
    POUND_PER_HOUR("lb/h", UnitDefinitions.POUND_PER_HOUR, "lbm/h", "pph"),
    GRAM_PER_SECOND("g/s", 1.0E-3);

    private final String symbol;
    private final List<String> alternativeSymbols;
    private final DoubleUnaryOperator toBaseConverter;
    private final DoubleUnaryOperator fromBaseToUnitConverter;

    /**
     * A linear unit, declared by its scale to the base unit ({@code base = value * scaleToBase}). Both
     * converters are built from that one number (see {@link LinearScale}), so the inverse cannot disagree
     * with the forward.
     */
    MassFlowUnits(String symbol, double scaleToBase, String... alternativeSymbols) {
        this(symbol, LinearScale.toBase(scaleToBase), LinearScale.fromBase(scaleToBase), List.of(alternativeSymbols));
    }

    MassFlowUnits(String symbol, DoubleUnaryOperator toBaseConverter, DoubleUnaryOperator fromBaseToUnitConverter,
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
    public MassFlowUnit getBaseUnit() {
        return KILOGRAM_PER_SECOND;
    }

    @Override
    public double toValueInBaseUnit(double valueInThisUnit) {
        return toBaseConverter.applyAsDouble(valueInThisUnit);
    }

    @Override
    public double fromValueInBaseUnit(double valueInBaseUnit) {
        return fromBaseToUnitConverter.applyAsDouble(valueInBaseUnit);
    }

    public static MassFlowUnit fromSymbol(String rawSymbol) {
        if (rawSymbol == null || rawSymbol.isBlank()) {
            return KILOGRAM_PER_SECOND;
        }
        UnitPrefixCaseGuard.refuse(List.of(values()), rawSymbol);
        String requestedSymbol = unifySymbol(rawSymbol);
        for (MassFlowUnits unit : values()) {
            if (hasMatchBeenFound(unit, requestedSymbol)) {
                return unit;
            }
        }
        throw new UnitSystemParseException("Unsupported unit symbol: " + "{" + rawSymbol + "}." + " Target class: "
                + MassFlowUnits.class.getSimpleName());
    }

    private static String unifySymbol(String inputString) {
        return StringTransformer.of(inputString)
                .trimLowerAndClean()
                .unifyMultiAndDiv()
                .toString();
    }



    /** The unit reads as the request when its own symbol or one of its alternative symbols does. */
    private static boolean hasMatchBeenFound(MassFlowUnits unit, String requestedSymbol) {
        if (unifySymbol(unit.getSymbol()).equalsIgnoreCase(requestedSymbol)) {
            return true;
        }
        for (String alternative : unit.getAlternativeSymbols()) {
            if (unifySymbol(alternative).equalsIgnoreCase(requestedSymbol)) {
                return true;
            }
        }
        return false;
    }
}
