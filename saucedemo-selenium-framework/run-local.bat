@echo off
:: =============================================================================
:: run-local.bat — Execute tests locally on Windows
::
:: Usage:
::   run-local.bat
::   set HEADLESS=true && run-local.bat
::   set BROWSER=firefox && run-local.bat
:: =============================================================================

IF "%BROWSER%"=="" SET BROWSER=chrome
IF "%HEADLESS%"=="" SET HEADLESS=false

echo ==============================================
echo  SauceDemo Selenium - LOCAL RUN
echo  Browser : %BROWSER%
echo  Headless: %HEADLESS%
echo ==============================================

mvn clean test ^
    -Plocal ^
    -Dexecution.env=local ^
    -Dbrowser=%BROWSER% ^
    -Dheadless=%HEADLESS%

echo.
echo Reports saved to: reports\
echo Logs    saved to: logs\
