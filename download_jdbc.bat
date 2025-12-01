@echo off
echo ╔══════════════════════════════════════════════════════════════╗
echo ║           TÉLÉCHARGEMENT DU DRIVER JDBC MYSQL                ║
echo ╚══════════════════════════════════════════════════════════════╝
echo.

REM Créer le dossier lib
if not exist "lib" mkdir lib

echo Téléchargement du MySQL Connector/J...
echo.

REM Utiliser PowerShell pour télécharger
powershell -Command "& {[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar' -OutFile 'lib\mysql-connector-j-8.0.33.jar'}"

if exist "lib\mysql-connector-j-8.0.33.jar" (
    echo.
    echo [OK] Driver JDBC téléchargé avec succès!
    echo     Fichier: lib\mysql-connector-j-8.0.33.jar
) else (
    echo.
    echo [X] Échec du téléchargement automatique.
    echo.
    echo Téléchargez manuellement depuis:
    echo   https://dev.mysql.com/downloads/connector/j/
    echo.
    echo Ou depuis Maven:
    echo   https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar
    echo.
    echo Placez le fichier .jar dans le dossier: lib\
)

echo.
pause
