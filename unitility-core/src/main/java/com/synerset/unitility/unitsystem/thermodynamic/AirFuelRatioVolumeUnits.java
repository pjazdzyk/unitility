package com.synerset.unitility.unitsystem.thermodynamic;

import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;
import com.synerset.unitility.unitsystem.util.StringTransformer;
import com.synerset.unitility.unitsystem.util.UnitPrefixCaseGuard;
import com.synerset.unitility.unitsystem.definitions.LinearScale;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * Volumetric air-fuel ratio (volume of air per volume of fuel gas). A volume ratio is unit-invariant, the
 * numeric value is identical in any consistent pair of volume units, so all unit converters are identity.
 */
public enum AirFuelRatioVolumeUnits implements AirFuelRatioVolumeUnit {

    CUBIC_METER_PER_CUBIC_METER("m³/m³", 1.0),                          // Base SI unit
    NORMAL_CUBIC_METER_PER_NORMAL_CUBIC_METER("Nm³/Nm³", 1.0),
    CUBIC_FOOT_PER_CUBIC_FOOT("ft³/ft³", 1.0),
    STANDARD_CUBIC_FOOT_PER_STANDARD_CUBIC_FOOT("scf/scf", 1.0);

    private final String symbol;
    private final DoubleUnaryOperator toBaseConverter;
    private final DoubleUnaryOperator fromBaseToUnitConverter;

    /**
     * A linear unit, declared by its scale to the base unit ({@code base = value * scaleToBase}). Both
     * converters are built from that one number (see {@link LinearScale}), so the inverse cannot disagree
     * with the forward.
     */
    AirFuelRatioVolumeUnits(String symbol, double scaleToBase) {
        this(symbol, LinearScale.toBase(scaleToBase), LinearScale.fromBase(scaleToBase));
    }

    AirFuelRatioVolumeUnits(String symbol, DoubleUnaryOperator toBaseConverter, DoubleUnaryOperator fromBaseToUnitConverter) {
        this.symbol = symbol;
        this.toBaseConverter = toBaseConverter;
        this.fromBaseToUnitConverter = fromBaseToUnitConverter;
    }

    @Override
    public String getSymbol() {
        return symbol;
    }

    @Override
    public AirFuelRatioVolumeUnit getBaseUnit() {
        return CUBIC_METER_PER_CUBIC_METER;
    }

    @Override
    public double toValueInBaseUnit(double valueInThisUnit) {
        return toBaseConverter.applyAsDouble(valueInThisUnit);
    }

    @Override
    public double fromValueInBaseUnit(double valueInBaseUnit) {
        return fromBaseToUnitConverter.applyAsDouble(valueInBaseUnit);
    }

    public static AirFuelRatioVolumeUnit fromSymbol(String rawSymbol) {
        if (rawSymbol == null || rawSymbol.isBlank()) {
            return CUBIC_METER_PER_CUBIC_METER;
        }
        UnitPrefixCaseGuard.refuse(List.of(values()), rawSymbol);
        String requestedSymbol = unifySymbol(rawSymbol);
        for (AirFuelRatioVolumeUnit unit : values()) {
            String currentSymbol = unifySymbol(unit.getSymbol());
            // No two of these symbols differ only by case, so "nm³/nm³" is the normal cubic metre ratio.
            if (currentSymbol.equalsIgnoreCase(requestedSymbol)) {
                return unit;
            }
        }
        throw new UnitSystemParseException("Unsupported unit symbol: " + rawSymbol);
    }

    private static String unifySymbol(String inputString) {
        return StringTransformer.of(inputString)
                .trimAndClean()
                .unifyMultiAndDiv()
                .unifyAerialAndVol()
                .toString();
    }
}
