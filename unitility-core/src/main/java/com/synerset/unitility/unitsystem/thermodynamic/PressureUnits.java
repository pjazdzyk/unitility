package com.synerset.unitility.unitsystem.thermodynamic;

import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;
import com.synerset.unitility.unitsystem.util.StringTransformer;
import com.synerset.unitility.unitsystem.definitions.LinearScale;
import com.synerset.unitility.unitsystem.definitions.UnitDefinitions;

import java.util.function.DoubleUnaryOperator;

public enum PressureUnits implements PressureUnit {

    PASCAL("Pa", 1.0),
    HECTOPASCAL("hPa", 1.0E2),
    KILOPASCAL("kPa", 1.0E3),
    MEGAPASCAL("MPa", 1.0E6),
    BAR("bar", UnitDefinitions.BAR),
    MILLIBAR("mbar", 1.0E2),
    TORR("Torr", UnitDefinitions.TORR),
    PSI("psi", UnitDefinitions.PSI),
    // [S1] standard atmosphere 1.013 25 E+05 Pa, exact.
    ATMOSPHERE("atm", UnitDefinitions.ATMOSPHERE),
    // [S1] pound-force per square foot 4.788 026 E+01 Pa, exact from lbf and foot.
    PSF("psf", UnitDefinitions.PSF),
    // Kilogram-force per square centimetre: 9.806 65 N / 10^-4 m^2 = 98 066.5 Pa exactly.
    KILOGRAM_FORCE_PER_SQUARE_CENTIMETRE("kgf/cm²", UnitDefinitions.KILOGRAM_FORCE_PER_SQUARE_CENTIMETRE),
    // Conventional inch of mercury: 0.0254 m x 13595.1 kg/m^3 x 9.806 65 m/s^2 = 3386.388 6... Pa.
    INCH_OF_MERCURY("inHg", UnitDefinitions.INCH_OF_MERCURY_CONVENTIONAL),
    // Property-based units, p = rho * g_n * h: the density is a property at a stated temperature, not a definition.
    // Water: NIST Chemistry WebBook densities at 1 atm (IAPWS-95), see UnitDefinitions.
    METRE_OF_WATER_10("mH₂O_10", UnitDefinitions.METRE_OF_WATER_10C),
    METRE_OF_WATER_60("mH₂O_60", UnitDefinitions.METRE_OF_WATER_60C),
    METRE_OF_WATER_95("mH₂O_95", UnitDefinitions.METRE_OF_WATER_95C),
    // The inch of water is the conventional one, as in ventilation practice and in the inH₂O/100ft gradient:
    // 0.0254 m × 9806.65 Pa/m = 249.08891 Pa, exactly.
    INCH_OF_WATER("inH₂O", UnitDefinitions.INCH_OF_WATER),
    // The property-based inch on the 10 °C water basis of mH₂O_10: 0.0254 m × 999.70247 kg/m³ × 9.80665 m/s² =
    // 249.014798... Pa. It is read only from its explicit symbol inH2O_10.
    INCH_OF_WATER_10("inH₂O_10", UnitDefinitions.INCH_OF_WATER_10C),
    // Conventional water columns: 12 conventional inches = 2989.066 92 Pa, and 1 conventional millimetre =
    // 9.806 65 Pa. Read also from the water column and water gauge spellings ftWC/ftWG and mmWC/mmWG.
    FOOT_OF_WATER("ftH₂O", UnitDefinitions.FOOT_OF_WATER),
    MILLIMETRE_OF_WATER("mmH₂O", UnitDefinitions.MILLIMETRE_OF_WATER),
    // Mercury: UNVERIFIED. No primary source for the density of mercury at 10, 60 or 95 °C was read, so these
    // factors are the 4.1.0 values, unchanged. NIST SP 811 fn 12: such units do not justify many digits anyway.
    MILLIMETRE_OF_MERCURY_10("mmHg_10", UnitDefinitions.MILLIMETRE_OF_MERCURY_10C),
    MILLIMETRE_OF_MERCURY_60("mmHg_60", UnitDefinitions.MILLIMETRE_OF_MERCURY_60C),
    MILLIMETRE_OF_MERCURY_95("mmHg_95", UnitDefinitions.MILLIMETRE_OF_MERCURY_95C);

    private final String symbol;
    private final DoubleUnaryOperator toBaseConverter;
    private final DoubleUnaryOperator fromBaseToUnitConverter;

    /**
     * A linear unit, declared by its scale to the base unit ({@code base = value * scaleToBase}). Both
     * converters are built from that one number (see {@link LinearScale}), so the inverse cannot disagree
     * with the forward.
     */
    PressureUnits(String symbol, double scaleToBase) {
        this(symbol, LinearScale.toBase(scaleToBase), LinearScale.fromBase(scaleToBase));
    }

    PressureUnits(String symbol, DoubleUnaryOperator toBaseConverter, DoubleUnaryOperator fromBaseToUnitConverter) {
        this.symbol = symbol;
        this.toBaseConverter = toBaseConverter;
        this.fromBaseToUnitConverter = fromBaseToUnitConverter;
    }

    @Override
    public String getSymbol() {
        return symbol;
    }

    @Override
    public PressureUnit getBaseUnit() {
        return PASCAL;
    }

    @Override
    public double toValueInBaseUnit(double valueInThisUnit) {
        return toBaseConverter.applyAsDouble(valueInThisUnit);
    }

    @Override
    public double fromValueInBaseUnit(double valueInBaseUnit) {
        return fromBaseToUnitConverter.applyAsDouble(valueInBaseUnit);
    }

    public static PressureUnit fromSymbol(String rawSymbol) {
        if (rawSymbol == null || rawSymbol.isBlank()) {
            return PASCAL;
        }
        String requestedSymbol = unifySymbol(rawSymbol);
        for (PressureUnit unit : values()) {
            if (hasMatchBeenFound(unit, requestedSymbol)) {
                return unit;
            }
        }
        throw new UnitSystemParseException("Unsupported unit symbol: " + "{" + rawSymbol + "}." + " Target class: "
                                           + PressureUnits.class.getSimpleName());
    }

    private static String unifySymbol(String inputString) {
        return StringTransformer.of(inputString)
                .trimLowerAndClean()
                .unifyAerialAndVol()
                .toString();
    }

    /** Water column and water gauge, the other names of the inch of water in ventilation data (inWC, inWG). */
    private static boolean isInchOfWaterAlias(String requestedSymbol) {
        return requestedSymbol.equalsIgnoreCase("inwc") || requestedSymbol.equalsIgnoreCase("inwg");
    }

    /** Water column and water gauge spellings of the conventional foot of water. */
    private static boolean isFootOfWaterAlias(String requestedSymbol) {
        return requestedSymbol.equalsIgnoreCase("ftwc") || requestedSymbol.equalsIgnoreCase("ftwg");
    }

    /** Water column and water gauge spellings of the conventional millimetre of water. */
    private static boolean isMillimetreOfWaterAlias(String requestedSymbol) {
        return requestedSymbol.equalsIgnoreCase("mmwc") || requestedSymbol.equalsIgnoreCase("mmwg");
    }

    private static boolean hasMatchBeenFound(PressureUnit currentUnit, String requestedSymbol) {
        String currentSymbol = unifySymbol(currentUnit.getSymbol());
        if (currentUnit == PressureUnits.METRE_OF_WATER_10 || currentUnit == PressureUnits.MILLIMETRE_OF_MERCURY_10) {
            String truncatedSymbol = currentSymbol.replace("10", "");
            return truncatedSymbol.equalsIgnoreCase(requestedSymbol) || currentSymbol.equalsIgnoreCase(requestedSymbol);
        }
        if (currentUnit == PressureUnits.INCH_OF_WATER) {
            return currentSymbol.equalsIgnoreCase(requestedSymbol) || isInchOfWaterAlias(requestedSymbol);
        }
        if (currentUnit == PressureUnits.FOOT_OF_WATER) {
            return currentSymbol.equalsIgnoreCase(requestedSymbol) || isFootOfWaterAlias(requestedSymbol);
        }
        if (currentUnit == PressureUnits.MILLIMETRE_OF_WATER) {
            return currentSymbol.equalsIgnoreCase(requestedSymbol) || isMillimetreOfWaterAlias(requestedSymbol);
        }
        return currentSymbol.equalsIgnoreCase(requestedSymbol);
    }

}