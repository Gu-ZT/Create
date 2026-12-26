package net.createmod.catnip.platform;

import net.createmod.catnip.platform.services.FluidHelper;
import net.createmod.catnip.platform.services.NetworkHelper;
import net.createmod.catnip.platform.services.PlatformHelper;

public class CatnipServices {
	public static final NetworkHelper NETWORK = new NetworkHelper() {};
	public static final PlatformHelper PLATFORM = new PlatformHelper() {};
	public static final FluidHelper FLUID_RENDERER = new FluidHelper() {};
}
