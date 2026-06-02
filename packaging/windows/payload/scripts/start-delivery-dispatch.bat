@echo off
setlocal
set APP_HOME=%~dp0..
set JAVA_EXE=%APP_HOME%\jre\bin\java.exe
set JAR_PATH=%APP_HOME%\backend\delivery-dispatch.jar
set SPRING_PROFILES_ACTIVE=self-host
set SERVER_ADDRESS=0.0.0.0
set SERVER_PORT=8080

start "" "%JAVA_EXE%" -jar "%JAR_PATH%" --server.address=%SERVER_ADDRESS% --server.port=%SERVER_PORT%
timeout /t 5 > nul
start http://localhost:8080
endlocal
