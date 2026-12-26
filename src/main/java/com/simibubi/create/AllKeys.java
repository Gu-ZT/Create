package com.simibubi.create;

import java.util.function.BiConsumer;

import org.lwjgl.sdl.SDLMouse;

import com.mojang.blaze3d.platform.InputConstants;

import net.createmod.catnip.client.ConflictSafeKeyMapping;
import net.minecraft.client.KeyMapping;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyModifier;

@EventBusSubscriber(Dist.CLIENT)
public enum AllKeys {
	TOOL_MENU("toolmenu", InputConstants.KEY_LALT, "Focus Schematic Overlay"),
	ACTIVATE_TOOL(InputConstants.KEY_LCONTROL),
	TOOLBELT("toolbelt", InputConstants.KEY_LALT, "Access Nearby Toolboxes"),
	ROTATE_MENU("rotate_menu", InputConstants.UNKNOWN.getValue(), "Open Block Rotation Menu"),

	SHIFT_MODIFIER("shift_modifier", InputConstants.KEY_LSHIFT, "Shift Modifier", true),
	CTRL_MODIFIER("ctrl_modifier", InputConstants.KEY_LCONTROL, "Ctrl Modifier", true),
	ALT_MODIFIER("alt_modifier", InputConstants.KEY_LALT, "Alt Modifier", true),
	;

	public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Create.asResource("create"));

	private KeyMapping keybind;
	private final String description;
	private final String translation;
	private final int key;
	private final boolean modifiable;
	private final boolean conflictSafe;

	AllKeys(int defaultKey) {
		this("", defaultKey, "");
	}

	AllKeys(String description, int defaultKey, String translation) {
		this(description, defaultKey, translation, false);
	}

	AllKeys(String description, int defaultKey, String translation, boolean conflictSafe) {
		this.description = Create.ID + ".keyinfo." + description;
		this.key = defaultKey;
		this.modifiable = !description.isEmpty();
		this.translation = translation;
		this.conflictSafe = conflictSafe;
	}

	public static void provideLang(BiConsumer<String, String> consumer) {
		for (AllKeys key : values())
			if (key.modifiable)
				consumer.accept(key.description, key.translation);
	}

	@SubscribeEvent
	public static void register(RegisterKeyMappingsEvent event) {
		event.registerCategory(CATEGORY);
		for (AllKeys key : values()) {
			if (key.conflictSafe) {
				key.keybind = new ConflictSafeKeyMapping(key.description, key.key, CATEGORY);
			} else {
				key.keybind = new KeyMapping(key.description, key.key, CATEGORY);
			}
			if (!key.modifiable)
				continue;

			event.register(key.keybind);
		}
	}

	public KeyMapping getKeybind() {
		return keybind;
	}

	public boolean isPressed() {
		if (!modifiable)
			return isKeyDown(key);
		return keybind != null && keybind.isDown();
	}

	public String getBoundKey() {
		return keybind.getTranslatedKeyMessage()
			.getString()
			.toUpperCase();
	}

	public boolean doesModifierAndCodeMatch(int code) {
		if (keybind == null)
			return false;
		boolean codeMatches = code == keybind.getKey().getValue();

		boolean modifierMatches;
		KeyModifier modifier = keybind.getKeyModifier();
		if (modifier == KeyModifier.NONE) {
			modifierMatches = true;
		} else {
			modifierMatches = KeyModifier.getActiveModifiers().contains(modifier);
		}

		return codeMatches && modifierMatches;
	}

	public static boolean isKeyDown(int key) {
		if (key == InputConstants.UNKNOWN.getValue())
			return false;

		return InputConstants.isKeyDown(key);
	}

	public static boolean isMouseButtonDown(int button) {
		int buttons = SDLMouse.SDL_GetMouseState(null, null);
		int mask = switch (button) {
			case 0 -> SDLMouse.SDL_BUTTON_LMASK;
			case 1 -> SDLMouse.SDL_BUTTON_RMASK;
			case 2 -> SDLMouse.SDL_BUTTON_MMASK;
			default -> 1 << button;
		};
		return (buttons & mask) != 0;
	}

	public static boolean ctrlDown() {
		return CTRL_MODIFIER.keybind != null && CTRL_MODIFIER.keybind.isDown();
	}

	public static boolean shiftDown() {
		return SHIFT_MODIFIER.keybind != null && SHIFT_MODIFIER.keybind.isDown();
	}

	public static boolean altDown() {
		return ALT_MODIFIER.keybind != null && ALT_MODIFIER.keybind.isDown();
	}
}
