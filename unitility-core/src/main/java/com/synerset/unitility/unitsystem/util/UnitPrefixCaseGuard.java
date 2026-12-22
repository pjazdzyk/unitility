package com.synerset.unitility.unitsystem.util;

import com.synerset.unitility.unitsystem.Unit;
import com.synerset.unitility.unitsystem.exceptions.UnitSystemParseException;

import java.util.ArrayList;
import java.util.List;

/**
 * Refuses a symbol whose first letter swaps the case of an SI prefix, before any case-insensitive reading
 * can turn it into the wrong unit by a factor of a billion.
 *
 * <p>Power and pressure have no milli unit, so {@code mW} and {@code mPa} read as {@code MW} and {@code MPa}
 * once the letter case is dropped. A written symbol is refused when all three rules hold:
 *
 * <ol>
 *   <li>no unit of the quantity has it as its exact symbol or alternative, after the usual spelling
 *       clean-up with the case kept;</li>
 *   <li>it differs from a supported symbol only in its first letter, {@code m} against {@code M};</li>
 *   <li>that letter is an SI prefix there: the quantity also has the symbol without it, {@code Pa} for
 *       {@code MPa}, {@code W} for {@code MW}, {@code Wh} for {@code MWh}, {@code J/kg} for {@code MJ/kg},
 *       {@code bar} for {@code mbar}, {@code m} for {@code mm}, {@code g} for {@code mg}.</li>
 * </ol>
 *
 * <p>An all-lower-case or all-upper-case text ({@code mpa}, {@code mw}, {@code MBAR}, {@code mwh}) keeps its
 * present reading, because rule 2 needs the rest of the text to match the supported symbol's case. A text
 * whose first letter is not a prefix of the quantity ({@code Mph}, {@code Min}, {@code Mi}, {@code Mil})
 * keeps its reading too, because rule 3 does not hold: {@code in} is an inch in Distance, not a stripped
 * {@code min} in Time. Pairs where both spellings exist ({@code mJ} and {@code MJ}, {@code mV} and {@code MV})
 * fail rule 1 and keep their exact readings.
 *
 * <p>The parsing factory and every unit enum's {@code fromSymbol} call this one helper, so the rule holds on
 * both paths. The message names both symbols: {@code "mPa" is not a supported pressure unit. Letter case
 * decides here: m is milli, M is mega. Supported: "MPa".}
 */
public final class UnitPrefixCaseGuard {

    private UnitPrefixCaseGuard() {
    }

    /**
     * Throws when {@code writtenSymbol} is a case-swapped SI prefix of a supported symbol and no unit
     * supports it as written. Does nothing otherwise.
     *
     * @param units         the quantity's units, non-empty
     * @param writtenSymbol the symbol as it was written, case kept
     * @throws UnitSystemParseException when the three rules hold
     */
    public static void refuse(List<? extends Unit> units, String writtenSymbol) {
        if (units == null || units.isEmpty() || writtenSymbol == null) {
            return;
        }
        String written = UnitSymbolResolver.normalise(writtenSymbol.trim());
        if (written.length() < 2 || (written.charAt(0) != 'm' && written.charAt(0) != 'M')) {
            return;
        }
        List<String> supportedCleaned = new ArrayList<>();
        List<String> supportedAsWritten = new ArrayList<>();
        for (Unit unit : units) {
            collectSpelling(supportedCleaned, supportedAsWritten, unit.getSymbol());
            for (String alternative : unit.getAlternativeSymbols()) {
                collectSpelling(supportedCleaned, supportedAsWritten, alternative);
            }
        }
        if (supportedCleaned.contains(written)) {
            return;
        }
        for (int i = 0; i < supportedCleaned.size(); i++) {
            String candidate = supportedCleaned.get(i);
            if (candidate.length() != written.length() || !isPrefixCaseSwap(written.charAt(0), candidate.charAt(0))) {
                continue;
            }
            if (!candidate.substring(1).equals(written.substring(1))) {
                continue;
            }
            if (!supportedCleaned.contains(written.substring(1))) {
                continue;
            }
            throw new UnitSystemParseException('"' + writtenSymbol.trim() + "\" is not a supported "
                    + quantityName(units) + " unit. Letter case decides here: m is milli, M is mega. Supported: \""
                    + supportedAsWritten.get(i) + "\".");
        }
    }

    /** The two letters are {@code m} against {@code M}: the same prefix, opposite case. */
    private static boolean isPrefixCaseSwap(char writtenFirst, char candidateFirst) {
        return (writtenFirst == 'm' && candidateFirst == 'M') || (writtenFirst == 'M' && candidateFirst == 'm');
    }

    private static void collectSpelling(List<String> cleaned, List<String> asWritten, String spelling) {
        if (spelling == null || spelling.isBlank()) {
            return;
        }
        cleaned.add(UnitSymbolResolver.normalise(spelling.trim()));
        asWritten.add(spelling.trim());
    }

    /** The quantity's plain name for the message, from the units' enum: {@code PressureUnits} is pressure. */
    private static String quantityName(List<? extends Unit> units) {
        String simpleName = units.get(0).getClass().getSimpleName();
        if (simpleName.endsWith("Units")) {
            simpleName = simpleName.substring(0, simpleName.length() - "Units".length());
        }
        StringBuilder words = new StringBuilder();
        for (char letter : simpleName.toCharArray()) {
            if (Character.isUpperCase(letter) && !words.isEmpty()) {
                words.append(' ');
            }
            words.append(Character.toLowerCase(letter));
        }
        return words.isEmpty() ? "this" : words.toString();
    }
}