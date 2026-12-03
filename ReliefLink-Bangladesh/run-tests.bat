@echo off
setlocal
cd /d "%~dp0"

echo ==========================================================
echo   RELIEFLINK BANGLADESH - Automated DSA Test Runner
echo ==========================================================

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java compiler ^(javac^) not found in PATH. Please install JDK 21 or newer.
    pause
    exit /b 1
)

if not exist out mkdir out

javac --add-modules jdk.httpserver -encoding UTF-8 -d out src\*.java
if errorlevel 1 (
    echo [ERROR] Compilation failed.
    pause
    exit /b 1
)

echo Running DsaTests...
echo.
java --add-modules jdk.httpserver -cp out DsaTests
set TEST_EXIT=%errorlevel%
echo.
if %TEST_EXIT% equ 0 (
    echo All tests completed successfully.
) else (
    echo Some tests failed. Exit code: %TEST_EXIT%
)
endlocal
exit /b %TEST_EXIT%
