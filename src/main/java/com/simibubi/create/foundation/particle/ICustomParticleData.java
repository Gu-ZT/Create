package com.simibubi.create.foundation.particle;

import com.mojang.serialization.MapCodec;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.registries.RegisterEvent;

import org.jetbrains.annotations.NotNull;

public interface ICustomParticleData<T extends ParticleOptions> {

	MapCodec<T> getCodec(ParticleType<T> type);

	StreamCodec<? super RegistryFriendlyByteBuf, T> getStreamCodec();

	default ParticleType<T> createType() {
		return new ParticleType<>(false) {

			@Override
			public @NotNull MapCodec<T> codec() {
				return ICustomParticleData.this.getCodec(this);
			}

			@Override
			public @NotNull StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
				return ICustomParticleData.this.getStreamCodec();
			}
		};
	}

	@OnlyIn(Dist.CLIENT)
	public ParticleProvider<T> getFactory();

	@OnlyIn(Dist.CLIENT)
	public default ParticleProvider<T> createProvider(ParticleType<T> type) {
		return getFactory();
	}

	@OnlyIn(Dist.CLIENT)
	public default void register(ParticleType<T> type, RegisterEvent.RegisterHelper<ParticleProvider<?>> helper) {
		Identifier id = BuiltInRegistries.PARTICLE_TYPE.getKey(type);
		if (id != null) {
			helper.register(id, createProvider(type));
		}
	}

}
