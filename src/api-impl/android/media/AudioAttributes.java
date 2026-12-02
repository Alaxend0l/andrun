package android.media;

public class AudioAttributes {

	public static final int USAGE_MEDIA = 1;

	public static final int STREAM_UNKNOWN = -1;

	int streamType;

	private final int mVolumeControlStream;

	public AudioAttributes() {
		mVolumeControlStream = STREAM_UNKNOWN;
	}

	AudioAttributes(Builder builder) {
		mVolumeControlStream = builder.mVolumeControlStream;
	}

	public int getFlags() { return 0; }

	public int getUsage() { return 0; }

	public int getVolumeControlStream() { return mVolumeControlStream; }

	public static class Builder {

		private int mVolumeControlStream = STREAM_UNKNOWN;

		public Builder setContentType(int content_type) {
			return this;
		}

		public Builder setUsage(int usage) {
			return this;
		}

		public Builder setFlags(int flags) {
			return this;
		}

		public Builder setLegacyStreamType(int legacy_stream_type) {
			return this;
		}

		public Builder setVolumeControlStream(int streamType) {
			mVolumeControlStream = streamType;
			return this;
		}

		public AudioAttributes build() {
			return new AudioAttributes(this);
		}
	}
}
