@echo off
setlocal EnableExtensions EnableDelayedExpansion
title Start Vue And Redis

set "ROOT_DIR=%~dp0"
set "VUE_DIR=%ROOT_DIR%behind"
set "REDIS_PORT=6379"

REM Set your Redis executable full path here if auto-detect fails.
set "REDIS_SERVER=D:\WorkTool\Redis-x64-5.0.14.1\redis-server.exe"
set "REDIS_CONF=D:\WorkTool\Redis-x64-5.0.14.1\redis.windows.conf"

echo.
echo [1/3] Check npm...
where npm >nul 2>nul
if errorlevel 1 (
  echo npm not found. Please install Node.js first.
  pause
  exit /b 1
)

if not exist "%VUE_DIR%\package.json" (
  echo Vue project not found: "%VUE_DIR%\package.json"
  pause
  exit /b 1
)

echo.
echo [2/3] Check Redis on port %REDIS_PORT%...
set "REDIS_RUNNING="
for /f "tokens=5" %%a in ('netstat -ano ^| findstr /r /c:":%REDIS_PORT% .*LISTENING"') do (
  set "REDIS_RUNNING=1"
)

if defined REDIS_RUNNING (
  echo Redis is already running on port %REDIS_PORT%.
) else (
  if not defined REDIS_SERVER (
    for %%f in (
      "D:\Redis\redis-server.exe"
      "D:\Program Files\Redis\redis-server.exe"
      "C:\Redis\redis-server.exe"
      "C:\Program Files\Redis\redis-server.exe"
      "C:\Program Files\Memurai\memurai.exe"
    ) do (
      if exist "%%~f" (
        set "REDIS_SERVER=%%~f"
        goto :foundRedis
      )
    )

    for /f "delims=" %%f in ('where redis-server 2^>nul') do (
      set "REDIS_SERVER=%%f"
      goto :foundRedis
    )
  )

  :foundRedis
  if not defined REDIS_SERVER (
    echo redis-server.exe not found.
    echo Edit this file and set REDIS_SERVER to your Redis full path.
    echo Example: set "REDIS_SERVER=D:\Redis\redis-server.exe"
    pause
    exit /b 1
  )

  echo Starting Redis from:
  echo %REDIS_SERVER%
  if exist "%REDIS_CONF%" (
    start "Redis" "%REDIS_SERVER%" "%REDIS_CONF%"
  ) else (
    start "Redis" "%REDIS_SERVER%"
  )
  timeout /t 2 /nobreak >nul
)

echo.
echo [3/3] Start Vue admin...
start "Vue Admin" cmd /k cd /d "%VUE_DIR%" ^&^& npm run dev

echo.
echo Done.
echo Redis port: %REDIS_PORT%
echo Vue dir: %VUE_DIR%
pause
