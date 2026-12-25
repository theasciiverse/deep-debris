package debris;

import debris.assets.Language;
import debris.cube.ability.Ability;
import debris.cube.ability.TutorialAbility;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.shorts.ShortList;
import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class TextUtil {
    private static final Logger LOGGER = LogManager.getLogger();

    public static final int NUMBER_CHARACTER_START = 48;

    public static final char[] superscriptSmall = new char[]{
            'ᵃ','ᵇ','ᶜ','ᵈ','ᵉ','ᶠ','ᵍ','ʰ','ᶤ','ʲ','ᵏ','ˡ','ᵐ','ᶰ','ᵒ','ᵖ','ᵟ','ʳ','ˢ','ᵗ','ᵘ','ᵛ','ᵂ','ˣ','ʸ','ᶻ'
    };

    public static String translate(String key) {
        try {
            return Game.getInstance().getSettings().language.bundle.getString(key);
        } catch(NullPointerException|MissingResourceException e) {
            try { //Try again in English.
                return Language.EN_GB.bundle.getString(key);
            } catch(NullPointerException|MissingResourceException e2) {
                return key; //Return the translation key if all else fails.
            }
        }
    }

    public static String translate(String key, char[] chars) {
        try {
            String base = TextUtil.translate(key);

            //Immediately return if there are no listed keys. As then, there should also be no brackets.
            if(chars == null || chars.length == 0) {return base;}

            ShortList startBracketPositions = new ShortArrayList();
            ShortList endBracketPositions = new ShortArrayList();


            //Acquire bracket positions.
            for(int i = 0; i < base.length(); i++) {
                if(base.charAt(i) == '{') {
                    startBracketPositions.add((short)i);
                } else if(base.charAt(i) == '}') {
                    endBracketPositions.add((short)i);
                }
            }
            //Parse the values in brackets, and replace them.
            String parsed = base;
            String param;
            String dataVal;
            int paramVal;
            for(int i = 0; i < startBracketPositions.size(); i++) {
                param = base.substring(startBracketPositions.getShort(i), endBracketPositions.getShort(i)+1); //The
                // brackets param for customData[] to acquire. Includes brackets.
                paramVal = Integer.parseInt(param.substring(1, param.length()-1)); //The customData[] index to acquire.
                dataVal = String.valueOf(chars[paramVal]);
                parsed = parsed.replace(param, "`"+dataVal+"`");
            }
            return parsed;
        } catch(NullPointerException|MissingResourceException e) {
            LogManager.getRootLogger().warn("Menu hint could not be translated: {}! Likely, no value for the key exists.", key);
            return key;
        }
    }

    /**
     * Similar to translate(), but with additional parsing mechanisms for ability custom data markers.
     * @param ability The ability associated with the translation.
     * @param key     The ability key to translate.
     * @return The translated ability.
     */
    public static String translateAbility(String key, Ability ability) {
        try {
            String base = Game.getInstance().getSettings().language.bundle.getString(key);
            ShortList startBracketPositions = new ShortArrayList();
            ShortList endBracketPositions = new ShortArrayList();

            //Acquire bracket positions.
            for(int i = 0; i < base.length(); i++) {
                if(base.charAt(i) == '{') {
                    startBracketPositions.add((short)i);
                } else if(base.charAt(i) == '}') {
                    endBracketPositions.add((short)i);
                }
            }
            //Parse the values in brackets, and replace them.
            String parsed = base;
            String param;
            String dataVal;
            int paramVal;
            boolean abilityUsesChars = ability instanceof TutorialAbility;
            for(int i = 0; i < startBracketPositions.size(); i++) {
                param = base.substring(startBracketPositions.getShort(i), endBracketPositions.getShort(i)+1); //The
                // brackets param for customData[] to acquire. Includes brackets.
                paramVal = Integer.parseInt(param.substring(1, param.length()-1)); //The customData[] index to acquire.
                dataVal =
                        String.valueOf(ability.customData[paramVal]).replaceAll("0*$", "").replaceAll("\\.$", "");
                //Remove all trailing zeroes.
                parsed = parsed.replace(param, abilityUsesChars ? String.valueOf((char)Integer.valueOf(dataVal).intValue()) : dataVal);
            }
            return parsed;
        } catch(NullPointerException|MissingResourceException e) {
            LOGGER.warn("Ability could not be translated: {}! Either no value for the key exists, or "+
                    "translation-required customData is not defined in constructor.", ability.id);
            return key;
        }
    }

    public static List<String> fitText(String str, short width) {
        str = str.trim();

        StringBuilder formatting = new StringBuilder();
        //Format string to fit width.
        for(char c : str.toCharArray()) {
            formatting.append(c);
            String lastLine = formatting.substring(Math.max(0, formatting.lastIndexOf("\n")));
            if(lastLine.length() > width) {
                int lastSpace = formatting.lastIndexOf(" ");
                formatting.insert(lastSpace+1, "\n");
            }
        }
        return new ArrayList<>(List.of(formatting.toString().split("\n")));
    }

    /**
     * Identifies if a given string contains the names of abilities, tracking every index.
     * @param str      The string which may contain an ability name.
     * @param compared The array of abilities to detect from.
     * @return For every name detected, the first index of the ability name found, the length of the ability's alias,
     * and a boolean short determining if the ability is 'special.' If none discovered, returns an empty list.
     */
    public static ShortList containsAbilityNameAll(String str, Ability[] compared) {
        String alias;
        ShortList nameList = new ShortArrayList();
        String div;
        short divIndex;
        for(Ability a : compared) {
            div = str;
            alias = a.getAlias();
            while(!div.isEmpty()) {
                if(div.contains(alias)) {
                    divIndex = (short)(div.indexOf(alias));
                    nameList.add((short)(divIndex+(str.length()-div.length())));
                    nameList.add((short)alias.length());
                    nameList.add((short)(a.isSpecial() ? 1 : 0));
                    div = div.substring(divIndex+alias.length()-1);
                } else {
                    break;
                }
            }
        }
        return nameList;
    }

    public static boolean startsUpperCase(String str) {
        String first = String.valueOf(str.charAt(0));
        return first.equals(first.toUpperCase());
    }

    public static String startUpperCase(String str) {
        return str.substring(0, 1).toUpperCase()+str.substring(1);
    }

    public static long parseSeed(String seed) {
        if(seed.isEmpty()) {
            return new Random().nextLong();
        } else if(seed.matches("\\d+")) {
            return Long.parseLong(seed); //All numbers.
        } else { //Letters, too.
            seed = seed.substring(0, 1).repeat(3)+seed.substring(1);
            long longSeed = 0;
            for(char c : seed.toCharArray()) {
                longSeed = 31L*longSeed+c;
            }
            return longSeed;
        }
    }

    /**
     * @param seed   The seed by which to generate the syllables.
     * @param origin The inclusive minimum bound for the character count.
     * @param bound  The exclusive maximum bound for the character count.
     * @return A random series of consonant-vowel pairs, which halts when the final character meets the provided bound.
     */
    public static String randomSyllables(long seed, int origin, int bound) {
        char[] vowels = new char[]{'a', 'i', 'u', 'e', 'o'};
        char[] consonants = new char[]{'b', 'd', 'f', 'g', 'h', 'j', 'k', 'l', 'm', 'n', 'p', 'q', 'r', 't', 'v', 'w'
                , 'x', 'y', 'z'};
        UniformRandomProvider rand = RandomSource.ISAAC.create(seed);
        StringBuilder word = new StringBuilder();

        int lastSpace = 0;
        int limit = rand.nextInt(origin, bound);
        for(int i = 0; word.length() < limit; i++) {
            if(word.length()-lastSpace > 1 && word.length() < limit-2 && rand.nextInt(8) == 0) {
                word.append(' ');
                lastSpace = word.length();
            } else if(i%2 == 0) {
                word.append(vowels[rand.nextInt(vowels.length)]);
                if(rand.nextInt(7) == 0) {word.append(vowels[rand.nextInt(vowels.length)]);}
            } //If even, vowel, and possibly another vowel.
            else {word.append(consonants[rand.nextInt(consonants.length)]);} //If odd, consonant.
        }
        return word.toString().trim();
    }

    public static String getFactionLetter(int faction) {
        return switch(faction) {
            case 0 -> "P";
            case 1 -> "N";
            case 2 -> "E";
            case 3 -> "C";
            default -> String.valueOf(faction);
        };
    }

    public static String standardDateFormat() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy-HH.mm.ss"));
    }

    public static String applyCrippledScientificNotation(long toNotate) {
        boolean isPositive = Math.abs(toNotate)==toNotate;
        long absNum = Math.abs(toNotate);

        if(absNum < 1000) {return String.valueOf(toNotate);}
        else if(absNum > 999999999999999999L) {return (isPositive ? "" : "-")+"9.9O";}

        char[] parsed = String.valueOf(absNum).toCharArray();
        StringBuilder notated = new StringBuilder(isPositive ? "" : "-");
        notated.append(parsed[0]);
        if(parsed[1] != 48) { //If next digit is zero, don't include decimal, as we're rounding to two decimal points.
            notated.append('.');
            notated.append(parsed[1]);
        }
        //Add the total number of digits, up to 'o' (11), starting at 'a' for a value of '4.'
        notated.append(superscriptSmall[(Math.min(11, parsed.length-4))]);

        //If at the end of the day, the notation is somehow longer, don't. Prefer the original value in this if equal.
        String originalVal = String.valueOf(toNotate);
        if(notated.length() >= originalVal.length()) {return originalVal;}

        return notated.toString();
    }

    public static String faction2IntMapToPrettyString(Int2IntMap faction2IntMap) {
        if(faction2IntMap == null || faction2IntMap.isEmpty()) {return "";}

        StringBuilder strBuilder = new StringBuilder();

        int longest = String.valueOf(faction2IntMap.values().intStream().asLongStream().map(i-> i > 0 ? i : Math.abs(i)*10).max().getAsLong()).length();
        int numSpacing = Math.max(6, longest+1);

        int key;
        int val;
        for(Int2IntMap.Entry entry : faction2IntMap.int2IntEntrySet()) {
            key = entry.getIntKey();
            val = entry.getIntValue();

            strBuilder.append(String.format("%6s%"+numSpacing+"d\n", getFactionLetter(key), val));
        }

        return strBuilder.toString();

    }

    public static boolean stringBool2Bool(String bool) {
        bool = bool.toLowerCase().strip().trim();
        if(bool.equals("true") || bool.equals("1")) {
            return true;
        } else if(bool.equals("false") || bool.equals("0")) {
            return false;
        }
        LOGGER.warn("Expected boolean value. Received \"{}\". Interpreting as `false`...", bool);
        return false;
    }
}
