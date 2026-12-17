@echo off
echo ============================================
echo   GogleNet Mall - Maven Wrapper Setup
echo ============================================
echo.

echo Downloading Maven Wrapper...

powershell -Command "Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper-distribution/3.2.0/maven-wrapper-distribution-3.2.0-bin.zip' -OutFile 'mvn-wrapper.zip'"

if exist mvn-wrapper.zip (
    powershell -Command "Expand-Archive -Path 'mvn-wrapper.zip' -DestinationPath '.' -Force"
    del mvn-wrapper.zip
    echo Maven Wrapper installed successfully!
) else (
    echo Failed to download Maven Wrapper
    echo.
    echo Please install Maven manually or use an IDE like IntelliJ IDEA
    pause
    exit /b 1
)

echo.
echo You can now run: mvnw.cmd spring-boot:run
pause
