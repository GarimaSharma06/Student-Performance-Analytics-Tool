@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\app\*.java src\model\*.java src\db\*.java src\dao\*.java src\service\*.java src\fileio\*.java src\concurrency\*.java src\ui\*.java src\util\*.java
if errorlevel 1 exit /b 1
java -cp "out;lib/*" app.Main
