package dev.chat.scroller.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatScreen.class)
public abstract class ChatScreenMixin {
    @Shadow protected abstract void setFocused(boolean focused);

    @Unique private boolean chatscroller$dragging;

    @Inject(method = "render", at = @At("TAIL"))
    private void chatscroller$render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ChatHud hud = MinecraftClient.getInstance().inGameHud.getChatHud();
        ChatHudAccessor access = (ChatHudAccessor) hud;
        int total = access.chatscroller$getVisibleMessages().size();
        if (total <= 1) return;

        int top = 20;
        int bottom = Math.max(top + 30, ((ChatScreen)(Object)this).height - 40);
        int trackHeight = bottom - top;
        int thumbHeight = Math.max(18, trackHeight * Math.min(10, total) / total);
        int maxScroll = Math.max(1, total - 10);
        int scroll = Math.max(0, Math.min(maxScroll, access.chatscroller$getScrolledLines()));
        int thumbTop = top + (trackHeight - thumbHeight) * scroll / maxScroll;
        int x = ((ChatScreen)(Object)this).width - 8;

        context.fill(x, top, x + 3, bottom, 0x66555555);
        context.fill(x - 1, thumbTop, x + 4, thumbTop + thumbHeight, 0xDDDDDDDD);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void chatscroller$mouseClicked(double mouseX, double mouseY, int button,
                                            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        if (button != 0) return;
        ChatHud hud = MinecraftClient.getInstance().inGameHud.getChatHud();
        ChatHudAccessor access = (ChatHudAccessor) hud;
        int total = access.chatscroller$getVisibleMessages().size();
        if (total <= 10) return;
        int x = ((ChatScreen)(Object)this).width - 12;
        int top = 20;
        int bottom = ((ChatScreen)(Object)this).height - 40;
        if (mouseX < x || mouseX > x + 10 || mouseY < top || mouseY > bottom) return;
        chatscroller$dragging = true;
        chatscroller$setFromMouse(mouseY, top, bottom, total, access);
        cir.setReturnValue(true);
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void chatscroller$mouseDragged(double mouseX, double mouseY, int button,
                                            double deltaX, double deltaY,
                                            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        if (!chatscroller$dragging) return;
        ChatHud hud = MinecraftClient.getInstance().inGameHud.getChatHud();
        ChatHudAccessor access = (ChatHudAccessor) hud;
        int total = access.chatscroller$getVisibleMessages().size();
        chatscroller$setFromMouse(mouseY, 20, ((ChatScreen)(Object)this).height - 40, total, access);
        cir.setReturnValue(true);
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"))
    private void chatscroller$mouseReleased(double mouseX, double mouseY, int button,
                                             org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        if (button == 0) chatscroller$dragging = false;
    }

    @Unique
    private void chatscroller$setFromMouse(double mouseY, int top, int bottom, int total, ChatHudAccessor access) {
        int maxScroll = Math.max(0, total - 10);
        double ratio = Math.max(0.0, Math.min(1.0, (mouseY - top) / Math.max(1.0, bottom - top)));
        access.chatscroller$setScrolledLines((int)Math.round(ratio * maxScroll));
    }
}
