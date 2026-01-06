@echo off
echo Fixing all Java file encoding issues...

REM Create a PowerShell script to fix all Java files
powershell -Command "
$files = Get-ChildItem -Recurse -Filter '*.java'
foreach ($file in $files) {
    Write-Host 'Fixing:' $file.FullName
    
    # Read the file content
    $content = Get-Content $file.FullName -Encoding UTF8
    
    # Replace common Chinese patterns with English
    $content = $content -replace '娴佸紡瀹㈡埛绔帴鍙�', 'Stream Client Interface'
    $content = $content -replace '娴佸鐞嗗櫒鎺ュ彛', 'Stream Handler Interface'
    $content = $content -replace '娑堟伅鍩虹被', 'Message Base Class'
    $content = $content -replace '璇锋眰娑堟伅', 'Request Message'
    $content = $content -replace '鍝嶅簲娑堟伅', 'Response Message'
    $content = $content -replace '娑堟伅绫诲瀷鏋氫妇', 'Message Type Enum'
    $content = $content -replace '鍝嶅簲澶勭悊鍣ㄦ帴鍙�', 'Response Handler Interface'
    $content = $content -replace '鍝嶅簲鍙戦�鍣ㄦ帴鍙�', 'Response Sender Interface'
    $content = $content -replace '浼氳瘽绠＄悊鍣�', 'Session Manager'
    $content = $content -replace '娑堟伅椤哄簭绠＄悊鍣�', 'Message Order Manager'
    $content = $content -replace 'JSON宸ュ叿绫�', 'JSON Utility Class'
    $content = $content -replace 'Topic宸ュ叿绫�', 'Topic Utility Class'
    $content = $content -replace '瀹㈡埛绔厤缃�', 'Client Configuration'
    $content = $content -replace '澶勭悊鍣ㄩ厤缃�', 'Handler Configuration'
    $content = $content -replace '浼氳瘽淇℃伅', 'Session Information'
    $content = $content -replace '娴佸紡寮傚父', 'Stream Exception'
    
    # Replace inline Chinese comments
    $content = $content -replace '鍙戦�鍗曞悜璇锋眰', 'Send one-way request'
    $content = $content -replace '鍙戦�娴佸紡璇锋眰', 'Send streaming request'
    $content = $content -replace '娉ㄥ唽鍝嶅簲澶勭悊鍣�', 'Register response handler'
    $content = $content -replace '鍙栨秷鍝嶅簲澶勭悊鍣�', 'Unregister response handler'
    $content = $content -replace '鑾峰彇瀹㈡埛绔厤缃�', 'Get client configuration'
    $content = $content -replace '妫�鏌ュ鎴风鏄惁杩炴帴', 'Check if client is connected'
    $content = $content -replace '鍏抽棴瀹㈡埛绔�', 'Close client'
    
    # Write the fixed content back
    $content | Set-Content $file.FullName -Encoding UTF8
}
Write-Host 'All Java files have been fixed.'
"

echo Fix completed.
echo Building project...

REM Build the project
gradlew clean compileJava

if %errorlevel% equ 0 (
    echo Build successful!
    echo All compilation errors have been fixed.
) else (
    echo Build failed. Please check the errors above.
)