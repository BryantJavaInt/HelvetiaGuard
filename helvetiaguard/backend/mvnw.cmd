@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script
@REM ----------------------------------------------------------------------------
@echo off
@setlocal

@REM Strip trailing backslash from %~dp0 to prevent quote-escape bug
set "MAVEN_PROJECTBASEDIR=%~dp0"
if "%MAVEN_PROJECTBASEDIR:~-1%"=="\" set "MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR:~0,-1%"

set "WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"
set "WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.properties"

@REM Read wrapperUrl from properties file
for /F "usebackq tokens=1,* delims==" %%a in ("%WRAPPER_PROPERTIES%") do (
    if /I "%%a"=="wrapperUrl" set "WRAPPER_JAR_URL=%%b"
)

@REM Download wrapper JAR if absent
if not exist "%WRAPPER_JAR%" (
    echo Downloading Maven Wrapper...
    powershell -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12;(New-Object Net.WebClient).DownloadFile('%WRAPPER_JAR_URL%','%WRAPPER_JAR%')"
    if errorlevel 1 ( echo ERROR: Failed to download maven-wrapper.jar & exit /b 1 )
)

@REM Resolve java executable
if defined JAVA_HOME (
    set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVA_EXE=java.exe"
)

@REM Launch Maven Wrapper
"%JAVA_EXE%" -classpath "%WRAPPER_JAR%" "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" org.apache.maven.wrapper.MavenWrapperMain %*
@endlocal