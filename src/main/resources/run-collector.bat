@echo off
setlocal

echo.
echo Select environment:
echo   1. dev
echo   2. local
set /p ENV_CHOICE=Enter number:

if "%ENV_CHOICE%"=="1" goto env_dev
if "%ENV_CHOICE%"=="2" goto env_local
echo Invalid environment choice.
goto finish

:env_dev
set "DB_URL=jdbc:postgresql://10.228.88.148:31432/sfera-qa-metrics-project"
set "DB_USERNAME=root"
set "DB_PASSWORD=root"
set "INNO_USERNAME=vserdobintsev_tk@inno.local"
set "INNO_PASSWORD=logg6hTOP!!!!!!$$ypbav476"
set "SLM_USERNAME=vserdobintsev_tk@inno.local"
set "SLM_PASSWORD=logg6hTOP!!!!!!$$ypbav476"
goto mode_select

:env_local
set "DB_URL=jdbc:postgresql://localhost:5432/kms"
set "DB_USERNAME=postgres_user"
set "DB_PASSWORD=postgres_password"
set "INNO_USERNAME=vserdobintsev_tk@inno.local"
set "INNO_PASSWORD=logg6hTOP!!!!!!$$ypbav476"
set "SLM_USERNAME=vserdobintsev_tk@inno.local"
set "SLM_PASSWORD=logg6hTOP!!!!!!$$ypbav476"
goto mode_select

:mode_select
echo.
echo Select mode:
echo   1. defects
echo   2. testplan
echo   3. all
set /p MODE_CHOICE=Enter number:

if "%MODE_CHOICE%"=="1" set "APP_MODE=defects"
if "%MODE_CHOICE%"=="2" set "APP_MODE=testplan"
if "%MODE_CHOICE%"=="3" set "APP_MODE=all"

if not defined APP_MODE (
    echo Invalid mode choice.
    goto finish
)

set "JAR_PATH=%~dp0collector.jar"

if not exist "%JAR_PATH%" (
    echo collector.jar was not found at "%JAR_PATH%"
    goto finish
)

echo.
echo Starting %APP_MODE% for %DB_URL%
cd /d "%~dp0"
java -jar "%JAR_PATH%" --mode=%APP_MODE%

:finish
echo.
echo Finished. Press any key...
pause >nul
