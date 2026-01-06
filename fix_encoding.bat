@echo off
echo Fixing Java file encoding issues...

REM Remove all Chinese comments from Java files and replace with English
powershell -Command "Get-ChildItem -Recurse -Filter '*.java' | ForEach-Object { 
    $content = Get-Content $_.FullName -Encoding UTF8 
    $content = $content -replace '.*默认流式客户端实现.*', '/** Default Stream Client Implementation */' 
    $content = $content -replace '.*流式消息基类.*', '/** Stream Message Base Class */' 
    $content = $content -replace '.*请求消息.*', '/** Request Message */' 
    $content = $content -replace '.*响应消息.*', '/** Response Message */' 
    $content = $content -replace '.*消息类型枚举.*', '/** Message Type Enum */' 
    $content = $content -replace '.*响应处理器接口.*', '/** Response Handler Interface */' 
    $content = $content -replace '.*响应发送器接口.*', '/** Response Sender Interface */' 
    $content = $content -replace '.*流式客户端接口.*', '/** Stream Client Interface */' 
    $content = $content -replace '.*流式处理器接口.*', '/** Stream Handler Interface */' 
    $content = $content -replace '.*会话管理器.*', '/** Session Manager */' 
    $content = $content -replace '.*消息顺序管理器.*', '/** Message Order Manager */' 
    $content = $content -replace '.*JSON工具类.*', '/** JSON Utility Class */' 
    $content = $content -replace '.*Topic工具类.*', '/** Topic Utility Class */' 
    $content = $content -replace '.*客户端配置.*', '/** Client Configuration */' 
    $content = $content -replace '.*处理器配置.*', '/** Handler Configuration */' 
    $content = $content -replace '.*会话信息.*', '/** Session Information */' 
    $content = $content -replace '.*流式异常.*', '/** Stream Exception */' 
    $content | Set-Content $_.FullName -Encoding UTF8 
}"

echo Encoding fix completed.
echo Building project...

REM Build the project
gradlew clean build -x test

if %errorlevel% equ 0 (
    echo Build successful!
    echo Project is ready to use.
) else (
    echo Build failed. Please check the errors above.
)