@echo off
chcp 65001 >nul
REM DRJ Kotlin Analyzer - Quick Test Script for Windows
REM 快速启动沙盒 IDE 进行测试

echo ===================================
echo DRJ Kotlin Analyzer Test Launcher
echo ===================================
echo.

REM Check if Gradle is available
if exist "gradlew.bat" (
    set GRADLE=gradlew.bat
) else if exist "gradlew" (
    set GRADLE=gradlew
) else (
    echo Error: Gradle wrapper not found
    echo Please run from project root
    pause
    exit /b 1
)

echo Using Gradle: %GRADLE%
echo.

REM Menu
echo Select an option:
echo.
echo 1) Build Plugin (gradlew buildPlugin)
echo 2) Run Sandbox IDE (gradlew runIde)
echo 3) Run Tests (gradlew test)
echo 4) Clean Build (gradlew clean)
echo 5) Verify Plugin (gradlew verifyPlugin)
echo 6) Build and Run All
echo 0) Exit
echo.
set /p choice="Enter choice [0-6]: "

if "%choice%"=="1" goto build
if "%choice%"=="2" goto runIde
if "%choice%"=="3" goto test
if "%choice%"=="4" goto clean
if "%choice%"=="5" goto verify
if "%choice%"=="6" goto all
if "%choice%"=="0" goto exit

echo Invalid option
pause
exit /b 1

:build
echo Building plugin...
call %GRADLE% buildPlugin
echo.
echo Build complete! Plugin located at:
dir /b build\distributions\*.zip 2>nul || echo Build output not found
goto end

:runIde
echo Starting sandbox IDE...
echo This will download IntelliJ IDEA Community Edition if not present.
echo First run may take several minutes.
echo.
call %GRADLE% runIde
goto end

:test
echo Running tests...
call %GRADLE% test
echo.
echo Test results:
dir /s /b build\reports\tests\*.html 2>nul
goto end

:clean
echo Cleaning build...
call %GRADLE% clean
echo Clean complete!
goto end

:verify
echo Verifying plugin compatibility...
call %GRADLE% verifyPlugin
goto end

:all
echo Running full build and test sequence...
echo.

echo Step 1/4: Cleaning...
call %GRADLE% clean
if errorlevel 1 goto error

echo.
echo Step 2/4: Running tests...
call %GRADLE% test
if errorlevel 1 goto error

echo.
echo Step 3/4: Building plugin...
call %GRADLE% buildPlugin
if errorlevel 1 goto error

echo.
echo Step 4/4: Verifying plugin...
call %GRADLE% verifyPlugin
if errorlevel 1 goto error

echo.
echo ========================================
echo All tasks completed successfully!
echo ========================================
echo.
echo Plugin location:
dir /b build\distributions\*.zip 2>nul
echo.
echo Next steps:
echo   1) Run run-test.bat and select option 2 to test in sandbox IDE
echo   2) Or install build\distributions\*.zip to your IDE
goto end

:error
echo.
echo ERROR: Build failed!
pause
exit /b 1

:exit
echo Exiting...
exit /b 0

:end
echo.
pause
