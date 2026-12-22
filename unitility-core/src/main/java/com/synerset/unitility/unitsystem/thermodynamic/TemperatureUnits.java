package com.synerset.unitility.unitsystem.thermodynamic;

import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;
import com.synerset.unitility.unitsystem.util.StringTransformer;
import com.synerset.unitility.unitsystem.util.UnitPrefixCaseGuard;
import com.synerset.unitility.unitsystem.definitions.LinearScale;
import com.synerset.unitility.unitsystem.definitions.UnitDefinitions;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

public enum TemperatureUnits implements TemperatureUnit {

    // The word "kelvin" is read as the unit, as it always has been.
    KELVIN("K", 1.0, "kelvin"),
    // Affine units, per NIST SP 811 App. B.8: T/K = t/°C + 273.15, and t/°C = (t/°F - 32)/1.8.
    CELSIUS("°C", 1.0, 0.0),
    FAHRENHEIT("°F", UnitDefinitions.FAHRENHEIT_DEGREE, UnitDefinitions.FAHRENHEIT_AT_ICE_POINT),
    // Absolute Rankine: K = °R × 5/9, with no ice-point offset. 0 °R is absolute zero.
    RANKINE("°R", UnitDefinitions.FAHRENHEIT_DEGREE);

    private final String symbol;
    private final List<String> alternativeSymbols;
    private final DoubleUnaryOperator toBaseConverter;
    private final DoubleUnaryOperator fromBaseToUnitConverter;

    /**
     * A linear unit, declared by its scale to the base unit ({@code base = value * scaleToBase}). Both
     * converters are built from that one number (see {@link LinearScale}), so the inverse cannot disagree
     * with the forward.
     */
    TemperatureUnits(String symbol, double scaleToBase, String... alternativeSymbols) {
        this(symbol, LinearScale.toBase(scaleToBase), LinearScale.fromBase(scaleToBase), List.of(alternativeSymbols));
    }

    /**
     * An affine unit, declared by its scale to the kelvin and its reading at the ice point:
     * {@code T/K = (t - valueAtIcePoint) * scaleToKelvin + 273.15}. This is the same line as
     * {@code base = t * scale + offset} with {@code offset = 273.15 - valueAtIcePoint * scale}, but anchored at the
     * ice point, so that 0 °C and 32 °F convert to exactly 273.15 K and back without a rounding residue.
     */
    TemperatureUnits(String symbol, double scaleToKelvin, double valueAtIcePoint) {
        this(symbol,
                val -> (val - valueAtIcePoint) * scaleToKelvin + UnitDefinitions.ICE_POINT,
                val -> (val - UnitDefinitions.ICE_POINT) / scaleToKelvin + valueAtIcePoint,
                List.of());
    }

    TemperatureUnits(String symbol, DoubleUnaryOperator toBaseConverter, DoubleUnaryOperator fromBaseToUnitConverter,
                     List<String> alternativeSymbols) {
        this.symbol = symbol;
        this.alternativeSymbols = alternativeSymbols;
        this.toBaseConverter = toBaseConverter;
        this.fromBaseToUnitConverter = fromBaseToUnitConverter;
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
    public TemperatureUnit getBaseUnit() {
        return KELVIN;
    }

    @Override
    public double toValueInBaseUnit(double valueInThisUnit) {
        return toBaseConverter.applyAsDouble(valueInThisUnit);
    }

    @Override
    public double fromValueInBaseUnit(double valueInBaseUnit) {
        return fromBaseToUnitConverter.applyAsDouble(valueInBaseUnit);
    }

    public static TemperatureUnit fromSymbol(String rawSymbol) {
        if (rawSymbol == null || rawSymbol.isBlank()) {
            return KELVIN;
        }
        UnitPrefixCaseGuard.refuse(List.of(values()), rawSymbol);
        String requestedSymbol = unifySymbol(rawSymbol);
        for (TemperatureUnit unit : values()) {
            if (hasMatchBeenFound(unit, requestedSymbol)) {
                return unit;
            }
        }
        throw new UnitSystemParseException("Unsupported unit symbol: " + "{" + rawSymbol + "}." + " Target class: "
                + TemperatureUnits.class.getSimpleName());
    }

    /** The unit reads as the request when its own symbol or one of its alternative symbols does. */
    private static boolean hasMatchBeenFound(TemperatureUnit unit, String requestedSymbol) {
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

    private static String unifySymbol(String inputString) {
        return StringTransformer.of(inputString)
                .trimLowerAndClean()
                .dropDegreeSymbols()
                .toString();
    }

}

