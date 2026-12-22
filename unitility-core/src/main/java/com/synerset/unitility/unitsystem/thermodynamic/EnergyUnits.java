package com.synerset.unitility.unitsystem.thermodynamic;

import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;
import com.synerset.unitility.unitsystem.util.StringTransformer;
import com.synerset.unitility.unitsystem.util.UnitPrefixCaseGuard;
import com.synerset.unitility.unitsystem.definitions.LinearScale;
import com.synerset.unitility.unitsystem.definitions.UnitDefinitions;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

public enum EnergyUnits implements EnergyUnit {

    JOULE("J", 1.0),
    MILLIJOULE("mJ", 1.0E-3),
    KILOJOULE("kJ", 1.0E3),
    MEGAJOULE("MJ", 1.0E6),
    GIGAJOULE("GJ", 1.0E9),
    BTU("BTU", UnitDefinitions.BTU_IT),
    // kBTU: 1000 × Btu_IT = 1 055 055.852 62 J exactly.
    KILO_BTU("kBTU", UnitDefinitions.KILO_BTU),
    CALORIE("cal", UnitDefinitions.CALORIE_IT),
    KILOCALORIE("kcal", UnitDefinitions.KILOCALORIE_IT),
    WATT_HOUR("Wh", UnitDefinitions.WATT_HOUR),
    KILOWATT_HOUR("kWh", UnitDefinitions.KILOWATT_HOUR),
    // MWh: 1000 × watt hour = 3.6 E+09 J exactly.
    MEGAWATT_HOUR("MWh", UnitDefinitions.MEGAWATT_HOUR);

    private final String symbol;
    private final DoubleUnaryOperator toBaseConverter;
    private final DoubleUnaryOperator fromBaseToUnitConverter;

    /**
     * A linear unit, declared by its scale to the base unit ({@code base = value * scaleToBase}). Both
     * converters are built from that one number (see {@link LinearScale}), so the inverse cannot disagree
     * with the forward.
     */
    EnergyUnits(String symbol, double scaleToBase) {
        this(symbol, LinearScale.toBase(scaleToBase), LinearScale.fromBase(scaleToBase));
    }

    EnergyUnits(String symbol, DoubleUnaryOperator toBaseConverter, DoubleUnaryOperator fromBaseToUnitConverter) {
        this.symbol = symbol;
        this.toBaseConverter = toBaseConverter;
        this.fromBaseToUnitConverter = fromBaseToUnitConverter;
    }

    @Override
    public String getSymbol() {
        return symbol;
    }

    @Override
    public EnergyUnit getBaseUnit() {
        return JOULE;
    }

    @Override
    public double toValueInBaseUnit(double valueInThisUnit) {
        return toBaseConverter.applyAsDouble(valueInThisUnit);
    }

    @Override
    public double fromValueInBaseUnit(double valueInBaseUnit) {
        return fromBaseToUnitConverter.applyAsDouble(valueInBaseUnit);
    }

    public static EnergyUnit fromSymbol(String rawSymbol) {
        if (rawSymbol == null || rawSymbol.isBlank()) {
            return JOULE;
        }
        UnitPrefixCaseGuard.refuse(List.of(values()), rawSymbol);
        // The exact symbol first: MJ and mJ differ only by case, and the comparison below ignores it.
        for (EnergyUnit unit : values()) {
            if (unit.getSymbol().equals(rawSymbol.trim())) {
                return unit;
            }
        }
        String requestedSymbol = unifySymbol(rawSymbol);
        for (EnergyUnit unit : values()) {
            String currentSymbol = unifySymbol(unit.getSymbol());
            if (currentSymbol.equalsIgnoreCase(requestedSymbol)) {
                return unit;
            }
        }
        throw new UnitSystemParseException("Unsupported unit symbol: " + "{" + rawSymbol + "}." + " Target class: "
                + EnergyUnits.class.getSimpleName());
    }

    private static String unifySymbol(String inputString) {
        return StringTransformer.of(inputString)
                .trimLowerAndClean()
                .toString();
    }

}