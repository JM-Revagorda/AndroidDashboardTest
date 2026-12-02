#include <jni.h>
#include "fmod_studio_common.h"
#include "fmod_studio.hpp"
#include "fmod.hpp"
#include "fmod_errors.h"
#include "fmod/core/examples/androidstudio/cmake/3d/app/src/main/cpp/common.h"
#include <string>

using namespace std;

//FMOD::Studio::System* studioSystem = nullptr;
FMOD::Studio::EventInstance* musicEvent = nullptr;

extern "C" {
    //region Creating and Initializing FMOD System
//Creating an FMOD System
JNIEXPORT jlong JNICALL
Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioSystemCreate(JNIEnv* env, jobject thiz){
	FMOD_RESULT result;
    FMOD::Studio::System* studioSystem = nullptr;
	result = FMOD::Studio::System::create(&studioSystem);
	if(result != FMOD_OK){
		printf("FMOD error! (%d) %s\n", result, FMOD_ErrorString(result));
        return 0L;
	}
	return reinterpret_cast<jlong>(studioSystem);
}

//Initializing FMOD System
JNIEXPORT jint JNICALL
Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioSystemInit(JNIEnv* env, jobject thiz, jlong systemPtr, int maxChannels){
    FMOD_RESULT result;
    auto* studioSystem = reinterpret_cast<FMOD::Studio::System*>(systemPtr);
    if(studioSystem == nullptr){
        printf("FMOD error! FMOD System Not Created Yet :(\n");
        return 0;
    }
    result = studioSystem->initialize(maxChannels, FMOD_STUDIO_INIT_NORMAL, FMOD_INIT_NORMAL, nullptr);

    if(result != FMOD_OK){
        printf("FMOD error! (%d) %s\n", result, FMOD_ErrorString(result));
        return 0;
    }
    return 0;
}
//endregion
    //region Loading Bank and Sound Files
    //Load Bank File to system
    JNIEXPORT jlong JNICALL
    Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioLoadBankFile(JNIEnv* env, jobject thiz, jlong systemPtr, jstring bankPath){
        FMOD_RESULT result;
        FMOD::Studio::Bank* bankFile = nullptr;
        auto* studioSystem = reinterpret_cast<FMOD::Studio::System*>(systemPtr);
        const char* pathStr = env->GetStringUTFChars(bankPath, nullptr);

        result = studioSystem->System::loadBankFile(pathStr, FMOD_STUDIO_LOAD_BANK_NORMAL, &bankFile);

        if(studioSystem == nullptr || systemPtr == 0L){
            printf("FMOD error! FMOD System Not Created Yet :(\n");
            return 0L;
        }
        env->ReleaseStringUTFChars(bankPath, pathStr);
        return reinterpret_cast<jlong>(bankFile);
    }

    //Grabbing Event
    JNIEXPORT jlong JNICALL
    Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioGetEvent(JNIEnv* env, jobject thiz, jlong systemPtr, jstring eventPath){
        //TODO: Get event from bankFile and path
        auto* studioSystem = reinterpret_cast<FMOD::Studio::System*>(systemPtr);
        FMOD::Studio::EventDescription* musicEvent = nullptr;
        const char* eventStr = env->GetStringUTFChars(eventPath, nullptr);
        if(studioSystem != nullptr) {
            FMOD_RESULT result = studioSystem->getEvent(eventStr, &musicEvent);
            if (result != FMOD_OK) {
                printf("FMOD error! (%d) %s\n", result, FMOD_ErrorString(result));
                return 0L;
            }
            env->ReleaseStringUTFChars(eventPath, eventStr);
            return reinterpret_cast<jlong>(musicEvent);
        }
        env->ReleaseStringUTFChars(eventPath, eventStr);
        return 0L;
    }
    //endregion

    //Initializing FMOD System
    JNIEXPORT jlong JNICALL
    Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioCreateInstance(JNIEnv* env, jobject thiz, jlong eventDescPtr){
        //TODO: Create an instance
        auto* eventPtr = reinterpret_cast<FMOD::Studio::EventDescription*>(eventDescPtr);
        FMOD::Studio::EventInstance* musicEvent = nullptr;
        if(eventPtr == nullptr) {
            FMOD_RESULT result = eventPtr->createInstance(&musicEvent);
            if (result != FMOD_OK) {
                printf("FMOD error! (%d) %s\n", result, FMOD_ErrorString(result));
                return 0L;
            }
            return reinterpret_cast<jlong>(musicEvent);
        }
        return 0L;
    }

    //Initializing FMOD System
    JNIEXPORT jint JNICALL
    Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioStartInstance(JNIEnv* env, jobject thiz, jlong instancePtr){
        //TODO: Start instance
        auto* eventPtr = reinterpret_cast<FMOD::Studio::EventInstance*>(instancePtr);
        if(eventPtr != nullptr){
            eventPtr->start();
            //system->update();
        } else {
            printf("Error! No Event Instance has been created yet!");
            return 0;
        }
        return 0;
    }

    //Initializing FMOD System
    JNIEXPORT jint JNICALL
    Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioStopInstance(JNIEnv* env, jobject thiz, jlong instancePtr, jboolean allowFadeOut){
        //TODO: Stop Instance
        auto* eventPtr = reinterpret_cast<FMOD::Studio::EventInstance*>(instancePtr);
        if(eventPtr != nullptr){
            eventPtr->stop(allowFadeOut == true? FMOD_STUDIO_STOP_ALLOWFADEOUT: FMOD_STUDIO_STOP_IMMEDIATE);
        } else {
            printf("Error! No Event Instance has been created yet!");
            return 0;
        }
        return 0;
    }

    //Initializing FMOD System
    JNIEXPORT jint JNICALL
    Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioReleaseInstance(JNIEnv* env, jobject thiz, jlong instancePtr){
        //TODO: Release Event Instance
        auto* eventPtr = reinterpret_cast<FMOD::Studio::EventInstance*>(instancePtr);
        if(eventPtr != nullptr){
            eventPtr->release();
        } else {
            printf("Error! No Event Instance has been created yet!");
            return 0;
        }
        return 0;
    }

    //Initializing FMOD System
    JNIEXPORT jint JNICALL
    Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioSetParameterByName(JNIEnv* env, jobject thiz, jlong instancePtr, jstring paramName, jfloat value){
        //TODO: Set Parameter By Float Value(optional)
        auto* eventPtr = reinterpret_cast<FMOD::Studio::EventInstance*>(instancePtr);
        const char* paramVal = env->GetStringUTFChars(paramName, nullptr);
        FMOD_RESULT result = eventPtr->setParameterByName(paramVal, value);
        if(result != FMOD_OK){
            printf("FMOD error! (%d) %s\n", result, FMOD_ErrorString(result));
            return 0;
        }
        env->ReleaseStringUTFChars(paramName, paramVal);
        return 0;
    }

    //Initializing FMOD System
    JNIEXPORT jint JNICALL
    Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioSetParameterLabel(JNIEnv* env, jobject thiz, jlong instancePtr, jstring paramName, jstring label){
        //TODO: Set Parameter By Label
        auto* eventPtr = reinterpret_cast<FMOD::Studio::EventInstance*>(instancePtr);
        const char* paramVal = env->GetStringUTFChars(paramName, nullptr);
        const char* valStr = env->GetStringUTFChars(label, nullptr);
        FMOD_RESULT result = eventPtr->setParameterByNameWithLabel(paramVal, valStr);
        if(result != FMOD_OK){
            printf("FMOD error! (%d) %s\n", result, FMOD_ErrorString(result));
            return 0;
        }
        env->ReleaseStringUTFChars(paramName, paramVal);
        return 0;
    }

    //Initializing FMOD System
    JNIEXPORT jint JNICALL
    Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioSetVolume(JNIEnv* env, jobject thiz, jlong instancePtr, jfloat volume){
        //TODO: Set FMOD audio level output by volume
        auto* eventPtr = reinterpret_cast<FMOD::Studio::EventInstance*>(instancePtr);
        FMOD_RESULT result = eventPtr->setVolume(volume);
        if(result != FMOD_OK){
            printf("FMOD error! (%d) %s\n", result, FMOD_ErrorString(result));
            return 0;
        }
        return 0;
    }

    //Initializing FMOD System
    JNIEXPORT jint JNICALL
    Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioSystemUpdate(JNIEnv* env, jobject thiz, jlong systemPtr){
        //TODO: Update FMOD System
        auto* systemPointer = reinterpret_cast<FMOD::Studio::System*>(systemPtr);
        FMOD_RESULT result = systemPointer->update();
        if(result != FMOD_OK){
            printf("FMOD error! (%d) %s\n", result, FMOD_ErrorString(result));
            return 0;
        }
        return 0;
    }

    //Initializing FMOD System
    JNIEXPORT jint JNICALL
    Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioUnloadBank(JNIEnv* env, jobject thiz, jlong bankPtr){
        //TODO: Unload Bank
        auto* bankFile = reinterpret_cast<FMOD::Studio::Bank*>(bankPtr);
        if(bankFile == nullptr){
            printf("Error! FMOD Bank files isnt loaded!");
            return 0;
        }
        FMOD_RESULT result = bankFile->unload();

        if(result != FMOD_OK){
            printf("Error! FMOD Bank files isnt loaded!");
            return 0;
        }
        return 0;
    }

    //Initializing FMOD System
    JNIEXPORT jint JNICALL
    Java_com_example_androiddashboardtest_miscellaneous_FMODNativeBridge_fmodStudioSystemRelease(JNIEnv* env, jobject thiz, jlong systemPtr){
        //TODO: Release and destroy system
        auto* systemPointer = reinterpret_cast<FMOD::Studio::System*>(systemPtr);
        systemPointer->release();
        return 0;
    }

    /*
    Set a GLOBAL continuous or discrete parameter
    JNIEXPORT void JNICALL
    Java_com_example_myapp_MainActivity_setGlobalParameter(
            JNIEnv* env, jobject this, jstring paramName, jfloat value) {
        if (!studioSystem) return;

        const char* nativeName = env->GetStringUTFChars(paramName, nullptr);
        studioSystem->setParameterByName(nativeName, value);
        env->ReleaseStringUTFChars(paramName, nativeName);
    }

    // Set a LOCAL continuous or discrete parameter on a specific event instance
    JNIEXPORT void JNICALL
    Java_com_example_myapp_MainActivity_setEventParameter(
            JNIEnv* env, jobject this, jstring paramName, jfloat value) {
        if (!musicEvent) return;

        const char* nativeName = env->GetStringUTFChars(paramName, nullptr);
        musicEvent->setParameterByName(nativeName, value);
        env->ReleaseStringUTFChars(paramName, nativeName);
    }

    // Set a LABELED parameter by its string name
    JNIEXPORT void JNICALL
    Java_com_example_myapp_MainActivity_setLabeledParameter(
            JNIEnv* env, jobject this , jstring paramName, jstring labelName) {
        if (!studioSystem) return;

        const char* nativeParam = env->GetStringUTFChars(paramName, nullptr);
        const char* nativeLabel = env->GetStringUTFChars(labelName, nullptr);

        studioSystem->setParameterByNameWithLabel(nativeParam, nativeLabel);

        env->ReleaseStringUTFChars(paramName, nativeParam);
        env->ReleaseStringUTFChars(labelName, nativeLabel);
    }
    */
}