@echo off
title Campus Lost ^& Found Management System
echo ======================================================================
echo Starting Campus Lost ^& Found Management System...
echo ======================================================================

set "JAVA_BIN=C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot\bin\java.exe"
if not exist "%JAVA_BIN%" (
    set "JAVA_BIN=java"
)

"%JAVA_BIN%" -cp "lib/*;target/classes;src/main/resources" com.campus.lostfound.Main
if errorlevel 1 (
    echo.
    echo Application exited with an error. Press any key to close.
    pause >nul
)

