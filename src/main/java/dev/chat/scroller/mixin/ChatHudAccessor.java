package dev.chat.scroller.mixin;

import net.minecraft.client.gui.hud.ChatHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChatHud.class)
public interface ChatHudAccessor {
    @Accessor("visibleMessages")
    java.util.List<?> chatscroller$getVisibleMessages();

    @Accessor("scrolledLines")
    int chatscroller$getScrolledLines();

    @Accessor("scrolledLines")
    void chatscroller$setScrolledLines(int value);
}
