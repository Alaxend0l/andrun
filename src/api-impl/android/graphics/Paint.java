package android.graphics;

import android.atl.annotation.Export;
import java.util.Locale;

public class Paint {
	public static final int ANTI_ALIAS_FLAG = (1 << 0);
	public static final int FILTER_BITMAP_FLAG = (1 << 1);
	public static final int DITHER_FLAG = (1 << 2);
	public static final int UNDERLINE_TEXT_FLAG = (1 << 3);
	public static final int STRIKE_THRU_TEXT_FLAG = (1 << 4);
	public static final int FAKE_BOLD_TEXT_FLAG = (1 << 5);
	public static final int LINEAR_TEXT_FLAG = (1 << 6);
	public static final int SUBPIXEL_TEXT_FLAG = (1 << 7);
	public static final int DEV_KERN_TEXT_FLAG = (1 << 8);
	public static final int LCD_RENDER_TEXT_FLAG = (1 << 9);
	public static final int EMBEDDED_BITMAP_TEXT_FLAG = (1 << 10);
	public static final int AUTO_HINTING_TEXT_FLAG = (1 << 11);
	public static final int VERTICAL_TEXT_FLAG = (1 << 12);

	/* AOSP Paint.HINTING_* (the getHinting()/setHinting() enum, public since
	 * API 21); the fork declared neither the constants nor the state. */
	public static final int HINTING_AUTO = 0;
	public static final int HINTING_ON = 1;
	public static final int HINTING_OFF = 2;

	public long paint; // native paint
	private Xfermode xfermode;
	private Shader shader;
	private Typeface typeface;

	/* AOSP keeps these as plain Java state on the Paint (mFlags, mHinting,
	 * mStrokeMiter, mTextScaleX, mTextSkewX, mPathEffect, shadow-layer
	 * radius); drawing here goes through the native Gsk paint, but apps
	 * round-trip setter -> getter (getFlags() above all), so the values
	 * must be stored instead of returning constants. Defaults mirror AOSP:
	 * flags 0 (anti-alias off), miter 4.0, textScaleX 1.0, skewX 0.0,
	 * hinting HINTING_AUTO, no shadow layer. */
	private int atl_flags = 0;
	private int atl_hinting = HINTING_AUTO;
	private float atl_stroke_miter = 4.0f;
	private float atl_text_scale_x = 1.0f;
	private float atl_text_skew_x = 0.0f;
	private PathEffect atl_path_effect;
	private float atl_shadow_radius = 0.0f;
	private String atl_font_variation_settings;
	private Align align = Align.CENTER;
	private ColorFilter color_filter;

	public Paint() {
		paint = native_create();
	}

	public Paint(int flags) {
		this();
		setFlags(flags);
	}

	public Paint(Paint paint) {
		this.paint = native_clone(paint.paint); // the native shader reference is cloned too
		this.shader = paint.shader;
		this.typeface = paint.typeface;
		this.xfermode = paint.xfermode;
		this.align = paint.align;
		this.color_filter = paint.color_filter;
	}

	public void setColor(int color) {
		native_set_color(paint, color);
	}

	public void setARGB(int a, int r, int g, int b) {
		setColor(Color.argb(a, r, g, b));
	}

	@Export
	public int getColor() {
		return native_get_color(paint);
	}

	public void setAlpha(int a) {
		native_set_alpha(paint, a);
	}

	public int getAlpha() {
		return native_get_alpha(paint);
	}

	public void setAntiAlias(boolean aa) {
		atl_flags = aa ? (atl_flags | ANTI_ALIAS_FLAG) : (atl_flags & ~ANTI_ALIAS_FLAG);
	}

	public boolean isAntiAlias() {
		return (atl_flags & ANTI_ALIAS_FLAG) != 0;
	}

	/* AOSP parses the "tag value, tag value" grammar (4-letter axis tag or
	 * numeric axis id, then a float), returns false leaving the settings
	 * unchanged on malformed input, and null clears them. */
	public boolean setFontVariationSettings(String fvs) {
		if (fvs == null) {
			atl_font_variation_settings = null;
			return true;
		}
		for (String part : fvs.split(",")) {
			String[] kv = part.trim().split("\\s+");
			if (kv.length != 2)
				return false;
			boolean tag_ok = kv[0].length() == 4;
			for (int i = 0; i < kv[0].length(); i++) {
				char c = kv[0].charAt(i);
				if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')))
					tag_ok = false;
			}
			if (!tag_ok) {
				try {
					Integer.parseInt(kv[0]);
				} catch (NumberFormatException e) {
					return false;
				}
			}
			try {
				Float.parseFloat(kv[1]);
			} catch (NumberFormatException e) {
				return false;
			}
		}
		atl_font_variation_settings = fvs;
		return true;
	}

	/* AOSP Paint.getFontVariationSettings() (API 26): the last accepted
	 * string, or null when never set / cleared. */
	public String getFontVariationSettings() {
		return atl_font_variation_settings;
	}

	public void setStrokeWidth(float width) {
		native_set_stroke_width(paint, width);
	}
	public void setTextSize(float size) {
		native_set_text_size(paint, size);
	}

	public Typeface setTypeface(Typeface typeface) {
		this.typeface = typeface; // drawing doesn't use it yet: text-and-fonts.md step 8
		return typeface;
	}
	public void getTextBounds(String text, int start, int end, Rect bounds) {
		if (end > text.length())
			end = text.length();
		native_get_text_bounds(paint, text.substring(start, end), bounds);
	}
	public void getTextBounds(char[] text, int index, int count, Rect bounds) {
		native_get_text_bounds(paint, new String(text, index, count), bounds);
	}
	public int getTextWidths(String text, int start, int end, float[] widths) {
		Rect bounds = new Rect();
		native_get_text_bounds(paint, text.substring(start, end), bounds);
		return bounds.width();
	}
	public void setFilterBitmap(boolean filter) {
		atl_flags = filter ? (atl_flags | FILTER_BITMAP_FLAG) : (atl_flags & ~FILTER_BITMAP_FLAG);
	}

	public void setFlags(int flags) {
		/* AOSP replaces the whole flag word; the previous body only ever
		 * turned anti-aliasing on. */
		atl_flags = flags;
	}

	public void setStyle(Style style) {
		native_set_style(paint, style.ordinal());
	}

	public float ascent() {
		return -getTextSize();
	}

	public float measureText(char[] text, int index, int count) { return 10; }
	public float measureText(String text, int start, int end) {
		return (end - start) * getTextSize() * .6f;
	}
	public float measureText(String text) {
		return measureText(text, 0, text.length());
	}
	public float measureText(CharSequence text, int start, int end) {
		return measureText(text.toString(), start, end);
	}

	public ColorFilter setColorFilter(ColorFilter colorFilter) {
		if (colorFilter instanceof PorterDuffColorFilter) {
			PorterDuffColorFilter porterDuff = (PorterDuffColorFilter)colorFilter;
			native_set_color_filter(paint, porterDuff.getMode().ordinal(), porterDuff.getColor());
		} else {
			native_set_color_filter(paint, -1, 0);
		}
		color_filter = colorFilter;
		return colorFilter;
	}

	public ColorFilter getColorFilter() {
		return color_filter;
	}

	public Shader setShader(Shader shader) {
		this.shader = shader;
		native_set_shader(paint, shader != null ? shader.native_shader : 0);
		return shader;
	}

	public enum Style {
		/**
		 * Geometry and text drawn with this style will be filled, ignoring all
		 * stroke-related settings in the paint.
		 */
		FILL,
		/**
		 * Geometry and text drawn with this style will be stroked, respecting
		 * the stroke-related fields on the paint.
		 */
		STROKE,
		/**
		 * Geometry and text drawn with this style will be both filled and
		 * stroked at the same time, respecting the stroke-related fields on
		 * the paint. This mode can give unexpected results if the geometry
		 * is oriented counter-clockwise. This restriction does not apply to
		 * either FILL or STROKE.
		 */
		FILL_AND_STROKE;

		public static final Style values[] = Style.values();
	}

	public static class FontMetrics {
		/**
		 * The maximum distance above the baseline for the tallest glyph in
		 * the font at a given text size.
		 */
		public float top;
		/**
		 * The recommended distance above the baseline for singled spaced text.
		 */
		public float ascent;
		/**
		 * The recommended distance below the baseline for singled spaced text.
		 */
		public float descent;
		/**
		 * The maximum distance below the baseline for the lowest glyph in
		 * the font at a given text size.
		 */
		public float bottom;
		/**
		 * The recommended additional space to add between lines of text.
		 */
		public float leading;
	}

	public static class FontMetricsInt {
		public int top;
		public int ascent;
		public int descent;
		public int bottom;
		public int leading;

		@Override
		public String toString() {
			return "FontMetricsInt: top=" + top + " ascent=" + ascent + " descent=" + descent + " bottom=" + bottom + " leading=" + leading;
		}
	}

	public /*native*/ int getFlags() { return atl_flags; }

	public /*native*/ int getHinting() { return atl_hinting; }
	public /*native*/ void setHinting(int mode) { atl_hinting = mode; }

	public /*native*/ void setDither(boolean dither) {
		atl_flags = dither ? (atl_flags | DITHER_FLAG) : (atl_flags & ~DITHER_FLAG);
	}
	public boolean isDither() {
		return (atl_flags & DITHER_FLAG) != 0;
	}

	public /*native*/ void setLinearText(boolean linearText) {
		atl_flags = linearText ? (atl_flags | LINEAR_TEXT_FLAG) : (atl_flags & ~LINEAR_TEXT_FLAG);
	}
	public /*native*/ void setSubpixelText(boolean subpixelText) {
		atl_flags = subpixelText ? (atl_flags | SUBPIXEL_TEXT_FLAG) : (atl_flags & ~SUBPIXEL_TEXT_FLAG);
	}
	public /*native*/ void setUnderlineText(boolean underlineText) {
		atl_flags = underlineText ? (atl_flags | UNDERLINE_TEXT_FLAG) : (atl_flags & ~UNDERLINE_TEXT_FLAG);
	}
	public /*native*/ void setStrikeThruText(boolean strikeThruText) {
		atl_flags = strikeThruText ? (atl_flags | STRIKE_THRU_TEXT_FLAG) : (atl_flags & ~STRIKE_THRU_TEXT_FLAG);
	}
	public /*native*/ void setFakeBoldText(boolean fakeBoldText) {
		atl_flags = fakeBoldText ? (atl_flags | FAKE_BOLD_TEXT_FLAG) : (atl_flags & ~FAKE_BOLD_TEXT_FLAG);
	}

	public float getStrokeWidth() {
		return native_get_stroke_width(paint);
	}

	public /*native*/ float getStrokeMiter() { return atl_stroke_miter; }
	public /*native*/ void setStrokeMiter(float miter) { atl_stroke_miter = miter; }
	public /*native*/ float getTextSize() {
		return native_get_text_size(paint);
	}

	public /*native*/ float getTextScaleX() { return atl_text_scale_x; }
	public /*native*/ void setTextScaleX(float scaleX) { atl_text_scale_x = scaleX; }
	public /*native*/ float getTextSkewX() { return atl_text_skew_x; }
	public /*native*/ void setTextSkewX(float skewX) { atl_text_skew_x = skewX; }

	public /*native*/ float descent() { return 0; }
	public float getFontMetrics(FontMetrics metrics) {
		return native_get_font_metrics(paint, metrics);
	}
	public int getFontMetricsInt(FontMetricsInt fmi) {
		return native_get_font_metrics_int(paint, fmi);
	}

	/* AOSP keeps the layer's radius and hasShadowLayer() tests radius > 0;
	 * the fork's Gsk drawing does not paint the shadow yet (text-and-fonts
	 * step 8 family), but apps branch on hasShadowLayer(), so the radius is
	 * stored rather than the answer being hard-coded false. */
	public void setShadowLayer(float radius, float dx, float dy, int color) {
		atl_shadow_radius = radius;
	}

	public Xfermode setXfermode(Xfermode xfermode) {
		this.xfermode = xfermode;
		return xfermode;
	}

	public Xfermode getXfermode() {
		return xfermode;
	}

	public void setBlendMode(BlendMode blendmode) {
		setXfermode(blendmode == null ? null : blendmode.getXfermode());
	}

	public BlendMode getBlendMode() {
		if (this.xfermode instanceof PorterDuffXfermode) {
			return BlendMode.fromValue(((PorterDuffXfermode)this.xfermode).porterDuffMode);
		}
		return null;
	}

	public void setLetterSpacing(float spacing) {}

	public enum Cap {
		/**
		 * The stroke ends with the path, and does not project beyond it.
		 */
		BUTT,
		/**
		 * The stroke projects out as a semicircle, with the center at the
		 * end of the path.
		 */
		ROUND,
		/**
		 * The stroke projects out as a square, with the center at the end
		 * of the path.
		 */
		SQUARE;

		public static final Cap values[] = Cap.values();
	}

	public enum Join {
		/**
		 * The outer edges of a join meet at a sharp angle
		 */
		MITER,
		/**
		 * The outer edges of a join meet in a circular arc.
		 */
		ROUND,
		/**
		 * The outer edges of a join meet with a straight line
		 */
		BEVEL;

		public static final Join values[] = Join.values();
	}

	public enum Align {
		LEFT,
		CENTER,
		RIGHT,
	}

	public void setStrokeCap(Cap cap) {
		native_set_stroke_cap(paint, cap.ordinal());
	}

	public void setStrokeJoin(Join join) {
		native_set_stroke_join(paint, join.ordinal());
	}

	public Typeface getTypeface() {
		return typeface; // as AOSP: what was set (null = default)
	}

	public void setTextAlign(Align align) {
		this.align = align;
		native_set_text_align(paint, align.ordinal());
	}

	public Shader getShader() {
		return shader;
	}

	/* AOSP keeps the effect and, unlike the fork, getPathEffect() returns
	 * the same object the app set (never a fresh empty one) and
	 * setPathEffect() returns the *previous* effect. */
	public PathEffect getPathEffect() {
		return atl_path_effect;
	}

	public PathEffect setPathEffect(PathEffect effect) {
		PathEffect old = atl_path_effect;
		atl_path_effect = effect;
		return old;
	}

	public int breakText(char[] text, int index, int count, float maxWidth, float[] measuredWidth) { return 10; }
	public int breakText(String text, boolean measureForwards, float maxWidth, float[] measuredWidth) { return 10; }
	public int breakText(CharSequence text, int start, int end, boolean measureForwards, float maxWidth, float[] measuredWidth) { return 10; }

	public void clearShadowLayer() {
		atl_shadow_radius = 0.0f;
	}

	public boolean hasShadowLayer() {
		return atl_shadow_radius > 0.0f;
	}

	public FontMetrics getFontMetrics() {
		FontMetrics metrics = new FontMetrics();
		native_get_font_metrics(paint, metrics);
		return metrics;
	}

	public void setFontMetricsInt(FontMetricsInt fmi) {}

	public FontMetricsInt getFontMetricsInt() {
		FontMetricsInt fmi = new FontMetricsInt();
		native_get_font_metrics_int(paint, fmi);
		return fmi;
	}

	public void set(Paint paint) {
		native_recycle(this.paint);
		this.paint = native_clone(paint.paint);
		this.shader = paint.shader;
		this.typeface = paint.typeface;
		this.xfermode = paint.xfermode;
		this.align = paint.align;
		this.color_filter = paint.color_filter;
	}

	public boolean isFilterBitmap() { return (atl_flags & FILTER_BITMAP_FLAG) != 0; }

	public Cap getStrokeCap() {
		return Cap.values[native_get_stroke_cap(paint)];
	}

	public Join getStrokeJoin() {
		return Join.values[native_get_stroke_join(paint)];
	}

	/* text locales (as AOSP; ATL's Pango shaping doesn't use them yet) */
	private android.os.LocaleList textLocales;

	public Locale getTextLocale() {
		return getTextLocales().get(0);
	}

	public android.os.LocaleList getTextLocales() {
		return textLocales != null ? textLocales : android.os.LocaleList.getDefault();
	}

	public void setTextLocale(Locale locale) {
		if (locale == null)
			throw new IllegalArgumentException("locale cannot be null");
		textLocales = new android.os.LocaleList(locale);
	}

	public void setTextLocales(android.os.LocaleList locales) {
		if (locales == null || locales.isEmpty())
			throw new IllegalArgumentException("locales cannot be null or empty");
		textLocales = locales;
	}

	public float getLetterSpacing() { return 1.0f; }

	public Style getStyle() {
		return Style.values[native_get_style(paint)];
	}

	public Align getTextAlign() {
		return align;
	}

	public boolean hasGlyph(String text) { return false; }

	public MaskFilter setMaskFilter(MaskFilter filter) { return filter; }

	public boolean isFakeBoldText() {
		return (atl_flags & FAKE_BOLD_TEXT_FLAG) != 0;
	}

	public void setFontFeatureSettings(String settings) {}

	public boolean getFillPath(Path src, Path dst) {
		return false;
	}

	public void reset() {
		native_recycle(paint);
		paint = native_create();
		xfermode = null;
		shader = null;
		typeface = null;
		align = Align.CENTER;
		color_filter = null;
	}

	private static native long native_create();
	private static native long native_clone(long paint);
	private static native void native_recycle(long paint);
	private static native void native_set_shader(long paint, long shader);
	private static native void native_set_color(long paint, int color);
	private static native int native_get_color(long paint);
	private static native void native_set_alpha(long paint, int alpha);
	private static native int native_get_alpha(long paint);
	private static native void native_set_style(long paint, int style);
	private static native int native_get_style(long paint);
	private static native void native_set_stroke_width(long paint, float width);
	private static native float native_get_stroke_width(long paint);
	private static native void native_set_stroke_cap(long paint, int cap);
	private static native int native_get_stroke_cap(long paint);
	private static native void native_set_stroke_join(long paint, int join);
	private static native int native_get_stroke_join(long paint);
	private static native void native_set_text_size(long paint, float size);
	private static native float native_get_text_size(long paint);
	private static native void native_set_color_filter(long paint, int mode, int color);
	private static native void native_get_text_bounds(long paint, String text, Rect bounds);
	private static native void native_set_text_align(long paint, int align);
	private static native float native_get_font_metrics(long paint, FontMetrics metrics);
	private static native int native_get_font_metrics_int(long paint, FontMetricsInt metrics);
}
