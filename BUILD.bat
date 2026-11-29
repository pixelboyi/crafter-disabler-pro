@echo off
echo === Crafter Slot Disabler - Auto Build ===
echo.

:: Check for Java
java -version >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo ERROR: Java not found! Please install JDK 21 from https://adoptium.net
    echo Then re-run this file.
    pause
    exit /b 1
)
echo [OK] Java found

:: Download Gradle if not present
if exist "gradle-bin\bin\gradle.bat" goto run_gradle

echo Downloading Gradle 8.11...
mkdir gradle-bin 2>nul
powershell -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-8.11-bin.zip' -OutFile 'gradle-bin\gradle.zip'"
powershell -Command "Expand-Archive 'gradle-bin\gradle.zip' -DestinationPath 'gradle-bin' -Force"

:: Find the extracted folder name
for /d %%i in (gradle-bin\gradle-*) do set GRADLE_DIR=%%i
echo Gradle extracted to %GRADLE_DIR%

:: Copy bin to expected path
xcopy /e /i /q "%GRADLE_DIR%\*" "gradle-bin\" >nul
echo [OK] Gradle ready

:run_gradle
echo.
echo Building mod...
set GRADLE_EXE=
for /d %%i in (gradle-bin\gradle-*) do set GRADLE_EXE=%%i\bin\gradle.bat
if "%GRADLE_EXE%"=="" set GRADLE_EXE=gradle-bin\bin\gradle.bat

call "%GRADLE_EXE%" build --project-dir "%~dp0" --no-daemon
if %ERRORLEVEL% neq 0 (
    echo.
    echo BUILD FAILED. Check errors above.
    pause
    exit /b 1
)

echo.
echo ============================================
echo BUILD SUCCESS!
echo.
echo Your mod jar is at:
echo   %~dp0build\libs\crafter-slot-disabler-1.0.0.jar
echo.
echo Copy it to: %%APPDATA%%\.minecraft\mods\
echo ============================================
pause
