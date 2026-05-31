package dev.majanito.utils;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public class FormattingUtils {
   public static Text surroundWithObfuscated(Text baseText, int count) {
      Style baseStyle = baseText.getStyle().withObfuscated(false);
      Style obfStyle = baseStyle.withObfuscated(true);
      String padding = "@".repeat(count);
      MutableText obfLeft = Text.literal(padding + " ").setStyle(obfStyle);
      MutableText obfRight = Text.literal(" " + padding).setStyle(obfStyle);
      MutableText middle = baseText.copy().setStyle(baseStyle);
      return Text.empty().append(obfLeft).append(middle).append(obfRight);
   }
}
