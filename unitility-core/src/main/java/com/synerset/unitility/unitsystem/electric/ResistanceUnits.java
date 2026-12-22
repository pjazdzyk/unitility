package com.synerset.unitility.unitsystem.electric;

import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;
import com.synerset.unitility.unitsystem.util.StringTransformer;
import com.synerset.unitility.unitsystem.util.UnitPrefixCaseGuard;
import com.synerset.unitility.unitsystem.definitions.LinearScale;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

public enum ResistanceUnits implements ResistanceUnit {

    // The word ohm is read as the unit and as its prefixed forms, exactly as it has always been: "ohm", "mohm",
    // "kohm" and "Mohm".
    OHM("Ω", 1.0, "ohm"),
    MILLIOHM("mΩ", 1.0E-3, "mohm"),
    KILOOHM("kΩ", 1.0E3, "kohm"),
    MEGAOHM("MΩ", 1.0E6, "Mohm");

    private final String symbol;
    private final List<String> alternativeSymbols;
    private final DoubleUnaryOperator toBaseConverter;
    private final DoubleUnaryOperator fromBaseToUnitConverter;

    /**
     * A linear unit, declared by its scale to the base unit ({@code base = value * scaleToBase}). Both
     * converters are built from that one number (see {@link LinearScale}), so the inverse cannot disagree
     * with the forward.
     */
    ResistanceUnits(String symbol, double scaleToBase, String... alternativeSymbols) {
        this(symbol, LinearScale.toBase(scaleToBase), LinearScale.fromBase(scaleToBase), List.of(alternativeSymbols));
    }

    ResistanceUnits(String symbol, DoubleUnaryOperator toBaseConverter, DoubleUnaryOperator fromBaseToUnitConverter,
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
    public ResistanceUnits getBaseUnit() {
        return OHM;
    }

    @Override
    public double toValueInBaseUnit(double valueInThisUnit) {
        return toBaseConverter.applyAsDouble(valueInThisUnit);
    }

    @Override
    public double fromValueInBaseUnit(double valueInBaseUnit) {
        return fromBaseToUnitConverter.applyAsDouble(valueInBaseUnit);
    }

    public static ResistanceUnit fromSymbol(String rawSymbol) {
        if (rawSymbol == null || rawSymbol.isBlank()) {
            return OHM;
        }
        UnitPrefixCaseGuard.refuse(List.of(values()), rawSymbol);
        String requestedSymbol = unifySymbol(rawSymbol);
        for (ResistanceUnit unit : values()) {
            if (unifySymbol(unit.getSymbol()).equals(requestedSymbol)) {
                return unit;
            }
            for (String alternative : unit.getAlternativeSymbols()) {
                if (unifySymbol(alternative).equals(requestedSymbol)) {
                    return unit;
                }
            }
        }
        throw new UnitSystemParseException("Unsupported unit symbol: " + "{" + rawSymbol + "}." + " Target class: "
                + ResistanceUnits.class.getSimpleName());
    }

    private static String unifySymbol(String inputString) {
        return StringTransformer.of(inputString)
                .trimAndClean()
                .toString();
    }
}