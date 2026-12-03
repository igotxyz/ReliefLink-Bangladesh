@echo off
setlocal
cd /d "%~dp0"

echo ==========================================================
echo   RELIEFLINK BANGLADESH - Windows Launcher
echo ==========================================================

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java runtime not found in PATH. Please install JDK 21 or newer.
    pause
    exit /b 1
)

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java compiler ^(javac^) not found in PATH. Please install JDK 21 or newer.
    pause
    exit /b 1
)

if not exist out mkdir out
if not exist data mkdir data

echo Compiling Java source files...
javac --add-modules jdk.httpserver -encoding UTF-8 -d out src\*.java
if errorlevel 1 (
    echo [ERROR] Compilation failed.
    pause
    exit /b 1
)

echo.
echo Starting ReliefLink Bangladesh on http://127.0.0.1:8080 ...
echo Application URL: http://localhost:8080
echo.
java --add-modules jdk.httpserver -cp out Main
endlocal
