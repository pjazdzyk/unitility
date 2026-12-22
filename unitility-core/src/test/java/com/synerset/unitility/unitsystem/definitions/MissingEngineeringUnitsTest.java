package com.synerset.unitility.unitsystem.definitions;

import com.synerset.unitility.unitsystem.Unit;
import com.synerset.unitility.unitsystem.common.DistanceUnits;
import com.synerset.unitility.unitsystem.common.VolumeUnits;
import com.synerset.unitility.unitsystem.flow.MassFluxUnits;
import com.synerset.unitility.unitsystem.flow.MassFlowUnits;
import com.synerset.unitility.unitsystem.flow.NormalVolumetricFlowUnits;
import com.synerset.unitility.unitsystem.flow.VolumetricFlowUnits;
import com.synerset.unitility.unitsystem.humidity.HumidityRatioUnits;
import com.synerset.unitility.unitsystem.hydraulic.LinearResistanceUnits;
import com.synerset.unitility.unitsystem.thermodynamic.DensityUnits;
import com.synerset.unitility.unitsystem.thermodynamic.DynamicViscosityUnits;
import com.synerset.unitility.unitsystem.thermodynamic.EnergyUnits;
import com.synerset.unitility.unitsystem.thermodynamic.KinematicViscosityUnits;
import com.synerset.unitility.unitsystem.thermodynamic.PowerUnits;
import com.synerset.unitility.unitsystem.thermodynamic.PressureUnits;
import com.synerset.unitility.unitsystem.thermodynamic.SpecificEnthalpyUnits;
import com.synerset.unitility.unitsystem.thermodynamic.Temperature;
import com.synerset.unitility.unitsystem.thermodynamic.TemperatureUnits;
import com.synerset.unitility.unitsystem.thermodynamic.ThermalDiffusivityUnits;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

/**
 * The engineering units added in 5.4.0: every one against a factor computed here from its defining numbers, and
 * never read from {@code UnitDefinitions}, so a wrong factor and a wrong reading both fail. Also: the extra
 * spellings each new unit is read from, and the units that stay refused (a gauge unit, a bare ton, a therm).
 */
class MissingEngineeringUnitsTest {

    private static final double INCH = 0.0254;
    private static final double FOOT = 0.3048;
    private static final double POUND = 0.45359237;
    private static final double G_N = 9.80665;
    private static final double BTU_IT = 1055.05585262;

    private static Arguments row(String symbol, Unit unit, double expectedFactor) {
        return Arguments.of(symbol, unit, expectedFactor);
    }

    static Stream<Arguments> newUnits() {
        return Stream.of(
                // Pressure.
                row("inHg", PressureUnits.INCH_OF_MERCURY, INCH * 13595.1 * G_N), // 3386.388 64 Pa
                row("ftH₂O", PressureUnits.FOOT_OF_WATER, 12 * INCH * 1000.0 * G_N), // 2989.066 92 Pa
                row("mmH₂O", PressureUnits.MILLIMETRE_OF_WATER, 0.001 * 1000.0 * G_N), // 9.806 65 Pa
                row("atm", PressureUnits.ATMOSPHERE, 101325.0),
                row("psf", PressureUnits.PSF, 4.4482216152605 / (FOOT * FOOT)), // 47.880 26 Pa
                row("kgf/cm²", PressureUnits.KILOGRAM_FORCE_PER_SQUARE_CENTIMETRE, G_N * 10000.0), // 98 066.5 Pa
                // LinearResistance, in Pa/m.
                row("ftH₂O/100ft", LinearResistanceUnits.FOOT_OF_WATER_PER_100_FEET,
                        12 * INCH * 1000.0 * G_N / (100 * FOOT)), // 98.0665 Pa/m exactly
                row("mbar/m", LinearResistanceUnits.MILLIBAR_PER_METER, 100.0),
                row("mmH₂O/m", LinearResistanceUnits.MILLIMETRE_OF_WATER_PER_METER, G_N),
                // MassFlow, in kg/s.
                row("lb/h", MassFlowUnits.POUND_PER_HOUR, POUND / 3600),
                row("lb/min", MassFlowUnits.POUND_PER_MINUTE, POUND / 60),
                row("kg/min", MassFlowUnits.KILOGRAM_PER_MINUTE, 1.0 / 60),
                row("g/s", MassFlowUnits.GRAM_PER_SECOND, 0.001),
                // MassFlux, in kg/(m²·s).
                row("kg/(m²·h)", MassFluxUnits.KILOGRAM_PER_SQUARE_METER_HOUR, 1.0 / 3600),
                // VolumetricFlow, in m³/s.
                row("ft³/s", VolumetricFlowUnits.CUBIC_FEET_PER_SECOND, FOOT * FOOT * FOOT),
                row("ft³/h", VolumetricFlowUnits.CUBIC_FEET_PER_HOUR, FOOT * FOOT * FOOT / 3600),
                // NormalVolumetricFlow, in Nm³/s, the 60 °F and 15 °C reference states of scfm and Sm³/h.
                row("scfh", NormalVolumetricFlowUnits.STANDARD_CUBIC_FEET_PER_HOUR,
                        FOOT * FOOT * FOOT * 273.15 / ((60 + 459.67) / 1.8) / 3600),
                row("Sm³/min", NormalVolumetricFlowUnits.STANDARD_CUBIC_METERS_PER_MINUTE,
                        273.15 / 288.15 / 60),
                row("Sm³/s", NormalVolumetricFlowUnits.STANDARD_CUBIC_METERS_PER_SECOND, 273.15 / 288.15),
                // Power, in W.
                row("kBTU/h", PowerUnits.KILO_BTU_PER_HOUR, 1000 * BTU_IT / 3600),
                row("TR", PowerUnits.TON_OF_REFRIGERATION, 12000 * BTU_IT / 3600), // 3516.852 84 W
                row("kcal/h", PowerUnits.KILOCALORIE_PER_HOUR, 1000 * 4.1868 / 3600), // 1.163 W exactly
                // Energy, in J.
                row("GJ", EnergyUnits.GIGAJOULE, 1.0E9),
                row("MWh", EnergyUnits.MEGAWATT_HOUR, 1.0E6 * 3600), // 3.6E9 J
                row("kBTU", EnergyUnits.KILO_BTU, 1000 * BTU_IT),
                // DynamicViscosity, in Pa·s.
                row("mPa·s", DynamicViscosityUnits.MILLIPASCAL_SECOND, 1.0E-3),
                row("cP", DynamicViscosityUnits.CENTIPOISE, 0.1 / 100), // 1 cP = 1 mPa·s exactly
                row("µPa·s", DynamicViscosityUnits.MICROPASCAL_SECOND, 1.0E-6),
                row("lb/(ft·s)", DynamicViscosityUnits.POUND_PER_FOOT_SECOND, POUND / FOOT),
                row("lb/(ft·h)", DynamicViscosityUnits.POUND_PER_FOOT_HOUR, POUND / FOOT / 3600),
                // KinematicViscosity and ThermalDiffusivity, in m²/s.
                row("mm²/s", KinematicViscosityUnits.SQUARE_MILLIMETRE_PER_SECOND, 1.0E-6),
                row("cSt", KinematicViscosityUnits.CENTISTOKES, 1.0E-6), // 1 cSt = 1 mm²/s exactly
                row("mm²/s", ThermalDiffusivityUnits.SQUARE_MILLIMETRE_PER_SECOND, 1.0E-6),
                // Density, in kg/m³; SpecificEnthalpy, in J/kg; Volume, in m³.
                row("g/cm³", DensityUnits.GRAM_PER_CUBIC_CENTIMETER, 0.001 / 1.0E-6), // 1000
                row("kg/l", DensityUnits.KILOGRAM_PER_LITRE, 1.0 / 0.001), // 1000
                row("MJ/kg", SpecificEnthalpyUnits.MEGAJOULE_PER_KILOGRAM, 1.0E6),
                row("in³", VolumeUnits.CUBIC_INCH, INCH * INCH * INCH), // 1.638 706 4E-5
                // HumidityRatio: a grain cancels the pound, 1/7000 exactly.
                row("gr/lb", HumidityRatioUnits.GRAIN_PER_POUND, 1.0 / 7000),
                // Lengths.
                row("µm", DistanceUnits.MICROMETER, 1.0E-6),
                row("mil", DistanceUnits.MIL, 0.001 * INCH) // 2.54E-5 m
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("newUnits")
    @DisplayName("every new unit: its factor is the independently computed one, and it round-trips through base")
    void factorAndRoundTrip(String symbol, Unit unit, double expectedFactor) {
        assertThat(unit.getSymbol()).isEqualTo(symbol);
        double factor = unit.toValueInBaseUnit(1.0);
        assertThat(factor).as("%s factor", symbol).isCloseTo(expectedFactor, within(Math.abs(expectedFactor) * 1E-12));
        assertThat(unit.fromValueInBaseUnit(expectedFactor)).as("%s back from base", symbol)
                .isCloseTo(1.0, within(1E-12));
    }

    @Test
    @DisplayName("absolute Rankine: K = °R × 5/9, so 491.67 °R is the ice point and 0 °R is absolute zero")
    void rankineIsAbsolute() {
        TemperatureUnits rankine = TemperatureUnits.RANKINE;
        assertThat(rankine.toValueInBaseUnit(491.67)).isCloseTo(273.15, within(1E-12));
        assertThat(rankine.toValueInBaseUnit(0.0)).isEqualTo(0.0);
        assertThat(Temperature.of(300.0, TemperatureUnits.RANKINE).toCelsius().getValue())
                .isCloseTo(300.0 * 5.0 / 9.0 - 273.15, within(1E-12));
    }

    @Test
    @DisplayName("the extra spellings each new unit is read from reach that unit")
    void extraSpellings() {
        assertThat(PressureUnits.fromSymbol("ftWC")).isEqualTo(PressureUnits.FOOT_OF_WATER);
        assertThat(PressureUnits.fromSymbol("ftWG")).isEqualTo(PressureUnits.FOOT_OF_WATER);
        assertThat(PressureUnits.fromSymbol("mmWC")).isEqualTo(PressureUnits.MILLIMETRE_OF_WATER);
        assertThat(PressureUnits.fromSymbol("mmWG")).isEqualTo(PressureUnits.MILLIMETRE_OF_WATER);
        assertThat(MassFlowUnits.fromSymbol("lbm/h")).isEqualTo(MassFlowUnits.POUND_PER_HOUR);
        assertThat(MassFlowUnits.fromSymbol("pph")).isEqualTo(MassFlowUnits.POUND_PER_HOUR);
        assertThat(MassFlowUnits.fromSymbol("lbm/min")).isEqualTo(MassFlowUnits.POUND_PER_MINUTE);
        assertThat(MassFlowUnits.fromSymbol("lbm/s")).isEqualTo(MassFlowUnits.POUND_PER_SECOND);
        assertThat(VolumetricFlowUnits.fromSymbol("cfs")).isEqualTo(VolumetricFlowUnits.CUBIC_FEET_PER_SECOND);
        assertThat(VolumetricFlowUnits.fromSymbol("cfh")).isEqualTo(VolumetricFlowUnits.CUBIC_FEET_PER_HOUR);
        assertThat(PowerUnits.fromSymbol("MBH")).isEqualTo(PowerUnits.KILO_BTU_PER_HOUR);
        assertThat(PowerUnits.fromSymbol("mbh")).isEqualTo(PowerUnits.KILO_BTU_PER_HOUR);
        assertThat(PowerUnits.fromSymbol("tonR")).isEqualTo(PowerUnits.TON_OF_REFRIGERATION);
        assertThat(PowerUnits.fromSymbol("RT")).isEqualTo(PowerUnits.TON_OF_REFRIGERATION);
        assertThat(DistanceUnits.fromSymbol("um")).isEqualTo(DistanceUnits.MICROMETER);
        assertThat(DistanceUnits.fromSymbol("thou")).isEqualTo(DistanceUnits.MIL);
    }

    @Test
    @DisplayName("a gauge unit, a bare ton and a therm stay refused: no unit carries a reference pressure")
    void refusedSymbols() {
        assertThatThrownBy(() -> PressureUnits.fromSymbol("psig"))
                .isInstanceOf(com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException.class);
        assertThatThrownBy(() -> PressureUnits.fromSymbol("barg"))
                .isInstanceOf(com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException.class);
        assertThatThrownBy(() -> com.synerset.unitility.unitsystem.common.MassUnits.fromSymbol("ton"))
                .isInstanceOf(com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException.class);
        assertThatThrownBy(() -> PowerUnits.fromSymbol("therm"))
                .isInstanceOf(com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException.class);
        assertThatThrownBy(() -> EnergyUnits.fromSymbol("therm"))
                .isInstanceOf(com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException.class);
    }

    @Test
    @DisplayName("mH2O keeps its present meaning: the 10 °C metre of water, not a new conventional unit")
    void metreOfWaterKeepsItsMeaning() {
        assertThat(PressureUnits.fromSymbol("mH2O")).isEqualTo(PressureUnits.METRE_OF_WATER_10);
        assertThat(PressureUnits.METRE_OF_WATER_10.toValueInBaseUnit(1.0))
                .isCloseTo(999.70247 * G_N, within(1E-9));
    }
}