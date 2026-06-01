package com.equitice.luxname;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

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

    public static MutableComponent fromLegacy(String input) {
        MutableComponent root = Component.empty();
        StringBuilder segment = new StringBuilder();
        List<ChatFormatting> active = new ArrayList<>();

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '§' && i + 1 < input.length()) {
                char code = Character.toLowerCase(input.charAt(i + 1));
                ChatFormatting fmt = fromCode(code);
                if (fmt != null) {
                    if (segment.length() > 0) { root.append(styledLiteral(segment.toString(), active)); segment.setLength(0); }
                    if (fmt == ChatFormatting.RESET) { active.clear(); }
                    else if (fmt.isColor()) { active.removeIf(ChatFormatting::isColor); active.add(0, fmt); }
                    else if (!active.contains(fmt)) { active.add(fmt); }
                    i++; continue;
                }
            }
            segment.append(c);
        }
        if (segment.length() > 0) root.append(styledLiteral(segment.toString(), active));
        return root;
    }

    private static MutableComponent styledLiteral(String text, List<ChatFormatting> formats) {
        MutableComponent c = Component.literal(text);
        if (formats.isEmpty()) return c;
        Style s = Style.EMPTY;
        for (ChatFormatting fmt : formats) s = s.applyFormat(fmt);
        return c.withStyle(s);
    }

    private static boolean isValid(char c) {
        return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f')
            || c == 'k' || c == 'l' || c == 'm' || c == 'n' || c == 'o' || c == 'r';
    }

    private static ChatFormatting fromCode(char code) {
        return switch (code) {
            case '0' -> ChatFormatting.BLACK;       case '1' -> ChatFormatting.DARK_BLUE;
            case '2' -> ChatFormatting.DARK_GREEN;  case '3' -> ChatFormatting.DARK_AQUA;
            case '4' -> ChatFormatting.DARK_RED;    case '5' -> ChatFormatting.DARK_PURPLE;
            case '6' -> ChatFormatting.GOLD;        case '7' -> ChatFormatting.GRAY;
            case '8' -> ChatFormatting.DARK_GRAY;   case '9' -> ChatFormatting.BLUE;
            case 'a' -> ChatFormatting.GREEN;       case 'b' -> ChatFormatting.AQUA;
            case 'c' -> ChatFormatting.RED;         case 'd' -> ChatFormatting.LIGHT_PURPLE;
            case 'e' -> ChatFormatting.YELLOW;      case 'f' -> ChatFormatting.WHITE;
            case 'k' -> ChatFormatting.OBFUSCATED;  case 'l' -> ChatFormatting.BOLD;
            case 'm' -> ChatFormatting.STRIKETHROUGH; case 'n' -> ChatFormatting.UNDERLINE;
            case 'o' -> ChatFormatting.ITALIC;      case 'r' -> ChatFormatting.RESET;
            default  -> null;
        };
    }
}
