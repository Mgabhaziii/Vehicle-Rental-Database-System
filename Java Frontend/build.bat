@echo off
:: Mgabhazi Vehicle Rentals — Build & Run (Windows)
set MYSQL_JAR=
for %%f in (lib\mysql-connector-j-*.jar) do set MYSQL_JAR=%%f
if "%MYSQL_JAR%"=="" ( echo ERROR: Put mysql-connector-j-*.jar in lib\ & pause & exit /b 1 )
echo Using: %MYSQL_JAR%
echo Compiling...
if not exist out mkdir out
javac -cp "%MYSQL_JAR%" -d out -encoding UTF-8 ^
  src\vrms\util\DBConnection.java ^
  src\vrms\util\Session.java ^
  src\vrms\model\Customer.java ^
  src\vrms\model\Vehicle.java ^
  src\vrms\model\Rental.java ^
  src\vrms\dao\AuthDAO.java ^
  src\vrms\dao\CustomerDAO.java ^
  src\vrms\dao\VehicleDAO.java ^
  src\vrms\dao\RentalDAO.java ^
  src\vrms\dao\ReportDAO.java ^
  src\vrms\ui\UITheme.java ^
  src\vrms\ui\CustomerPanel.java ^
  src\vrms\ui\VehiclePanel.java ^
  src\vrms\ui\RentalPanel.java ^
  src\vrms\ui\Report1Panel.java ^
  src\vrms\ui\Report2Panel.java ^
  src\vrms\ui\Report3Panel.java ^
  src\vrms\ui\LandingScreen.java ^
  src\vrms\ui\RegisterScreen.java ^
  src\vrms\ui\LoginScreen.java ^
  src\vrms\ui\CustomerDashboard.java ^
  src\vrms\ui\StaffDashboard.java ^
  src\vrms\ui\MainFrame.java ^
  src\vrms\Main.java
if %ERRORLEVEL% neq 0 ( echo COMPILATION FAILED & pause & exit /b 1 )
echo Launching Mgabhazi Vehicle Rentals...
java -cp "out;%MYSQL_JAR%" vrms.Main
pause
