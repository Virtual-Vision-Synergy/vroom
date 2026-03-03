@echo off
set "DEPLOYMENT_DIR=C:\apache-tomcat-11.0.0-M26\webapps"

echo Building the project ...
call mvn clean package
if errorlevel 1 (
    echo Erreur: la construction Maven a echoue.
    exit /b 2
)

setlocal enabledelayedexpansion
set "WAR_FILE="
for %%f in (target\*.war) do (
    set "WAR_FILE=%%~ff"
    goto :foundWar
)
:foundWar

echo Fichier trouve: !WAR_FILE!
echo Copie vers %DEPLOYMENT_DIR%...
copy /Y "!WAR_FILE!" "%DEPLOYMENT_DIR%\" >nul
if errorlevel 1 (
    echo Erreur: echec de la copie du .war.
    endlocal
    exit /b 4
)

echo Deploiement termine avec succes.
endlocal
exit /b 0

