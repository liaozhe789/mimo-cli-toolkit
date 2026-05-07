@echo off
chcp 65001 >nul
echo MiMo CLI Toolkit - Windows Launcher
echo ===================================

REM Check if Maven is installed
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo ERROR: Maven is not installed or not in PATH.
    echo Please install Maven from https://maven.apache.org/
    pause
    exit /b 1
)

REM Check if Java is installed
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH.
    echo Please install Java 11 or higher.
    pause
    exit /b 1
)

REM Build the project if target doesn't exist
if not exist "target\mimo-cli-1.0.0.jar" (
    echo Building project...
    call mvn clean package -q
    if %errorlevel% neq 0 (
        echo ERROR: Build failed.
        pause
        exit /b 1
    )
    echo Build completed successfully.
)

REM Check if API key is set
if "%MIMO_API_KEY%"=="" (
    echo WARNING: MIMO_API_KEY environment variable is not set.
    echo The CLI will run in mock mode (no real API calls).
    echo.
    echo To set the API key:
    echo   set MIMO_API_KEY=your_api_key_here
    echo.
)

REM Run the application with provided arguments
echo.
echo Running MiMo CLI...
echo ===================================
java -jar target\mimo-cli-1.0.0.jar %*

REM Check exit code
if %errorlevel% neq 0 (
    echo.
    echo Application exited with error code: %errorlevel%
    pause
    exit /b %errorlevel%
)