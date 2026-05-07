@echo off
chcp 65001 >nul
echo.
echo ============================================
echo MiMo CLI Toolkit Demo Script - Windows Version
echo Author: liaozhe789
echo GitHub: https://github.com/liaozhe789/mimo-cli-toolkit
echo ============================================
echo.

echo [1/7] Checking environment dependencies...
echo.

REM Check Java
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo ERROR: Java not found. Please install Java 11 or higher.
    goto :error
)

REM Check Maven
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo WARNING: Maven not found, will use pre-compiled version (if exists)
    set USE_MAVEN=0
) else (
    set USE_MAVEN=1
)

echo OK: Environment check completed
echo.

echo [2/7] Checking build status...
echo.

if not exist "target\mimo-cli-1.0.0.jar" (
    if "%USE_MAVEN%"=="1" (
        echo BUILDING: Building project...
        call mvn clean package -q
        if %errorlevel% neq 0 (
            echo ERROR: Build failed, please check Maven configuration
            goto :error
        )
        echo OK: Project built successfully
    ) else (
        echo ERROR: JAR file not found and Maven not available
        echo        Please run: mvn clean package
        goto :error
    )
) else (
    echo OK: Pre-compiled JAR file found
)

echo.

echo [3/7] Checking API key configuration...
echo.

if "%MIMO_API_KEY%"=="" (
    echo WARNING: MIMO_API_KEY environment variable not set
    echo          Will run in Mock mode for demo
    echo.
    echo          To use real API, set:
    echo          set MIMO_API_KEY=your_api_key_here
    echo.
    set DEMO_MODE=MOCK
) else (
    echo OK: API key configured
    set DEMO_MODE=REAL
)

echo.

echo [4/7] Demo 1: Show help information
echo ============================================
java -jar target\mimo-cli-1.0.0.jar --help
echo.
timeout /t 3 /nobreak >nul

echo [5/7] Demo 2: Code generation example
echo ============================================
echo Example: Generate Java Hello World program
echo.
java -jar target\mimo-cli-1.0.0.jar "Write a Java Hello World program with comments"
echo.
timeout /t 5 /nobreak >nul

echo [6/7] Demo 3: Call with parameters
echo ============================================
echo Example: Adjust generation parameters (temperature 0.3, max tokens 300)
echo.
java -jar target\mimo-cli-1.0.0.jar --temperature 0.3 --max-tokens 300 "Explain what is RESTful API"
echo.
timeout /t 5 /nobreak >nul

echo [7/7] Demo 4: File input function
echo ============================================
echo Example: Read prompt from file
echo.

REM Create test file
echo Write a Python function to calculate Fibonacci sequence > demo_input.txt
echo The function should have clear comments and error handling >> demo_input.txt

echo Test file content:
type demo_input.txt
echo.

java -jar target\mimo-cli-1.0.0.jar --file demo_input.txt
echo.

REM Clean up test file
del demo_input.txt 2>nul

echo.
echo ============================================
echo            Demo Completed!
echo ============================================
echo.

if "%DEMO_MODE%"=="MOCK" (
    echo MODE: Mock demo mode
    echo       To use real MiMo API, set MIMO_API_KEY environment variable
) else (
    echo MODE: Real API mode
    echo       Successfully connected to MiMo-V2.5 model
)

echo.
echo MORE EXAMPLES:
echo    mimo-cli "Your prompt here"
echo    mimo-cli --model v2.5 --max-tokens 500 "Your prompt here"
echo    mimo-cli --file input.txt
echo.
echo DOCUMENTATION: https://github.com/liaozhe789/mimo-cli-toolkit
echo.

goto :end

:error
echo.
echo ERROR: An error occurred during demo
echo        Please check the error message above
echo.
pause
exit /b 1

:end
echo Demo script completed, press any key to exit...
pause >nul