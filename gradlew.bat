@echo off
setlocal
set "BASE=%~dp0"
if not exist "%BASE%gradle\wrapper\gradle-wrapper.jar" (
  powershell -NoProfile -ExecutionPolicy Bypass -File "%BASE%gradle\wrapper\Get-Wrapper.ps1"
  if errorlevel 1 exit /b 1
)
set "JAVA_CMD=java"
if not defined JAVA_HOME if exist "%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe" set "JAVA_CMD=%ProgramFiles%\Android\Android Studio\jbr\bin\java.exe"
if defined JAVA_HOME set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
"%JAVA_CMD%" -classpath "%BASE%gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*
exit /b %errorlevel%