cmake_minimum_required(VERSION 3.12)

include_directories(
        ${CMAKE_CURRENT_LIST_DIR}/opus/include
)

#find_package(shadowhook REQUIRED CONFIG)

set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -O3")
add_subdirectory(opus)
add_subdirectory(multirium)
#add_subdirectory(debugtools)

target_compile_options(opus PRIVATE -O3)