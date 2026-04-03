@echo off
:: =============================================================================
:: run-lambdatest.bat — Execute tests on LambdaTest cloud on Windows
::
:: Prerequisites:
::   set LT_USERNAME=<your-username>
::   set LT_ACCESS_KEY=<your-access-key>
:: =============================================================================

IF "%LT_USERNAME%"=="" (
    echo ERROR: LT_USERNAME is not set.
    echo   set LT_USERNAME=your_username
    exit /b 1
)

IF "%LT_ACCESS_KEY%"=="" (
    echo ERROR: LT_ACCESS_KEY is not set.
    echo   set LT_ACCESS_KEY=your_access_key
    exit /b 1
)

IF "%LT_BUILD_NAME%"=="" SET LT_BUILD_NAME=SauceDemo-Local

echo ==============================================
echo  SauceDemo Selenium - LAMBDATEST CLOUD RUN
echo  Build : %LT_BUILD_NAME%
echo  User  : %LT_USERNAME%
echo ==============================================

mvn clean test ^
    -PlambdaTest ^
    -Dexecution.env=lambdatest ^
    -DLT_USERNAME=%LT_USERNAME% ^
    -DLT_ACCESS_KEY=%LT_ACCESS_KEY% ^
    "-Dlt.build.name=%LT_BUILD_NAME%"

echo.
echo Results: https://automation.lambdatest.com/build
echo Reports: reports\
