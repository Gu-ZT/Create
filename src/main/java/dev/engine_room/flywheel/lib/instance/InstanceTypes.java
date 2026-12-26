package dev.engine_room.flywheel.lib.instance;

import dev.engine_room.flywheel.api.instance.InstanceHandle;
import dev.engine_room.flywheel.api.instance.InstanceType;

public final class InstanceTypes {
	public static final InstanceType<TransformedInstance> TRANSFORMED = new InstanceType<>() {
		@Override
		public TransformedInstance create(InstanceHandle handle) {
			return new TransformedInstance(this, handle);
		}
	};

	private InstanceTypes() {
	}
}
