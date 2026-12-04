package android.media;

import android.atl.annotation.Export;
import android.content.Context;
import android.net.Uri;
import java.io.FileDescriptor;
import java.util.Map;

public class MediaPlayer {
	private long gtk_media_stream;
	private boolean looping = false;
	private AudioAttributes audioAttributes;
	private int audioStreamType = AudioAttributes.STREAM_UNKNOWN;
	private int wakeMode = 0;
	/* AOSP assigns a distinct audio session per instance; 0 means
	 * 'not initialized' in the fork (no AudioTrack session table). */
	private static int next_audio_session_id = 1;
	private int audio_session_id = next_audio_session_id++;

	public interface OnCompletionListener {
		@Export
		void onCompletion(MediaPlayer media_player);
	}
	public interface OnErrorListener {
	}
	public interface OnPreparedListener {
	}
	public interface OnBufferingUpdateListener {
	}
	public interface OnInfoListener {
	}
	public interface OnSeekCompleteListener {
	}
	public interface OnVideoSizeChangedListener {
	}
	public interface MediaPlayerControl {
	}

	public static MediaPlayer create(Context context, int dummy) { return new MediaPlayer(); }

	public void setDataSource(FileDescriptor src, long offset, long length) {}

	public void setDataSource(String path) {
		/* Re-setting the source without reset() leaked the old stream. */
		if (gtk_media_stream != 0)
			native_release(gtk_media_stream);
		gtk_media_stream = native_setDataSource(path);
	}

	public void setDataSource(Context context, Uri uri) {
		System.out.println("setDataSource(" + uri + ") called");
		setDataSource(uri.getPath());
	}

	public void setDataSource(Context context, Uri uri, Map<String, String> headers) {
		System.out.println("setDataSource(" + uri + ") called");
		setDataSource(uri.getPath());
	}

	public void setLooping(boolean looping) {
		this.looping = looping;
		if (gtk_media_stream != 0)
			native_setLooping(gtk_media_stream, looping);
	}

	public boolean isLooping() { return looping; }

	public void setOnCompletionListener(MediaPlayer.OnCompletionListener listener) {
		if (gtk_media_stream != 0)
			native_setOnCompletionListener(gtk_media_stream, listener);
	}

	public void setOnErrorListener(MediaPlayer.OnErrorListener dummy) {}
	public void setOnPreparedListener(MediaPlayer.OnPreparedListener dummy) {}
	public void setOnBufferingUpdateListener(MediaPlayer.OnBufferingUpdateListener dummy) {}
	public void setOnInfoListener(MediaPlayer.OnInfoListener dummy) {}
	public void setOnSeekCompleteListener(MediaPlayer.OnSeekCompleteListener dummy) {}
	public void setOnVideoSizeChangedListener(MediaPlayer.OnVideoSizeChangedListener dummy) {}

	public void start() {
		if (gtk_media_stream != 0)
			native_start(gtk_media_stream);
	}

	/* AOSP's state machine throws IllegalStateException for calls in
	 * the wrong state; the fork has no state table, so these guard
	 * the native handle (0 after release/reset) instead -- calls on a
	 * released player are ignored rather than throwing (**gap: no
	 * AOSP ISE states**, same pattern as the rest of the class). */
	public void stop() {
		if (gtk_media_stream != 0)
			native_stop(gtk_media_stream);
	}

	public void pause() {
		if (gtk_media_stream != 0)
			native_pause(gtk_media_stream);
	}

	public void prepare() {
		if (gtk_media_stream != 0)
			native_prepare(gtk_media_stream);
	}

	/* AOSP reset() returns the player to the uninitialized state
	 * (source cleared, instance reusable); release() frees it and the
	 * handle guard above keeps later calls from touching it. */
	public void reset() {
		if (gtk_media_stream != 0) {
			native_release(gtk_media_stream);
			gtk_media_stream = 0;
		}
	}

	public void release() {
		if (gtk_media_stream != 0) {
			native_release(gtk_media_stream);
			gtk_media_stream = 0;
		}
	}

	/* AOSP queried the playback state live; the fork hard-coded
	 * false (apps' play/pause toggles never saw the truth). */
	public boolean isPlaying() {
		return gtk_media_stream != 0 && native_isPlaying(gtk_media_stream);
	}

	public void seekTo(int msec) {
		if (gtk_media_stream != 0)
			native_seekTo(gtk_media_stream, msec);
	}

	public void setVolume(float leftVolume, float rightVolume) {
		if (gtk_media_stream != 0)
			native_setVolume(gtk_media_stream, leftVolume, rightVolume);
	}

	public int getDuration() {
		return native_getDuration(gtk_media_stream);
	}

	public int getCurrentPosition() {
		return native_getCurrentPosition(gtk_media_stream);
	}

	/* **gap: AOSP prepares asynchronously and fires
	 * onPreparedListener; the fork's prepare() is the synchronous
	 * hack above and prepareAsync() does nothing (listener interfaces
	 * have no callbacks yet).** */
	public void prepareAsync() {}

	/* AOSP's session table hands out a nonzero id once initialized;
	 * the fork assigns one per instance (no AudioTrack routing). */
	public int getAudioSessionId() { return audio_session_id; }

	/* Stored for the state round-trip (no getter in AOSP for
	 * setAudioStreamType; getAudioAttributes() mirrors it). */
	public void setAudioAttributes(AudioAttributes attributes) {
		audioAttributes = attributes;
	}

	public AudioAttributes getAudioAttributes() { return audioAttributes; }

	public void setAudioStreamType(int streamType) {
		audioStreamType = streamType;
	}

	public void setWakeMode(Context context, int mode) {
		wakeMode = mode;
	}

	public static native void native_prepare(long gtk_media_stream);
	public native long native_setDataSource(String path);
	public static native void native_setOnCompletionListener(long gtk_media_stream, MediaPlayer.OnCompletionListener listener);
	public static native void native_start(long gtk_media_stream);
	public static native void native_stop(long gtk_media_stream);
	public static native void native_pause(long gtk_media_stream);
	public static native boolean native_isPlaying(long gtk_media_stream);
	public static native void native_seekTo(long gtk_media_stream, int msec);
	public static native void native_setVolume(long gtk_media_stream, float left, float right);
	public static native void native_setLooping(long gtk_media_stream, boolean looping);
	public static native void native_release(long gtk_media_stream);
	public static native int native_getDuration(long gtk_media_stream);
	public static native int native_getCurrentPosition(long gtk_media_stream);
}
