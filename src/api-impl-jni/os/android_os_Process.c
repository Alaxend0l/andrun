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
 * corpus APKs call it: audio/UI threads request foreground priorities
 * and got silence).
 *
 * **divergence: EPERM/EACCES clamps to nice 0 instead of throwing.**
 * On Android the zygote grants every app CAP_SYS_NICE, so app-level
 * priorities (THREAD_PRIORITY_URGENT_AUDIO = -16 ...) never hit EPERM
 * and the SecurityException branch is unreachable in practice. ATL
 * cannot grant it: bwrap runs inside a *nested* user namespace, and
 * the kernel's can_nice() consults the owning init-ns user_struct, so
 * lowering nice is EACCES even with cap_sys_nice in CapEff (verified
 * on the runner; --cap-add also breaks at-spi's nested dbus-proxy,
 * which aborts on 'Unexpected capabilities but not setuid'). Throwing
 * therefore crashed music players that never crash on Android
 * (gate local-g8). Clamping to the best permitted value keeps the
 * call succeeding like Android's; getThreadPriority() then reports 0,
 * not the requested negative value. ESRCH still maps to
 * IllegalArgumentException exactly as AOSP's JNI does.
 */
JNIEXPORT void JNICALL Java_android_os_Process_setThreadPriority__II(JNIEnv *env, jclass this, jint tid, jint priority)
{
	if (setpriority(PRIO_PROCESS, tid, priority) == 0)
		return;
	if (errno == ESRCH) {
		(*env)->ThrowNew(env, (*env)->FindClass(env, "java/lang/IllegalArgumentException"),
		                 "thread does not exist");
		return;
	}
	/* EPERM/EACCES: retry at the default priority (positive nice is
	 * always permitted); only a second failure surfaces as
	 * SecurityException. */
	if (setpriority(PRIO_PROCESS, tid, 0) != 0) {
		(*env)->ThrowNew(env, (*env)->FindClass(env, "java/lang/SecurityException"),
		                 "not permitted to set thread priority");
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
