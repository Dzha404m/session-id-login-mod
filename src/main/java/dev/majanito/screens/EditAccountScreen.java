package dev.majanito.screens;

import dev.majanito.SessionIDLoginMod;
import dev.majanito.utils.APIUtils;
import dev.majanito.utils.FormattingUtils;
import dev.majanito.utils.SessionUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.realms.gui.screen.RealmsMainScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class EditAccountScreen extends Screen {
   private TextFieldWidget nameField;
   private TextFieldWidget skinUrlField;
   private ButtonWidget nameButton;
   private ButtonWidget skinButton;
   private Text currentTitle;

   public EditAccountScreen() {
      super(Text.literal(""));
      this.currentTitle = FormattingUtils.surroundWithObfuscated(
         Text.literal("Edit Account").formatted(Formatting.LIGHT_PURPLE), 5);
   }

   @Override
   protected void init() {
      int centerX = this.width / 2;
      int centerY = this.height / 2;

      this.nameField = new TextFieldWidget(this.textRenderer, centerX - 100, centerY - 40, 200, 20, Text.literal("New Username"));
      this.nameField.setMaxLength(16);
      this.nameField.setFocused(true);
      this.addDrawableChild(this.nameField);

      this.skinUrlField = new TextFieldWidget(this.textRenderer, centerX - 100, centerY, 200, 20, Text.literal("Skin URL"));
      this.skinUrlField.setMaxLength(2048);
      this.addDrawableChild(this.skinUrlField);

      this.nameButton = ButtonWidget.builder(Text.literal("Change Name"), button -> {
         String newName = this.nameField.getText().trim();
         Text result;
         if (!newName.isEmpty()) {
            if (newName.matches("^[a-zA-Z0-9_]{3,16}$")) {
               int statusCode = APIUtils.changeName(newName, SessionIDLoginMod.currentSession.getAccessToken());
               result = switch (statusCode) {
                  case 200 -> {
                     SessionIDLoginMod.currentSession = SessionUtils.createSession(
                        newName, SessionIDLoginMod.currentSession.getUuidOrNull(),
                        SessionIDLoginMod.currentSession.getAccessToken());
                     yield FormattingUtils.surroundWithObfuscated(Text.literal("Successfully changed name").formatted(Formatting.GREEN), 4);
                  }
                  case 400 -> FormattingUtils.surroundWithObfuscated(Text.literal("Invalid name").formatted(Formatting.RED), 7);
                  case 401 -> FormattingUtils.surroundWithObfuscated(Text.literal("Invalid token").formatted(Formatting.RED), 7);
                  case 403 -> FormattingUtils.surroundWithObfuscated(Text.literal("Name unavailable or changed recently").formatted(Formatting.RED), 2);
                  case 429 -> FormattingUtils.surroundWithObfuscated(Text.literal("Too many requests").formatted(Formatting.RED), 5);
                  default -> FormattingUtils.surroundWithObfuscated(Text.literal("Unknown error").formatted(Formatting.RED), 2);
               };
            } else {
               result = FormattingUtils.surroundWithObfuscated(Text.literal("Invalid name").formatted(Formatting.RED), 7);
            }
         } else {
            result = FormattingUtils.surroundWithObfuscated(Text.literal("Please input a name").formatted(Formatting.RED), 5);
         }
         this.currentTitle = result;
      }).dimensions(centerX - 100, centerY + 25, 97, 20).build();
      this.addDrawableChild(this.nameButton);

      this.skinButton = ButtonWidget.builder(Text.literal("Change Skin"), button -> {
         String skinUrl = this.skinUrlField.getText().trim();
         Text result;
         if (!skinUrl.isEmpty()) {
            int statusCode = APIUtils.changeSkin(skinUrl, SessionIDLoginMod.currentSession.getAccessToken());
            result = switch (statusCode) {
               case 200 -> FormattingUtils.surroundWithObfuscated(Text.literal("Successfully changed skin").formatted(Formatting.GREEN), 4);
               case 401 -> FormattingUtils.surroundWithObfuscated(Text.literal("Invalid token").formatted(Formatting.RED), 7);
               case 429 -> FormattingUtils.surroundWithObfuscated(Text.literal("Too many requests").formatted(Formatting.RED), 5);
               default -> FormattingUtils.surroundWithObfuscated(Text.literal("Invalid Skin").formatted(Formatting.RED), 7);
            };
         } else {
            result = FormattingUtils.surroundWithObfuscated(Text.literal("Please input a URL").formatted(Formatting.RED), 5);
         }
         this.currentTitle = result;
      }).dimensions(centerX + 3, centerY + 25, 97, 20).build();
      this.addDrawableChild(this.skinButton);

      ButtonWidget backButton = ButtonWidget.builder(Text.literal("Back"),
         button -> MinecraftClient.getInstance().setScreen(new MultiplayerScreen(new RealmsMainScreen(null))))
         .dimensions(centerX - 100, centerY + 50, 200, 20).build();
      this.addDrawableChild(backButton);

      if (SessionIDLoginMod.originalSession.equals(SessionIDLoginMod.currentSession)) {
         this.nameButton.active = false;
         this.skinButton.active = false;
         this.currentTitle = FormattingUtils.surroundWithObfuscated(
            Text.literal("Cannot modify original session").formatted(Formatting.DARK_RED), 4);
      }
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      this.renderBackground(context, mouseX, mouseY, delta);
      super.render(context, mouseX, mouseY, delta);
      context.drawTextWithShadow(this.textRenderer, Text.literal("Username:"), this.width / 2 - 100, this.height / 2 - 52, 0xA0A0A0);
      this.nameField.render(context, mouseX, mouseY, delta);
      context.drawTextWithShadow(this.textRenderer, Text.literal("Skin URL:"), this.width / 2 - 100, this.height / 2 - 10, 0xA0A0A0);
      this.skinUrlField.render(context, mouseX, mouseY, delta);
      context.drawCenteredTextWithShadow(this.textRenderer, this.currentTitle, this.width / 2, this.height / 2 - 75, 0xFFFFFF);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return this.nameField.keyPressed(keyCode, scanCode, modifiers)
         || this.skinUrlField.keyPressed(keyCode, scanCode, modifiers)
         || super.keyPressed(keyCode, scanCode, modifiers);
   }

   @Override
   public boolean charTyped(char chr, int modifiers) {
      return this.nameField.charTyped(chr, modifiers)
         || this.skinUrlField.charTyped(chr, modifiers)
         || super.charTyped(chr, modifiers);
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      boolean nameFocused = this.nameField.mouseClicked(mouseX, mouseY, button);
      boolean skinFocused = this.skinUrlField.mouseClicked(mouseX, mouseY, button);
      this.nameField.setFocused(nameFocused);
      this.skinUrlField.setFocused(skinFocused);
      return nameFocused || skinFocused || super.mouseClicked(mouseX, mouseY, button);
   }
}
