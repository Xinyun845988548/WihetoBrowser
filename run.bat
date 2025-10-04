@echo off
setlocal

:: 配置路径
set "JAVAFX_LIB=C:\Program Files\Java\javafx-sdk-24.0.2\lib"
set "JAVA_HOME=C:\Program Files\Java\jdk-25"
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "SRC=c:\Users\Administrator\Desktop\WihetoTeams\src\main\java"
set "RES=c:\Users\Administrator\Desktop\WihetoTeams\src\main\resources"
set "OUT=c:\Users\Administrator\Desktop\WihetoTeams\build\classes"

:: 创建输出目录
if not exist "%OUT%" mkdir "%OUT%"

:: 复制资源文件
xcopy /y /q "%RES%\*" "%OUT%\" >nul

:: 编译 Java 文件
echo 正在编译 Java 文件...
javac --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.web -encoding UTF-8 -d "%OUT%" "%SRC%\com\wiheto\browser\MainApp.java" "%SRC%\com\wiheto\browser\BrowserController.java"
if errorlevel 1 (
    echo 编译失败，请检查错误信息。
    goto :end
)

:: 运行程序
echo 正在启动应用程序...
pushd "%OUT%"
java --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.web com.wiheto.browser.MainApp
popd

:end
endlocal
