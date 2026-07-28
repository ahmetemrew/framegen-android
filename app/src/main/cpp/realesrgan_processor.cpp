#include <jni.h>
#include <android/log.h>
#include <android/bitmap.h>
#include <string>

#include "ncnn/net.h"
#include "ncnn/gpu.h"
#include "realesrgan.h"

#define LOG_TAG "RealESRGAN"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

static RealESRGAN* g_realesrgan = nullptr;

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_frameinterpolator_data_local_RealESRGANProcessor_nativeInit(
    JNIEnv* env,
    jobject thiz,
    jstring param_path,
    jstring bin_path,
    jint gpu_id
) {
    const char* param = env->GetStringUTFChars(param_path, 0);
    const char* bin = env->GetStringUTFChars(bin_path, 0);

    if (g_realesrgan != nullptr) {
        delete g_realesrgan;
        g_realesrgan = nullptr;
    }

    g_realesrgan = new RealESRGAN(gpu_id, false);
    g_realesrgan->scale = 4;
    g_realesrgan->tilesize = 200;
    g_realesrgan->prepadding = 10;

    LOGI("Loading Real-ESRGAN model from %s / %s", param, bin);
    int ret = g_realesrgan->load(param, bin);

    env->ReleaseStringUTFChars(param_path, param);
    env->ReleaseStringUTFChars(bin_path, bin);

    if (ret != 0) {
        LOGE("Failed to load Real-ESRGAN model, ret=%d", ret);
        delete g_realesrgan;
        g_realesrgan = nullptr;
        return JNI_FALSE;
    }

    LOGI("Real-ESRGAN initialized successfully");
    return JNI_TRUE;
}

JNIEXPORT jobject JNICALL
Java_com_frameinterpolator_data_local_RealESRGANProcessor_nativeUpscale(
    JNIEnv* env,
    jobject thiz,
    jobject input_bitmap
) {
    if (g_realesrgan == nullptr) {
        LOGE("RealESRGAN not initialized");
        return nullptr;
    }

    AndroidBitmapInfo info;
    AndroidBitmap_getInfo(env, input_bitmap, &info);

    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) {
        LOGE("Input bitmap must be ARGB_8888");
        return nullptr;
    }

    const int width = info.width;
    const int height = info.height;
    LOGI("Upscaling bitmap %dx%d", width, height);

    void* pixels;
    AndroidBitmap_lockPixels(env, input_bitmap, &pixels);

    // Convert Android Bitmap (RGBA) to ncnn Mat (RGB)
    ncnn::Mat in = ncnn::Mat::from_pixels((unsigned char*)pixels, ncnn::Mat::PIXEL_RGBA2RGB, width, height);

    AndroidBitmap_unlockPixels(env, input_bitmap);

    const int scale = g_realesrgan->scale;
    ncnn::Mat out(in.w * scale, in.h * scale, 3);
    int ret = g_realesrgan->process(in, out);
    if (ret != 0 || out.empty()) {
        LOGE("RealESRGAN processing failed, ret=%d", ret);
        return nullptr;
    }

    LOGI("Upscaled output size: %dx%d, elemsize=%zu, elempack=%d", out.w, out.h, out.elemsize, out.elempack);
    if (!out.empty()) {
        const float* ptr = out.channel(0);
        LOGI("Output sample pixel[0]=(%.3f, %.3f, %.3f)", ptr[0], out.c > 1 ? out.channel(1)[0] : 0.f, out.c > 2 ? out.channel(2)[0] : 0.f);
    }

    // Create output bitmap
    jclass bitmapClass = env->FindClass("android/graphics/Bitmap");
    jmethodID createBitmap = env->GetStaticMethodID(bitmapClass, "createBitmap", "(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;");
    jclass configClass = env->FindClass("android/graphics/Bitmap$Config");
    jfieldID argb8888 = env->GetStaticFieldID(configClass, "ARGB_8888", "Landroid/graphics/Bitmap$Config;");
    jobject config = env->GetStaticObjectField(configClass, argb8888);
    jobject outputBitmap = env->CallStaticObjectMethod(bitmapClass, createBitmap, out.w, out.h, config);

    void* outPixels;
    AndroidBitmap_lockPixels(env, outputBitmap, &outPixels);
    out.to_pixels((unsigned char*)outPixels, ncnn::Mat::PIXEL_RGB2RGBA);
    AndroidBitmap_unlockPixels(env, outputBitmap);

    return outputBitmap;
}

JNIEXPORT void JNICALL
Java_com_frameinterpolator_data_local_RealESRGANProcessor_nativeDestroy(
    JNIEnv* env,
    jobject thiz
) {
    if (g_realesrgan != nullptr) {
        delete g_realesrgan;
        g_realesrgan = nullptr;
        LOGI("Real-ESRGAN destroyed");
    }
}

} // extern "C"
