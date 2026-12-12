@echo off
setlocal
set "ROOT=%~dp0.."
set "JDK=C:\Program Files\Java\jdk-27\bin"
if not exist "%JDK%\javac.exe" (
  echo Java JDK was not found at %JDK%.
  echo Install a JDK, then update JDK in this script.
  exit /b 1
)
"%JDK%\javac.exe" --add-modules jdk.httpserver -d "%~dp0classes" "%~dp0src\main\java\com\pricepulse\PricePulseServer.java"
if errorlevel 1 exit /b 1
"%JDK%\java.exe" --add-modules jdk.httpserver -cp "%~dp0classes" com.pricepulse.PricePulseServer "%ROOT%"
