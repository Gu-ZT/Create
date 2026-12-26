package dev.engine_room.flywheel.api.instance;

import dev.engine_room.flywheel.api.backend.BackendImplemented;
import dev.engine_room.flywheel.api.model.Model;

@BackendImplemented
public interface InstancerProvider {
	<I extends Instance> Instancer<I> instancer(InstanceType<I> type, Model model, int bias);

	default <I extends Instance> Instancer<I> instancer(InstanceType<I> type, Model model) {
		return instancer(type, model, 0);
	}
}
