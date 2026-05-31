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

import java.io.IOException;

public class LoginScreen extends Screen {
   private TextFieldWidget sessionField;
   private ButtonWidget loginButton;
   private ButtonWidget restoreButton;
   private Text currentTitle;

   public LoginScreen() {
      super(Text.literal(""));
      this.currentTitle = FormattingUtils.surroundWithObfuscated(
         Text.literal("Input Session ID").formatted(Formatting.AQUA), 5);
   }

   @Override
   protected void init() {
      int centerX = this.width / 2;
      int centerY = this.height / 2;
      this.sessionField = new TextFieldWidget(this.textRenderer, centerX - 100, centerY, 200, 20, Text.literal("Session Input"));
      this.sessionField.setMaxLength(32767);
      this.sessionField.setText("");
      this.sessionField.setFocused(true);
      this.addDrawableChild(this.sessionField);

      this.loginButton = ButtonWidget.builder(Text.literal("Login"), button -> {
         String sessionInput = this.sessionField.getText().trim();
         if (!sessionInput.isEmpty()) {
            try {
               String[] sessionInfo = APIUtils.getProfileInfo(sessionInput);
               SessionUtils.setSession(SessionUtils.createSession(sessionInfo[0], sessionInfo[1], sessionInput));
               this.currentTitle = FormattingUtils.surroundWithObfuscated(
                  Text.literal("Logged in as: " + sessionInfo[0]).formatted(Formatting.GREEN), 5);
               this.restoreButton.active = true;
            } catch (RuntimeException | IOException e) {
               this.currentTitle = FormattingUtils.surroundWithObfuscated(
                  Text.literal("Invalid Session ID").formatted(Formatting.RED), 7);
            }
         } else {
            this.currentTitle = FormattingUtils.surroundWithObfuscated(
               Text.literal("Session ID cannot be empty").formatted(Formatting.RED), 5);
         }
      }).dimensions(centerX - 100, centerY + 25, 97, 20).build();
      this.addDrawableChild(this.loginButton);

      this.restoreButton = ButtonWidget.builder(Text.literal("Restore"), button -> {
         SessionUtils.restoreSession();
         this.currentTitle = FormattingUtils.surroundWithObfuscated(
            Text.literal("Restored original session").formatted(Formatting.GREEN), 7);
         this.loginButton.active = true;
         this.restoreButton.active = false;
      }).dimensions(centerX + 3, centerY + 25, 97, 20).build();
      this.addDrawableChild(this.restoreButton);

      ButtonWidget backButton = ButtonWidget.builder(Text.literal("Back"),
         button -> MinecraftClient.getInstance().setScreen(new MultiplayerScreen(new RealmsMainScreen(null))))
         .dimensions(centerX - 100, centerY + 50, 200, 20).build();
      this.addDrawableChild(backButton);

      if (SessionIDLoginMod.currentSession.equals(SessionIDLoginMod.originalSession)) {
         this.restoreButton.active = false;
      }
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      this.renderBackground(context, mouseX, mouseY, delta);
      super.render(context, mouseX, mouseY, delta);
      this.sessionField.render(context, mouseX, mouseY, delta);
      context.drawCenteredTextWithShadow(this.textRenderer, this.currentTitle, this.width / 2, this.height / 2 - 30, 0xFFFFFF);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return this.sessionField.keyPressed(keyCode, scanCode, modifiers) || this.sessionField.isFocused()
         || super.keyPressed(keyCode, scanCode, modifiers);
   }

   @Override
   public boolean charTyped(char chr, int modifiers) {
      return this.sessionField.charTyped(chr, modifiers) || super.charTyped(chr, modifiers);
   }
}
