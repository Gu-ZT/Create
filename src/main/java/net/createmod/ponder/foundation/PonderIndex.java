package net.createmod.ponder.foundation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.createmod.ponder.api.registration.PonderPlugin;

public class PonderIndex {
	private static final List<PonderPlugin> PLUGINS = new ArrayList<>();

	public static void addPlugin(PonderPlugin plugin) {
		PLUGINS.add(plugin);
	}

	public static List<PonderPlugin> getPlugins() {
		return Collections.unmodifiableList(PLUGINS);
	}

	public static boolean isPonderActive() {
		return false;
	}

	public static void register() {}

	public static void reload() {}
}
