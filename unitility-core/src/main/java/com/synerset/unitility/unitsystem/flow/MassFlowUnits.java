package com.synerset.unitility.unitsystem.flow;

import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;
import com.synerset.unitility.unitsystem.util.StringTransformer;
import com.synerset.unitility.unitsystem.definitions.LinearScale;
import com.synerset.unitility.unitsystem.definitions.UnitDefinitions;

import java.util.function.DoubleUnaryOperator;

public enum MassFlowUnits implements MassFlowUnit {

    KILOGRAM_PER_SECOND("kg/s", 1.0),
    KILOGRAM_PER_HOUR("kg/h", UnitDefinitions.PER_HOUR),
    KILOGRAM_PER_MINUTE("kg/min", UnitDefinitions.PER_MINUTE),
    TONNE_PER_HOUR("t/h", UnitDefinitions.TONNE_PER_HOUR),
    POUND_PER_SECOND("lb/s", UnitDefinitions.POUND),
    POUND_PER_MINUTE("lb/min", UnitDefinitions.POUND_PER_MINUTE),
    POUND_PER_HOUR("lb/h", UnitDefinitions.POUND_PER_HOUR),
    GRAM_PER_SECOND("g/s", 1.0E-3);

    private final String symbol;
    private final DoubleUnaryOperator toBaseConverter;
    private final DoubleUnaryOperator fromBaseToUnitConverter;

    /**
     * A linear unit, declared by its scale to the base unit ({@code base = value * scaleToBase}). Both
     * converters are built from that one number (see {@link LinearScale}), so the inverse cannot disagree
     * with the forward.
     */
    MassFlowUnits(String symbol, double scaleToBase) {
        this(symbol, LinearScale.toBase(scaleToBase), LinearScale.fromBase(scaleToBase));
    }

    MassFlowUnits(String symbol, DoubleUnaryOperator toBaseConverter, DoubleUnaryOperator fromBaseToUnitConverter) {
        this.symbol = symbol;
        this.toBaseConverter = toBaseConverter;
        this.fromBaseToUnitConverter = fromBaseToUnitConverter;
    }

    @Override
    public String getSymbol() {
        return symbol;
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
        String requestedSymbol = unifySymbol(rawSymbol);
        for (MassFlowUnit unit : values()) {
            String currentSymbol = unifySymbol(unit.getSymbol());
            // The pound is written lbm in engineering data, and pounds per hour is written pph. The comparison is
            // against the unified symbol, in which "/" has become "p".
            boolean isPoundSpelling = (unit == POUND_PER_SECOND && requestedSymbol.equalsIgnoreCase("lbmps"))
                    || (unit == POUND_PER_MINUTE && requestedSymbol.equalsIgnoreCase("lbmpmin"))
                    || (unit == POUND_PER_HOUR && (requestedSymbol.equalsIgnoreCase("lbmph")
                                                   || requestedSymbol.equalsIgnoreCase("pph")));
            if (currentSymbol.equalsIgnoreCase(requestedSymbol) || isPoundSpelling) {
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


}
