package com.synerset.unitility.unitsystem.util;

import com.synerset.unitility.unitsystem.PhysicalQuantity;
import com.synerset.unitility.unitsystem.Unit;
import com.synerset.unitility.unitsystem.common.Distance;
import com.synerset.unitility.unitsystem.common.DistanceUnits;
import com.synerset.unitility.unitsystem.common.Mass;
import com.synerset.unitility.unitsystem.common.MassUnits;
import com.synerset.unitility.unitsystem.common.Time;
import com.synerset.unitility.unitsystem.common.TimeUnits;
import com.synerset.unitility.unitsystem.common.Velocity;
import com.synerset.unitility.unitsystem.common.VelocityUnits;
import com.synerset.unitility.unitsystem.electric.Capacitance;
import com.synerset.unitility.unitsystem.electric.CapacitanceUnits;
import com.synerset.unitility.unitsystem.electric.Charge;
import com.synerset.unitility.unitsystem.electric.ChargeUnits;
import com.synerset.unitility.unitsystem.electric.Resistance;
import com.synerset.unitility.unitsystem.electric.ResistanceUnits;
import com.synerset.unitility.unitsystem.electric.Voltage;
import com.synerset.unitility.unitsystem.electric.VoltageUnits;
import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;
import com.synerset.unitility.unitsystem.thermodynamic.Energy;
import com.synerset.unitility.unitsystem.thermodynamic.EnergyUnits;
import com.synerset.unitility.unitsystem.thermodynamic.Power;
import com.synerset.unitility.unitsystem.thermodynamic.PowerUnits;
import com.synerset.unitility.unitsystem.thermodynamic.Pressure;
import com.synerset.unitility.unitsystem.thermodynamic.PressureUnits;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * A symbol whose first letter swaps the case of an SI prefix is refused, not read as the other unit: {@code mW}
 * is not megawatts and {@code mPa} is not megapascals, a factor of a billion apart. The refusal is generated
 * from the units themselves, so every quantity is covered, and the texts that must stay readable are pinned
 * here too: an all-lower-case or all-upper-case text keeps its present reading, a first letter that is not a
 * prefix of the quantity stays readable, and pairs where both spellings exist keep their exact readings.
 */
@DisplayName("Unit symbols: a case-swapped SI prefix is refused, everything else reads as before")
class UnitPrefixCaseSwapTest {

    private static final PhysicalQuantityParsingFactory FACTORY = PhysicalQuantityParsingFactory.getDefaultParsingFactory();

    @Test
    @DisplayName("every generated first-letter swap of a rule-3 symbol is refused, by the factory and by fromSymbol")
    @SuppressWarnings({"unchecked", "rawtypes"})
    void generatedPrefixSwapsAreRefused() throws Exception {
        SupportedQuantitiesRegistry registry = SupportedQuantitiesRegistry.getInstance();
        Set parseable = FACTORY.findAllRegisteredClasses();
        List<String> failures = new ArrayList<>();
        List<String> refused = new ArrayList<>();
        int checked = 0;
        for (PhysicalQuantityInfo info : registry.findAllSupportedQuantities()) {
            List<? extends Unit> units = registry.findUnitsByClass(info.quantityClass()).orElse(List.of());
            List<String> supported = cleanedSpellingsOf(units);
            for (Unit unit : units) {
                List<String> spellings = new ArrayList<>();
                spellings.add(unit.getSymbol());
                spellings.addAll(unit.getAlternativeSymbols());
                for (String spelling : spellings) {
                    String cleaned = UnitSymbolResolver.normalise(spelling.trim());
                    if (cleaned.length() < 2 || (cleaned.charAt(0) != 'm' && cleaned.charAt(0) != 'M')) {
                        continue;
                    }
                    // Rule 3: the first letter is an SI prefix here only when the quantity also has the
                    // symbol without it.
                    if (!supported.contains(cleaned.substring(1))) {
                        continue;
                    }
                    String swapped = (cleaned.charAt(0) == 'm' ? "M" : "m") + spelling.trim().substring(1);
                    // Rule 1: a pair where both spellings exist keeps both exact readings.
                    if (supported.contains(UnitSymbolResolver.normalise(swapped))) {
                        continue;
                    }
                    checked++;
                    refused.add(info.quantityClass().getSimpleName() + " \"" + swapped + "\"");
                    try {
                        Method fromSymbol = unit.getClass().getMethod("fromSymbol", String.class);
                        fromSymbol.invoke(null, swapped);
                        failures.add(unit.getClass().getSimpleName() + " fromSymbol(\"" + swapped + "\") read it");
                    } catch (NoSuchMethodException none) {
                        // The enum has no fromSymbol of its own; nothing to check on that path.
                    } catch (InvocationTargetException byEnum) {
                        if (!(byEnum.getCause() instanceof UnitSystemParseException)) {
                            failures.add(unit.getClass().getSimpleName() + " fromSymbol(\"" + swapped + "\"): "
                                    + byEnum.getCause());
                        }
                    }
                    if (parseable.contains(info.quantityClass())) {
                        try {
                            parseUnit(info.quantityClass(), "8 " + swapped);
                            failures.add(info.quantityClass().getSimpleName() + " \"8 " + swapped + "\" read it");
                        } catch (UnitSystemParseException expected) {
                            // Refused, as the rule asks.
                        } catch (RuntimeException other) {
                            failures.add(info.quantityClass().getSimpleName() + " \"8 " + swapped + "\": " + other);
                        }
                    }
                }
            }
        }
        assertThat(checked).isGreaterThanOrEqualTo(20);
        assertThat(failures).as("swapped prefixes that were not refused").isEmpty();
    }

    @Test
    @DisplayName("an all-lower-case or all-upper-case text keeps its present reading")
    void allLowerCaseOrAllUpperCaseTextsKeepTheirReading() {
        assertThat(parseUnit(Pressure.class, "8 mpa")).isEqualTo(PressureUnits.MEGAPASCAL);
        assertThat(PressureUnits.fromSymbol("mpa")).isEqualTo(PressureUnits.MEGAPASCAL);
        assertThat(parseUnit(Power.class, "8 mw")).isEqualTo(PowerUnits.MEGAWATT);
        assertThat(PowerUnits.fromSymbol("mw")).isEqualTo(PowerUnits.MEGAWATT);
        assertThat(parseUnit(Pressure.class, "8 MBAR")).isEqualTo(PressureUnits.MILLIBAR);
        assertThat(PressureUnits.fromSymbol("MBAR")).isEqualTo(PressureUnits.MILLIBAR);
        assertThat(parseUnit(Energy.class, "8 mwh")).isEqualTo(EnergyUnits.MEGAWATT_HOUR);
        assertThat(EnergyUnits.fromSymbol("mwh")).isEqualTo(EnergyUnits.MEGAWATT_HOUR);
    }

    @Test
    @DisplayName("a first letter that is not an SI prefix of the quantity stays readable")
    void lettersThatAreNotPrefixesStayReadable() {
        assertThat(parseUnit(Velocity.class, "8 Mph")).isEqualTo(VelocityUnits.MILES_PER_HOUR);
        assertThat(VelocityUnits.fromSymbol("Mph")).isEqualTo(VelocityUnits.MILES_PER_HOUR);
        assertThat(parseUnit(Time.class, "8 Min")).isEqualTo(TimeUnits.MINUTE);
        assertThat(TimeUnits.fromSymbol("Min")).isEqualTo(TimeUnits.MINUTE);
        assertThat(parseUnit(Distance.class, "8 Mi")).isEqualTo(DistanceUnits.MILE);
        assertThat(DistanceUnits.fromSymbol("Mi")).isEqualTo(DistanceUnits.MILE);
        assertThat(parseUnit(Distance.class, "8 Mil")).isEqualTo(DistanceUnits.MIL);
        assertThat(DistanceUnits.fromSymbol("Mil")).isEqualTo(DistanceUnits.MIL);
        // MM differs from mm in both letters, so only the first-letter rule is asked and it does not reach it.
        assertThat(parseUnit(Distance.class, "8 MM")).isEqualTo(DistanceUnits.MILLIMETER);
        assertThat(DistanceUnits.fromSymbol("MM")).isEqualTo(DistanceUnits.MILLIMETER);
    }

    @Test
    @DisplayName("a pair where both spellings exist keeps its exact readings")
    void pairsOfBothSpellingsKeepTheirReadings() {
        assertThat(parseUnit(Energy.class, "8 mJ")).isEqualTo(EnergyUnits.MILLIJOULE);
        assertThat(EnergyUnits.fromSymbol("mJ")).isEqualTo(EnergyUnits.MILLIJOULE);
        assertThat(parseUnit(Energy.class, "8 MJ")).isEqualTo(EnergyUnits.MEGAJOULE);
        assertThat(EnergyUnits.fromSymbol("MJ")).isEqualTo(EnergyUnits.MEGAJOULE);
        assertThat(parseUnit(Voltage.class, "8 mV")).isEqualTo(VoltageUnits.MILLIVOLT);
        assertThat(VoltageUnits.fromSymbol("mV")).isEqualTo(VoltageUnits.MILLIVOLT);
        assertThat(parseUnit(Voltage.class, "8 MV")).isEqualTo(VoltageUnits.MEGAVOLT);
        assertThat(VoltageUnits.fromSymbol("MV")).isEqualTo(VoltageUnits.MEGAVOLT);
        assertThat(parseUnit(Charge.class, "8 mC")).isEqualTo(ChargeUnits.MILLICOULOMB);
        assertThat(parseUnit(Charge.class, "8 MC")).isEqualTo(ChargeUnits.MEGACOULOMB);
        assertThat(parseUnit(Capacitance.class, "8 mF")).isEqualTo(CapacitanceUnits.MILLIFARAD);
        assertThat(parseUnit(Capacitance.class, "8 MF")).isEqualTo(CapacitanceUnits.MEGAFARAD);
        assertThat(parseUnit(Resistance.class, "8 mΩ")).isEqualTo(ResistanceUnits.MILLIOHM);
        assertThat(parseUnit(Resistance.class, "8 MΩ")).isEqualTo(ResistanceUnits.MEGAOHM);
        assertThat(parseUnit(Mass.class, "8 mg")).isEqualTo(MassUnits.MILLIGRAM);
    }

    @Test
    @DisplayName("the refusal names both symbols and says which letter means what")
    void refusalNamesBothSymbols() {
        String expected = "\"mPa\" is not a supported pressure unit. Letter case decides here: m is milli, M is mega."
                + " Supported: \"MPa\".";
        assertThatThrownBy(() -> parseUnit(Pressure.class, "8 mPa"))
                .isInstanceOf(UnitSystemParseException.class)
                .hasMessage(expected);
        assertThatThrownBy(() -> PressureUnits.fromSymbol("mPa"))
                .isInstanceOf(UnitSystemParseException.class)
                .hasMessage(expected);
        assertThatThrownBy(() -> parseUnit(Power.class, "8 mW"))
                .isInstanceOf(UnitSystemParseException.class)
                .hasMessage("\"mW\" is not a supported power unit. Letter case decides here: m is milli, M is mega."
                        + " Supported: \"MW\".");
        assertThatThrownBy(() -> PressureUnits.fromSymbol("Mbar"))
                .isInstanceOf(UnitSystemParseException.class)
                .hasMessage("\"Mbar\" is not a supported pressure unit. Letter case decides here: m is milli,"
                        + " M is mega. Supported: \"mbar\".");
    }

    /** The symbol and every alternative of every unit, spelling-cleaned with the case kept. */
    private static List<String> cleanedSpellingsOf(List<? extends Unit> units) {
        List<String> cleaned = new ArrayList<>();
        for (Unit unit : units) {
            if (!unit.getSymbol().isBlank()) {
                cleaned.add(UnitSymbolResolver.normalise(unit.getSymbol().trim()));
            }
            for (String alternative : unit.getAlternativeSymbols()) {
                if (!alternative.isBlank()) {
                    cleaned.add(UnitSymbolResolver.normalise(alternative.trim()));
                }
            }
        }
        return cleaned;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Unit parseUnit(Class quantityClass, String input) {
        PhysicalQuantity parsed = FACTORY.parse(quantityClass, input);
        return parsed.getUnit();
    }
}