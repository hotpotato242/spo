#!/bin/bash
file=$1
javac -d out $(find src -name '*.java') && java -cp out Main "obj_test_files/$file"