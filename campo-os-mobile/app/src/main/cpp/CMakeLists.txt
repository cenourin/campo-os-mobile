cmake_minimum_required(VERSION 3.22.1)

project("integritychecker")

add_library(
        integritychecker
        SHARED
        integrity_checker.cpp
)

find_library(
        log-lib
        log
)

target_link_libraries(
        integritychecker
        ${log-lib}
)
