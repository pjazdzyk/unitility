package com.synerset.unitility.unitsystem.common;

import com.synerset.unitility.unitsystem.CalculableQuantity;
import com.synerset.unitility.unitsystem.PhysicalQuantity;

import java.util.Objects;

public class Thickness implements CalculableQuantity<DistanceUnit, Thickness> {

    public static final Thickness PHYSICAL_MIN_LIMIT = Thickness.ofMeters(0);
    private final double value;
    private final double baseValue;
    private final DistanceUnit unitType;

    public Thickness(double value, DistanceUnit unitType) {
        this.value = value;
        if (unitType == null) {
            unitType = DistanceUnits.METER;
        }
        this.unitType = unitType;
        this.baseValue = unitType.toValueInBaseUnit(value);
    }

    // Static factory methods
    public static Thickness of(double value, DistanceUnit unit) {
        return new Thickness(value, unit);
    }

    public static Thickness of(double value, String unitSymbol) {
        DistanceUnit resolvedUnit = DistanceUnits.fromSymbol(unitSymbol);
        return new Thickness(value, resolvedUnit);
    }

    public static Thickness ofMeters(double value) {
        return new Thickness(value, DistanceUnits.METER);
    }

    public static Thickness ofCentimeters(double value) {
        return new Thickness(value, DistanceUnits.CENTIMETER);
    }

    public static Thickness ofMillimeters(double value) {
        return new Thickness(value, DistanceUnits.MILLIMETER);
    }

    public static Thickness ofKilometers(double value) {
        return new Thickness(value, DistanceUnits.KILOMETER);
    }

    public static Thickness ofMiles(double value) {
        return new Thickness(value, DistanceUnits.MILE);
    }

    public static Thickness ofNauticalMiles(double value) {
        return new Thickness(value, DistanceUnits.NAUTICAL_MILE);
    }

    public static Thickness ofFeet(double value) {
        return new Thickness(value, DistanceUnits.FEET);
    }

    public static Thickness ofInches(double value) {
        return new Thickness(value, DistanceUnits.INCH);
    }

    public static Thickness ofYards(double value) {
        return new Thickness(value, DistanceUnits.YARD);
    }

    public static Thickness ofDecameters(double value) {
        return new Thickness(value, DistanceUnits.DECAMETER);
    }

    public static Thickness ofHectometers(double value) {
        return new Thickness(value, DistanceUnits.HECTOMETER);
    }

    public static Thickness ofDataMiles(double value) {
        return new Thickness(value, DistanceUnits.DATAMILE);
    }

    public static Thickness ofMicrometers(double value) {
        return new Thickness(value, DistanceUnits.MICROMETER);
    }

    public static Thickness ofMils(double value) {
        return new Thickness(value, DistanceUnits.MIL);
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
    public DistanceUnit getUnit() {
        return unitType;
    }

    @Override
    public Thickness toBaseUnit() {
        double valueInBaseUnit = unitType.toValueInBaseUnit(value);
        return of(valueInBaseUnit, unitType.getBaseUnit());
    }

    @Override
    public Thickness toUnit(DistanceUnit targetUnit) {
        double valueInMeters = unitType.toValueInBaseUnit(value);
        double valueInTargetUnit = targetUnit.fromValueInBaseUnit(valueInMeters);
        return Thickness.of(valueInTargetUnit, targetUnit);
    }

    @Override
    public Thickness toUnit(String targetUnit) {
        DistanceUnit resolvedUnit = DistanceUnits.fromSymbol(targetUnit);
        return toUnit(resolvedUnit);
    }

    @Override
    public Thickness withValue(double value) {
        return Thickness.of(value, unitType);
    }

    // Convert to target unit
    public Thickness toMeter() {
        return toUnit(DistanceUnits.METER);
    }

    public Thickness toCentimeter() {
        return toUnit(DistanceUnits.CENTIMETER);
    }

    public Thickness toMillimeter() {
        return toUnit(DistanceUnits.MILLIMETER);
    }

    public Thickness toKilometer() {
        return toUnit(DistanceUnits.KILOMETER);
    }

    public Thickness toMile() {
        return toUnit(DistanceUnits.MILE);
    }

    public Thickness toNauticalMile() {
        return toUnit(DistanceUnits.NAUTICAL_MILE);
    }

    public Thickness toFeet() {
        return toUnit(DistanceUnits.FEET);
    }

    public Thickness toInch() {
        return toUnit(DistanceUnits.INCH);
    }

    public Thickness toYard() {
        return toUnit(DistanceUnits.YARD);
    }

    public Thickness toDecameter() {
        return toUnit(DistanceUnits.DECAMETER);
    }

    public Thickness toHectometer() {
        return toUnit(DistanceUnits.HECTOMETER);
    }

    public Thickness toDataMile() {
        return toUnit(DistanceUnits.DATAMILE);
    }

    public Thickness toMicrometer() {
        return toUnit(DistanceUnits.MICROMETER);
    }

    public Thickness toMil() {
        return toUnit(DistanceUnits.MIL);
    }

    // Get value in target unit
    public double getInMeters() {
        return getInUnit(DistanceUnits.METER);
    }

    public double getInCentimeters() {
        return getInUnit(DistanceUnits.CENTIMETER);
    }

    public double getInMillimeters() {
        return getInUnit(DistanceUnits.MILLIMETER);
    }

    public double getInKilometers() {
        return getInUnit(DistanceUnits.KILOMETER);
    }

    public double getInMiles() {
        return getInUnit(DistanceUnits.MILE);
    }

    public double getInNauticalMiles() {
        return getInUnit(DistanceUnits.NAUTICAL_MILE);
    }

    public double getInFeet() {
        return getInUnit(DistanceUnits.FEET);
    }

    public double getInInches() {
        return getInUnit(DistanceUnits.INCH);
    }

    public double getInYards() {
        return getInUnit(DistanceUnits.YARD);
    }

    public double getInDecameters() {
        return getInUnit(DistanceUnits.DECAMETER);
    }

    public double getInHectometers() {
        return getInUnit(DistanceUnits.HECTOMETER);
    }

    public double getInDataMiles() {
        return getInUnit(DistanceUnits.DATAMILE);
    }

    public double getInMicrometers() {
        return getInUnit(DistanceUnits.MICROMETER);
    }

    public double getInMils() {
        return getInUnit(DistanceUnits.MIL);
    }

    public static Thickness of(PhysicalQuantity<? extends DistanceUnit> distanceType) {
        return Thickness.of(distanceType.getValue(), distanceType.getUnit());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Thickness inputQuantity = (Thickness) o;
        return Double.compare(inputQuantity.toBaseUnit().getValue(), baseValue) == 0 && Objects.equals(unitType.getBaseUnit(), inputQuantity.getUnit().getBaseUnit());
    }

    @Override
    public int hashCode() {
        return Objects.hash(baseValue, unitType.getBaseUnit());
    }

    @Override
    public String toString() {
        return "Thickness{" + value + " " + unitType.getSymbol() + '}';
    }

}