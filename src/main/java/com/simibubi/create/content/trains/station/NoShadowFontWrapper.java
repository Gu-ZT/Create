package com.simibubi.create.content.trains.station;

import java.util.List;

import com.simibubi.create.foundation.mixin.accessor.FontAccessor;

import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

public class NoShadowFontWrapper extends Font {

	private final Font wrapped;

	public NoShadowFontWrapper(Font wrapped) {
		super(((FontAccessor) wrapped).create$getProvider());
		this.wrapped = wrapped;
	}

	@Override
	public PreparedText prepareText(String text, float x, float y, int color, boolean dropShadow, int backgroundColor) {
		return wrapped.prepareText(text, x, y, color, false, backgroundColor);
	}

	@Override
	public PreparedText prepareText(FormattedCharSequence text, float x, float y, int color, boolean dropShadow,
		boolean includeEmpty, int backgroundColor) {
		return wrapped.prepareText(text, x, y, color, false, includeEmpty, backgroundColor);
	}

	@Override
	public PreparedText prepare8xTextOutline(FormattedCharSequence text, float x, float y, int color) {
		return wrapped.prepare8xTextOutline(text, x, y, color);
	}

	@Override
	public TextRenderable prepareBackground(float x0, float y0, float x1, float y1, int color) {
		return wrapped.prepareBackground(x0, y0, x1, y1, color);
	}

	@Override
	public int wordWrapHeight(FormattedText pText, int pMaxWidth) {
		return wrapped.wordWrapHeight(pText, pMaxWidth);
	}

	@Override
	public String bidirectionalShaping(String pText) {
		return wrapped.bidirectionalShaping(pText);
	}

	@Override
	public int width(String pText) {
		return wrapped.width(pText);
	}

	@Override
	public int width(FormattedText pText) {
		return wrapped.width(pText);
	}

	@Override
	public int width(FormattedCharSequence pText) {
		return wrapped.width(pText);
	}

	@Override
	public String plainSubstrByWidth(String text, int maxWidth, boolean tail) {
		return wrapped.plainSubstrByWidth(text, maxWidth, tail);
	}

	@Override
	public String plainSubstrByWidth(String pText, int pMaxWidth) {
		return wrapped.plainSubstrByWidth(pText, pMaxWidth);
	}

	@Override
	public FormattedText substrByWidth(FormattedText pText, int pMaxWidth) {
		return wrapped.substrByWidth(pText, pMaxWidth);
	}

	@Override
	public List<FormattedCharSequence> split(FormattedText pText, int pMaxWidth) {
		return wrapped.split(pText, pMaxWidth);
	}

	@Override
	public List<FormattedText> splitIgnoringLanguage(FormattedText pText, int pMaxWidth) {
		return wrapped.splitIgnoringLanguage(pText, pMaxWidth);
	}

	@Override
	public boolean isBidirectional() {
		return wrapped.isBidirectional();
	}

	@Override
	public StringSplitter getSplitter() {
		return wrapped.getSplitter();
	}

}
