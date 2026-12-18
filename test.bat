@echo off
title Campus Lost ^& Found - Automated Test Suite
echo ======================================================================
echo Running Campus Lost ^& Found Automated Verification Tests...
echo ======================================================================

set "JAVA_BIN=C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot\bin\java.exe"
if not exist "%JAVA_BIN%" (
    set "JAVA_BIN=java"
)

"%JAVA_BIN%" -cp "lib/*;target/classes;target/test-classes;src/main/resources" com.campus.lostfound.SystemVerificationRunner
echo.
pause

