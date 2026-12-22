package com.synerset.unitility.unitsystem.common;

import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;
import com.synerset.unitility.unitsystem.util.StringTransformer;
import com.synerset.unitility.unitsystem.util.UnitPrefixCaseGuard;
import com.synerset.unitility.unitsystem.definitions.LinearScale;
import com.synerset.unitility.unitsystem.definitions.UnitDefinitions;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

public enum DistanceUnits implements DistanceUnit {

    METER("m", 1.0),
    CENTIMETER("cm", 1.0E-2),
    MILLIMETER("mm", 1.0E-3),
    KILOMETER("km", 1.0E3),
    MILE("mi", UnitDefinitions.MILE),
    NAUTICAL_MILE("nmi", UnitDefinitions.NAUTICAL_MILE),
    FEET("ft", UnitDefinitions.FOOT),
    INCH("in", UnitDefinitions.INCH),
    YARD("yd", UnitDefinitions.YARD),
    DECAMETER("dam", 1.0E1),
    HECTOMETER("hm", 1.0E2),
    // um is the ASCII spelling of the micrometre.
    MICROMETER("µm", 1.0E-6, "um"),
    // A mil (thou) is 0.001 inch, so 2.54 E-05 m exactly.
    MIL("mil", UnitDefinitions.MIL, "thou"),
    DATAMILE("datmi", UnitDefinitions.DATAMILE);

    private final String symbol;
    private final List<String> alternativeSymbols;
    private final DoubleUnaryOperator toBaseConverter;
    private final DoubleUnaryOperator fromBaseToUnitConverter;

    /**
     * A linear unit, declared by its scale to the base unit ({@code base = value * scaleToBase}). Both
     * converters are built from that one number (see {@link LinearScale}), so the inverse cannot disagree
     * with the forward.
     */
    DistanceUnits(String symbol, double scaleToBase, String... alternativeSymbols) {
        this(symbol, LinearScale.toBase(scaleToBase), LinearScale.fromBase(scaleToBase), List.of(alternativeSymbols));
    }

    DistanceUnits(String symbol, DoubleUnaryOperator toBaseConverter, DoubleUnaryOperator fromBaseToUnitConverter,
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
    public DistanceUnit getBaseUnit() {
        return METER;
    }

    @Override
    public double toValueInBaseUnit(double valueInThisUnit) {
        return toBaseConverter.applyAsDouble(valueInThisUnit);
    }

    @Override
    public double fromValueInBaseUnit(double valueInBaseUnit) {
        return fromBaseToUnitConverter.applyAsDouble(valueInBaseUnit);
    }

    public static DistanceUnit fromSymbol(String rawSymbol) {
        if (rawSymbol == null || rawSymbol.isBlank()) {
            return METER;
        }
        UnitPrefixCaseGuard.refuse(List.of(values()), rawSymbol);
        String requestedSymbol = unifySymbol(rawSymbol);
        for (DistanceUnits unit : values()) {
            if (hasMatchBeenFound(unit, requestedSymbol)) {
                return unit;
            }
        }
        throw new UnitSystemParseException("Unsupported unit symbol: " + "{" + rawSymbol + "}." + " Target class: "
                + DistanceUnits.class.getSimpleName());
    }

    private static String unifySymbol(String inputString) {
        return StringTransformer.of(inputString)
                .trimLowerAndClean()
                .replace("da", "dam")
                .replace("dm", "datmi")
                .replace("datami", "datmi")
                .toString();
    }



    /** The unit reads as the request when its own symbol or one of its alternative symbols does. */
    private static boolean hasMatchBeenFound(DistanceUnits unit, String requestedSymbol) {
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
