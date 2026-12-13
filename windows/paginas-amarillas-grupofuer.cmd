@echo off
rem Lanzador Windows para Contact Search Script - Grupo Fuertes (delega en el .ps1 de esta carpeta)
setlocal
powershell -ExecutionPolicy Bypass -File "%~dp0paginas-amarillas-grupofuer.ps1" %*
exit /b %ERRORLEVEL%
