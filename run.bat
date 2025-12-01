@echo off
echo ╔══════════════════════════════════════════════════════════════╗
echo ║              COMPILATION ET EXECUTION NETATLAS               ║
echo ╚══════════════════════════════════════════════════════════════╝
echo.

REM Vérifier si le dossier lib existe
if not exist "lib" mkdir lib

REM Vérifier si le driver JDBC existe
if not exist "lib\mysql-connector-j-8.0.33.jar" (
    echo [!] Driver JDBC MySQL non trouvé dans lib\
    echo [!] Téléchargez-le depuis: https://dev.mysql.com/downloads/connector/j/
    echo [!] Ou copiez mysql-connector-j-8.0.33.jar dans le dossier lib\
    echo.
    pause
    exit /b 1
)

REM Créer le dossier bin s'il n'existe pas
if not exist "bin" mkdir bin

echo [1/2] Compilation des fichiers Java...
javac -encoding UTF-8 -cp "lib\*" -d bin src\com\netatlas\model\*.java src\com\netatlas\db\*.java src\com\netatlas\dao\*.java src\com\netatlas\service\*.java src\com\netatlas\*.java src\com\netatlas\test\*.java

if %errorlevel% neq 0 (
    echo [X] Erreur de compilation!
    pause
    exit /b 1
)

echo [OK] Compilation réussie!
echo.
echo ═══════════════════════════════════════════════════════════════
echo Choisissez le programme à exécuter:
echo   1 - Application principale (Menu console)
echo   2 - Tests automatiques
echo ═══════════════════════════════════════════════════════════════
set /p choix="Votre choix (1 ou 2): "

if "%choix%"=="1" (
    echo.
    echo [2/2] Lancement de l'application...
    java -cp "bin;lib\*" com.netatlas.Main
) else if "%choix%"=="2" (
    echo.
    echo [2/2] Lancement des tests...
    java -cp "bin;lib\*" com.netatlas.test.TestNetAtlas
) else (
    echo Choix invalide!
)

echo.
pause
