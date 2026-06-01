package com.equitice.luxname;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public class ColorCodeParser {

    public static String toLegacy(String input) {
        if (!input.contains("&")) return input;
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '&' && i + 1 < input.length()) {
                char next = input.charAt(i + 1);
                if (next == '&') { sb.append('&'); i++; }
                else if (isValid(Character.toLowerCase(next))) { sb.append('§').append(next); i++; }
                else { sb.append(c); }
            } else { sb.append(c); }
        }
        return sb.toString();
    }

    public static MutableText fromLegacy(String input) {
        MutableText root = Text.empty();
        StringBuilder segment = new StringBuilder();
        List<Formatting> active = new ArrayList<>();

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '§' && i + 1 < input.length()) {
                char code = Character.toLowerCase(input.charAt(i + 1));
                Formatting fmt = fromCode(code);
                if (fmt != null) {
                    if (segment.length() > 0) { root.append(styledLiteral(segment.toString(), active)); segment.setLength(0); }
                    if (fmt == Formatting.RESET) { active.clear(); }
                    else if (fmt.isColor()) { active.removeIf(Formatting::isColor); active.add(0, fmt); }
                    else if (!active.contains(fmt)) { active.add(fmt); }
                    i++; continue;
                }
            }
            segment.append(c);
        }
        if (segment.length() > 0) root.append(styledLiteral(segment.toString(), active));
        return root;
    }

    private static MutableText styledLiteral(String text, List<Formatting> formats) {
        MutableText t = Text.literal(text);
        if (formats.isEmpty()) return t;
        Style s = Style.EMPTY;
        for (Formatting fmt : formats) {
            if (fmt.isColor()) { s = s.withColor(fmt); }
            else { s = switch (fmt) {
                case BOLD -> s.withBold(true);
                case ITALIC -> s.withItalic(true);
                case UNDERLINE -> s.withUnderline(true);
                case STRIKETHROUGH -> s.withStrikethrough(true);
                case OBFUSCATED -> s.withObfuscated(true);
                default -> s;
            }; }
        }
        return t.setStyle(s);
    }

    private static boolean isValid(char c) {
        return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f')
            || c == 'k' || c == 'l' || c == 'm' || c == 'n' || c == 'o' || c == 'r';
    }

    private static Formatting fromCode(char code) {
        return switch (code) {
            case '0' -> Formatting.BLACK;       case '1' -> Formatting.DARK_BLUE;
            case '2' -> Formatting.DARK_GREEN;  case '3' -> Formatting.DARK_AQUA;
            case '4' -> Formatting.DARK_RED;    case '5' -> Formatting.DARK_PURPLE;
            case '6' -> Formatting.GOLD;        case '7' -> Formatting.GRAY;
            case '8' -> Formatting.DARK_GRAY;   case '9' -> Formatting.BLUE;
            case 'a' -> Formatting.GREEN;       case 'b' -> Formatting.AQUA;
            case 'c' -> Formatting.RED;         case 'd' -> Formatting.LIGHT_PURPLE;
            case 'e' -> Formatting.YELLOW;      case 'f' -> Formatting.WHITE;
            case 'k' -> Formatting.OBFUSCATED;  case 'l' -> Formatting.BOLD;
            case 'm' -> Formatting.STRIKETHROUGH; case 'n' -> Formatting.UNDERLINE;
            case 'o' -> Formatting.ITALIC;      case 'r' -> Formatting.RESET;
            default  -> null;
        };
    }
}
