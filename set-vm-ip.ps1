# VM_IP替换脚本 - 在PowerShell中运行
# 用法: .\set-vm-ip.ps1 192.168.1.100

param(
    [Parameter(Mandatory=$true)]
    [string]$VmIp
)

$configFile = "D:\课程\大三下\企业开发\大作业\campus-trade-platform\backend\src\main\resources\application.yml"

if (-not (Test-Path $configFile)) {
    Write-Host "错误: 找不到 $configFile" -ForegroundColor Red
    exit 1
}

$content = Get-Content $configFile -Raw
$content = $content -replace 'VM_IP', $VmIp
Set-Content $configFile -Value $content -Encoding UTF8

Write-Host "✅ 已将 application.yml 中的 VM_IP 替换为 $VmIp" -ForegroundColor Green
Write-Host "现在可以启动后端: cd backend && mvn spring-boot:run"
