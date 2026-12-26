package dev.engine_room.flywheel.api.task;

public interface Plan<C> {
	void execute(TaskExecutor taskExecutor, C context, Runnable onCompletion);

	default void execute(TaskExecutor taskExecutor, C context) {
		execute(taskExecutor, context, () -> {});
	}

	Plan<C> then(Plan<C> plan);

	Plan<C> and(Plan<C> plan);
}
