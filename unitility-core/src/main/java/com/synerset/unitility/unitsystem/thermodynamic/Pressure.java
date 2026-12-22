package com.synerset.unitility.unitsystem.thermodynamic;

import com.synerset.unitility.unitsystem.CalculableQuantity;

import java.util.Objects;

public class Pressure implements CalculableQuantity<PressureUnit, Pressure> {

    public static final Pressure STANDARD_ATMOSPHERE = Pressure.ofPascal(101_325);
    public static final Pressure TECHNICAL_ATMOSPHERE = Pressure.ofPascal(98_067);
    private final double value;
    private final double baseValue;
    private final PressureUnit unitType;

    public Pressure(double value, PressureUnit unitType) {
        this.value = value;
        if (unitType == null) {
            unitType = PressureUnits.PASCAL;
        }
        this.unitType = unitType;
        this.baseValue = unitType.toValueInBaseUnit(value);
    }

    // Static factory methods
    public static Pressure of(double value, PressureUnit unit) {
        return new Pressure(value, unit);
    }

    public static Pressure of(double value, String unitSymbol) {
        PressureUnit resolvedUnit = PressureUnits.fromSymbol(unitSymbol);
        return new Pressure(value, resolvedUnit);
    }

    public static Pressure ofPascal(double value) {
        return new Pressure(value, PressureUnits.PASCAL);
    }

    public static Pressure ofHectoPascal(double value) {
        return new Pressure(value, PressureUnits.HECTOPASCAL);
    }

    public static Pressure ofKiloPascal(double value) {
        return new Pressure(value, PressureUnits.KILOPASCAL);
    }

    public static Pressure ofMegaPascal(double value) {
        return new Pressure(value, PressureUnits.MEGAPASCAL);
    }

    public static Pressure ofBar(double value) {
        return new Pressure(value, PressureUnits.BAR);
    }

    public static Pressure ofMilliBar(double value) {
        return new Pressure(value, PressureUnits.MILLIBAR);
    }

    public static Pressure ofPsi(double value) {
        return new Pressure(value, PressureUnits.PSI);
    }

    public static Pressure ofTorr(double value) {
        return new Pressure(value, PressureUnits.TORR);
    }

    public static Pressure ofMetreOfWater10(double value) {
        return new Pressure(value, PressureUnits.METRE_OF_WATER_10);
    }

    public static Pressure ofMetreOfWater60(double value) {
        return new Pressure(value, PressureUnits.METRE_OF_WATER_60);
    }

    public static Pressure ofMetreOfWater95(double value) {
        return new Pressure(value, PressureUnits.METRE_OF_WATER_95);
    }

    /** Conventional inch of water, 249.08891 Pa exactly, as in ventilation data and the inH₂O/100ft gradient. */
    public static Pressure ofInchOfWater(double value) {
        return new Pressure(value, PressureUnits.INCH_OF_WATER);
    }

    /** Inch of water column on the 10 °C water basis of {@link #ofMetreOfWater10(double)}, 249.0148 Pa. */
    public static Pressure ofInchOfWater10(double value) {
        return new Pressure(value, PressureUnits.INCH_OF_WATER_10);
    }

    public static Pressure ofMillimetreOfMercury10(double value) {
        return new Pressure(value, PressureUnits.MILLIMETRE_OF_MERCURY_10);
    }

    public static Pressure ofMillimetreOfMercury60(double value) {
        return new Pressure(value, PressureUnits.MILLIMETRE_OF_MERCURY_60);
    }

    public static Pressure ofMillimetreOfMercury95(double value) {
        return new Pressure(value, PressureUnits.MILLIMETRE_OF_MERCURY_95);
    }

    public static Pressure ofAtmosphere(double value) {
        return new Pressure(value, PressureUnits.ATMOSPHERE);
    }

    public static Pressure ofPoundForcePerSquareFoot(double value) {
        return new Pressure(value, PressureUnits.PSF);
    }

    public static Pressure ofKilogramForcePerSquareCentimetre(double value) {
        return new Pressure(value, PressureUnits.KILOGRAM_FORCE_PER_SQUARE_CENTIMETRE);
    }

    public static Pressure ofInchOfMercury(double value) {
        return new Pressure(value, PressureUnits.INCH_OF_MERCURY);
    }

    public static Pressure ofFootOfWater(double value) {
        return new Pressure(value, PressureUnits.FOOT_OF_WATER);
    }

    public static Pressure ofMillimetreOfWater(double value) {
        return new Pressure(value, PressureUnits.MILLIMETRE_OF_WATER);
    }

    @Override
    public double getValue() {
        return value;
    }

    @Override
    public double getBaseValue() {
        return baseValue;
    }

    @Override
    public PressureUnit getUnit() {
        return unitType;
    }

    @Override
    public Pressure toBaseUnit() {
        double valueInBaseUnit = unitType.toValueInBaseUnit(value);
        return of(valueInBaseUnit, unitType.getBaseUnit());
    }

    @Override
    public Pressure toUnit(PressureUnit targetUnit) {
        double valueInPascal = unitType.toValueInBaseUnit(value);
        double valueInTargetUnit = targetUnit.fromValueInBaseUnit(valueInPascal);
        return Pressure.of(valueInTargetUnit, targetUnit);
    }

    @Override
    public Pressure toUnit(String targetUnit) {
        PressureUnit resolvedUnit = PressureUnits.fromSymbol(targetUnit);
        return toUnit(resolvedUnit);
    }

    @Override
    public Pressure withValue(double value) {
        return Pressure.of(value, unitType);
    }

    // Convert to target unit
    public Pressure toPascal() {
        return toUnit(PressureUnits.PASCAL);
    }

    public Pressure toHectoPascal() {
        return toUnit(PressureUnits.HECTOPASCAL);
    }

    public Pressure toKiloPascal() {
        return toUnit(PressureUnits.KILOPASCAL);
    }

    public Pressure toMegaPascal() {
        return toUnit(PressureUnits.MEGAPASCAL);
    }

    public Pressure toBar() {
        return toUnit(PressureUnits.BAR);
    }

    public Pressure toMilliBar() {
        return toUnit(PressureUnits.MILLIBAR);
    }

    public Pressure toPsi() {
        return toUnit(PressureUnits.PSI);
    }

    public Pressure toTorr() {
        return toUnit(PressureUnits.TORR);
    }

    public Pressure toMetreOfWater10() {
        return toUnit(PressureUnits.METRE_OF_WATER_10);
    }

    public Pressure toMetreOfWater60() {
        return toUnit(PressureUnits.METRE_OF_WATER_60);
    }

    public Pressure toMetreOfWater95() {
        return toUnit(PressureUnits.METRE_OF_WATER_95);
    }

    public Pressure toInchOfWater() {
        return toUnit(PressureUnits.INCH_OF_WATER);
    }

    public Pressure toInchOfWater10() {
        return toUnit(PressureUnits.INCH_OF_WATER_10);
    }

    public Pressure toMillimetreOfMercury10() {
        return toUnit(PressureUnits.MILLIMETRE_OF_MERCURY_10);
    }

    public Pressure toMillimetreOfMercury60() {
        return toUnit(PressureUnits.MILLIMETRE_OF_MERCURY_60);
    }

    public Pressure toMillimetreOfMercury95() {
        return toUnit(PressureUnits.MILLIMETRE_OF_MERCURY_95);
    }

    public Pressure toAtmosphere() {
        return toUnit(PressureUnits.ATMOSPHERE);
    }

    public Pressure toPoundForcePerSquareFoot() {
        return toUnit(PressureUnits.PSF);
    }

    public Pressure toKilogramForcePerSquareCentimetre() {
        return toUnit(PressureUnits.KILOGRAM_FORCE_PER_SQUARE_CENTIMETRE);
    }

    public Pressure toInchOfMercury() {
        return toUnit(PressureUnits.INCH_OF_MERCURY);
    }

    public Pressure toFootOfWater() {
        return toUnit(PressureUnits.FOOT_OF_WATER);
    }

    public Pressure toMillimetreOfWater() {
        return toUnit(PressureUnits.MILLIMETRE_OF_WATER);
    }

    // Get value in target unit
    public double getInPascals() {
        return getInUnit(PressureUnits.PASCAL);
    }

    public double getInHectoPascals() {
        return getInUnit(PressureUnits.HECTOPASCAL);
    }

    public double getInKiloPascals() {
        return getInUnit(PressureUnits.KILOPASCAL);
    }

    public double getInMegaPascals() {
        return getInUnit(PressureUnits.MEGAPASCAL);
    }

    public double getInBar() {
        return getInUnit(PressureUnits.BAR);
    }

    public double getInMilliBar() {
        return getInUnit(PressureUnits.MILLIBAR);
    }

    public double getInPsi() {
        return getInUnit(PressureUnits.PSI);
    }

    public double getInTorr() {
        return getInUnit(PressureUnits.TORR);
    }

    public double getInMetreOfWater10() {
        return getInUnit(PressureUnits.METRE_OF_WATER_10);
    }

    public double getInMetreOfWater60() {
        return getInUnit(PressureUnits.METRE_OF_WATER_60);
    }

    public double getInMetreOfWater95() {
        return getInUnit(PressureUnits.METRE_OF_WATER_95);
    }

    public double getInInchOfWater() {
        return getInUnit(PressureUnits.INCH_OF_WATER);
    }

    public double getInInchOfWater10() {
        return getInUnit(PressureUnits.INCH_OF_WATER_10);
    }

    public double getInMillimetreOfMercury10() {
        return getInUnit(PressureUnits.MILLIMETRE_OF_MERCURY_10);
    }

    public double getInMillimetreOfMercury60() {
        return getInUnit(PressureUnits.MILLIMETRE_OF_MERCURY_60);
    }

    public double getInMillimetreOfMercury95() {
        return getInUnit(PressureUnits.MILLIMETRE_OF_MERCURY_95);
    }

    public double getInAtmospheres() {
        return getInUnit(PressureUnits.ATMOSPHERE);
    }

    public double getInPoundForcePerSquareFoot() {
        return getInUnit(PressureUnits.PSF);
    }

    public double getInKilogramForcePerSquareCentimetres() {
        return getInUnit(PressureUnits.KILOGRAM_FORCE_PER_SQUARE_CENTIMETRE);
    }

    public double getInInchOfMercury() {
        return getInUnit(PressureUnits.INCH_OF_MERCURY);
    }

    public double getInFootOfWater() {
        return getInUnit(PressureUnits.FOOT_OF_WATER);
    }

    public double getInMillimetreOfWater() {
        return getInUnit(PressureUnits.MILLIMETRE_OF_WATER);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pressure inputQuantity = (Pressure) o;
        return Double.compare(inputQuantity.toBaseUnit().getValue(), baseValue) == 0 && Objects.equals(unitType.getBaseUnit(), inputQuantity.getUnit().getBaseUnit());
    }

    @Override
    public int hashCode() {
        return Objects.hash(baseValue, unitType.getBaseUnit());
    }

    @Override
    public String toString() {
        return "Pressure{" + value + " " + unitType.getSymbol() + '}';
    }

}

