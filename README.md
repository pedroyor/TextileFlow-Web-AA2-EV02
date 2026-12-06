# TextileFlow ERP - Detalle de pedidos web

Evidencia GA7-220501096-AA2-EV02. Modulo web con Servlet, JSP, formularios GET y POST y acceso a MySQL mediante JDBC.

## Requisitos

- JDK 21 y Apache Tomcat 10.1.
- MySQL con el esquema textileflow_erp de la Guia 6.
- MySQL Connector/J: https://dev.mysql.com/downloads/connector/j/

## Ejecucion en Windows

Con Tomcat detenido, abre PowerShell en la carpeta del proyecto y ejecuta:

    $tomcat = Read-Host "Ruta de la carpeta principal de Tomcat"
    $app = Join-Path $tomcat "webapps\textileflow"
    $clases = Join-Path $app "WEB-INF\classes"
    $lib = Join-Path $app "WEB-INF\lib"
    New-Item -ItemType Directory -Force -Path $clases, $lib | Out-Null
    $fuentes = @(Get-ChildItem .\src\main\java -Recurse -Filter *.java | ForEach-Object { $_.FullName })
    javac -encoding UTF-8 -cp (Join-Path $tomcat "lib\servlet-api.jar") -d $clases @fuentes
    Copy-Item .\src\main\webapp\index.jsp -Destination $app -Force

Copia el JAR de Connector/J a webapps\textileflow\WEB-INF\lib dentro de Tomcat.
Luego ingresa las credenciales de MySQL en la misma terminal e inicia Tomcat:

    $env:DB_USUARIO = Read-Host "Usuario de MySQL"
    $env:DB_CLAVE = [System.Net.NetworkCredential]::new("mysql", (Read-Host "Clave de MySQL" -AsSecureString)).Password
    & (Join-Path $tomcat "bin\catalina.bat") run

Abre http://localhost:8080/textileflow/detalles.
La conexion por defecto usa localhost:3306. Si tu servidor usa otra direccion o puerto, configura DB_URL con la URL JDBC correspondiente.
