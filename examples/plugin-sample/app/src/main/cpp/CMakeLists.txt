cmake_minimum_required(VERSION 3.22.1)
project(zynova_native_sample C CXX)
add_library(zynova_native_sample SHARED zynova_native.cpp)
target_compile_features(zynova_native_sample PRIVATE cxx_std_17)
