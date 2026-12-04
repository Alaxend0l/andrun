#include <errno.h>
#include <sys/resource.h>
#include <time.h>

#include "../generated_headers/android_os_Process.h"

JNIEXPORT jboolean JNICALL Java_android_os_Process_is64Bit(JNIEnv *env, jclass this)
{
#ifdef __LP64__
	return 1;
#else
	return 0;
#endif
}

JNIEXPORT jint JNICALL Java_android_os_Process_getThreadPriority(JNIEnv *env, jclass this, jint tid)
{
	return getpriority(PRIO_PROCESS, tid);
}

/*
 * setThreadPriority: AOSP's JNI calls setpriority(2) and maps ESRCH to
 * IllegalArgumentException("Thread <tid> does not exist") and EPERM/EACCES
 * to SecurityException; the fork's Java body was empty (kind=empty, 65
 * corpus APKs call it: audio/UI threads request foreground priorities and
 * got silence). Inside the sandbox a negative priority can legitimately
 * hit EPERM (no CAP_SYS_NICE) -- that surfaces as SecurityException, the
 * same way Android reports it to the app.
 */
JNIEXPORT void JNICALL Java_android_os_Process_setThreadPriority__II(JNIEnv *env, jclass this, jint tid, jint priority)
{
	if (setpriority(PRIO_PROCESS, tid, priority) != 0) {
		if (errno == ESRCH) {
			(*env)->ThrowNew(env, (*env)->FindClass(env, "java/lang/IllegalArgumentException"),
			                 "thread does not exist");
		} else {
			(*env)->ThrowNew(env, (*env)->FindClass(env, "java/lang/SecurityException"),
			                 "not permitted to set thread priority");
		}
	}
}

JNIEXPORT void JNICALL Java_android_os_Process_setThreadPriority__I(JNIEnv *env, jclass this, jint priority)
{
	Java_android_os_Process_setThreadPriority__II(env, this, 0, priority);
}

JNIEXPORT jlong JNICALL Java_android_os_Process_getElapsedCpuTime(JNIEnv *env, jclass this)
{
	struct timespec now;
	if (clock_gettime(CLOCK_PROCESS_CPUTIME_ID, &now) != 0)
		return 0;
	return now.tv_sec * 1000 + now.tv_nsec / 1000000;
}
