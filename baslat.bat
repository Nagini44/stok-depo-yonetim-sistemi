@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"

set "JAVA_EXE=%USERPROFILE%\.jdks\openjdk-25\bin\java.exe"
if not exist "%JAVA_EXE%" (
    set "JAVA_EXE=java"
)

set "JAR_FILE=%~dp0app\target\stok-depo-yonetim-1.0.0.jar"
if not exist "%JAR_FILE%" (
    echo [HATA] JAR dosyasi bulunamadi: %JAR_FILE%
    pause
    exit /b 1
)

echo ==================================================
echo   Stok ve Depo Yonetim Sistemi baslatiliyor...
echo   Tarayici otomatik acilacaktir: http://localhost:8080
echo   Kapatmak icin bu pencereyi kapatin veya Ctrl+C basin.
echo ==================================================
echo.

start "" /min powershell -NoProfile -Command "for($i=0;$i -lt 60;$i++){try{$c=New-Object Net.Sockets.TcpClient('127.0.0.1',8080);$c.Close();Start-Process 'http://localhost:8080';break}catch{Start-Sleep -Milliseconds 500}}"
"%JAVA_EXE%" -jar "%JAR_FILE%"

if errorlevel 1 (
    echo.
    echo [HATA] Uygulama baslatilirken bir sorun olustu.
    echo PostgreSQL sifreniz 'postgres' degilse app/src/main/resources/application.properties dosyasini kontrol edin.
    pause
)
