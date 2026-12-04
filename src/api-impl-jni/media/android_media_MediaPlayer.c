#include <gtk/gtk.h>

#include "../defines.h"
#include "../util.h"
#include "../generated_headers/android_media_MediaPlayer.h"

static void on_prepared(GtkMediaStream *media_stream)
{
	// play once muted to ensure file is fully loaded
	gtk_media_stream_set_muted(media_stream, true);
	gtk_media_stream_play(media_stream);
}

JNIEXPORT jlong JNICALL Java_android_media_MediaPlayer_native_1setDataSource(JNIEnv *env, jobject this, jstring path_jstr)
{
	const char *path = _CSTRING(path_jstr);

	GtkMediaStream *media_stream = gtk_media_file_new_for_filename(path);

	g_object_set_data(G_OBJECT(media_stream), "media_player", _REF(this));
	g_signal_connect(media_stream, "notify::prepared", G_CALLBACK(on_prepared), NULL);
	return _INTPTR(media_stream);
}

static void on_ended(GtkMediaStream *media_stream, GParamSpec *pspec, jobject listener)
{
	JNIEnv *env = get_jni_env();

	if (GPOINTER_TO_INT(g_object_get_data(G_OBJECT(media_stream), "looping"))) {
		/* AOSP with setLooping(true) fires onCompletion for every pass. */
		gtk_media_stream_seek(media_stream, 0);
		gtk_media_stream_play(media_stream);
	}

	J__MediaPlayer__OnCompletionListener__onCompletion(env, listener, g_object_get_data(G_OBJECT(media_stream), "media_player"));
}

JNIEXPORT void JNICALL Java_android_media_MediaPlayer_native_1setOnCompletionListener(JNIEnv *env, jclass this, jlong media_stream_ptr, jobject listener)
{
	GtkMediaStream *media_stream = _PTR(media_stream_ptr);

	g_signal_connect(media_stream, "notify::ended", G_CALLBACK(on_ended), _REF(listener));
}

JNIEXPORT void JNICALL Java_android_media_MediaPlayer_native_1prepare(JNIEnv *env, jclass this, jlong media_stream_ptr)
{
	GtkMediaStream *media_stream = _PTR(media_stream_ptr);

	if (!gtk_media_stream_is_prepared(media_stream)) {
		/* HACK: GtkMediaStream doesn't support synchronous initialization */
		gtk_media_stream_stream_prepared(media_stream, true, true, false, 0);
	}
}

JNIEXPORT void JNICALL Java_android_media_MediaPlayer_native_1start(JNIEnv *env, jclass this, jlong media_stream_ptr)
{
	GtkMediaStream *media_stream = _PTR(media_stream_ptr);

	gtk_media_stream_set_muted(media_stream, false);
	gtk_media_stream_set_volume(media_stream, 1.0);
	gtk_media_stream_play(media_stream);
}

JNIEXPORT jint JNICALL Java_android_media_MediaPlayer_native_1getDuration(JNIEnv *env, jclass this, jlong media_stream_ptr)
{
	GtkMediaStream *media_stream = _PTR(media_stream_ptr);

	// convert from microseconds to milliseconds
	return gtk_media_stream_get_duration(media_stream) / 1000;
}

JNIEXPORT jint JNICALL Java_android_media_MediaPlayer_native_1getCurrentPosition(JNIEnv *env, jclass this, jlong media_stream_ptr)
{
	GtkMediaStream *media_stream = _PTR(media_stream_ptr);

	// convert from microseconds to milliseconds
	return gtk_media_stream_get_timestamp(media_stream) / 1000;
}

/* AOSP stop(): playback ends and the next start() plays from the
 * beginning; GtkMediaStream has no stop entry, so pause + seek(0). */
JNIEXPORT void JNICALL Java_android_media_MediaPlayer_native_1stop(JNIEnv *env, jclass this, jlong media_stream_ptr)
{
	GtkMediaStream *media_stream = _PTR(media_stream_ptr);

	gtk_media_stream_set_playing(media_stream, false);
	gtk_media_stream_seek(media_stream, 0);
}

JNIEXPORT void JNICALL Java_android_media_MediaPlayer_native_1pause(JNIEnv *env, jclass this, jlong media_stream_ptr)
{
	gtk_media_stream_pause(_PTR(media_stream_ptr));
}

JNIEXPORT jboolean JNICALL Java_android_media_MediaPlayer_native_1isPlaying(JNIEnv *env, jclass this, jlong media_stream_ptr)
{
	return gtk_media_stream_get_playing(_PTR(media_stream_ptr));
}

JNIEXPORT void JNICALL Java_android_media_MediaPlayer_native_1seekTo(JNIEnv *env, jclass this, jlong media_stream_ptr, jint msec)
{
	// convert from milliseconds to microseconds
	gtk_media_stream_seek(_PTR(media_stream_ptr), (guint64)msec * 1000);
}

/* **approximation: GtkMediaStream has one master volume, AOSP's
 * left/right channel pair maps to its average.** */
JNIEXPORT void JNICALL Java_android_media_MediaPlayer_native_1setVolume(JNIEnv *env, jclass this, jlong media_stream_ptr, jfloat left, jfloat right)
{
	gtk_media_stream_set_volume(_PTR(media_stream_ptr), (left + right) / 2.0f);
}

JNIEXPORT void JNICALL Java_android_media_MediaPlayer_native_1setLooping(JNIEnv *env, jclass this, jlong media_stream_ptr, jboolean looping)
{
	g_object_set_data(G_OBJECT(_PTR(media_stream_ptr)), "looping", GINT_TO_POINTER(looping));
}

JNIEXPORT void JNICALL Java_android_media_MediaPlayer_native_1release(JNIEnv *env, jclass this, jlong media_stream_ptr)
{
	GtkMediaStream *media_stream = _PTR(media_stream_ptr);

	gtk_media_stream_set_playing(media_stream, false);
	g_object_unref(media_stream);
}
