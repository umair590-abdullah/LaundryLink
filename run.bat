@echo off
setlocal
cd /d "%~dp0"
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven was not found on PATH.
  echo Install Maven 3.10 or newer and add its bin folder to Windows Path.
  echo Then reopen this window and run run.bat again.
  pause
  exit /b 1
)
mvn javafx:run
if errorlevel 1 (
  echo.
  echo Laundry Link did not start. Check that Java 21 is installed and MySQL is running in XAMPP.
  pause
)
endlocal
