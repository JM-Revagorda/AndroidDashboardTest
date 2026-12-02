cmake_minimum_required(VERSION 3.22.1)
project("androiddashboardtest")

include_directories(${CMAKE_SOURCE_DIR}/inc)
include_directories(${CMAKE_SOURCE_DIR}/fmod/core/inc)
include_directories(${CMAKE_SOURCE_DIR}/fmod/studio/inc)

add_library(fmod SHARED IMPORTED)
set_target_properties(fmod PROPERTIES
    IMPORTED_LOCATION ${CMAKE_SOURCE_DIR}/fmod/core/lib/${ANDROID_ABI}/libfmod.so
    INTERFACE_INCLUDE_DIRECTORIES ${CMAKE_SOURCE_DIR}/fmod/core/inc
)

add_library(fmodstudio SHARED IMPORTED)
set_target_properties(fmodstudio PROPERTIES
    IMPORTED_LOCATION ${CMAKE_SOURCE_DIR}/fmod/studio/lib/${ANDROID_ABI}/libfmodstudio.so
    INTERFACE_INCLUDE_DIRECTORIES ${CMAKE_SOURCE_DIR}/fmod/studio/inc
)

add_library(
    native_lib
    SHARED
    native_lib.cpp
)

find_library(
    log-lib
    log
)

target_link_libraries(
    native_lib
    fmod
    fmodstudio
    ${log-lib}
)
