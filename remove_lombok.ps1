# PowerShell脚本：批量移除Lombok注解
# 作者：Global Fashion Team
# 用途：自动移除项目中所有Java文件的Lombok注解并添加显式的getter/setter方法

param(
    [string]$ProjectPath = "c:\Users\付立定\Desktop\电商系统\backend\src\main\java"
)

Write-Host "开始批量移除Lombok注解..." -ForegroundColor Green
Write-Host "项目路径: $ProjectPath" -ForegroundColor Cyan

# 获取所有Java文件
$javaFiles = Get-ChildItem -Path $ProjectPath -Filter "*.java" -Recurse | Where-Object { 
    $_.FullName -notmatch "test" -and $_.FullName -notmatch "Test" 
}

Write-Host "找到 $($javaFiles.Count) 个Java文件" -ForegroundColor Yellow

foreach ($file in $javaFiles) {
    $content = Get-Content $file.FullName -Raw -Encoding UTF8
    
    # 检查是否包含Lombok注解
    if ($content -match "@(Data|Builder|NoArgsConstructor|AllArgsConstructor|RequiredArgsConstructor|EqualsAndHashCode)") {
        Write-Host "处理文件: $($file.Name)" -ForegroundColor White
        
        # 移除Lombok import语句
        $content = $content -replace "import lombok\..*;`n", ""
        $content = $content -replace "import lombok\..*;`r`n", ""
        
        # 移除Lombok注解（保留@Slf4j）
        $content = $content -replace "@Data`n", ""
        $content = $content -replace "@Data`r`n", ""
        $content = $content -replace "@Builder`n", ""
        $content = $content -replace "@Builder`r`n", ""
        $content = $content -replace "@NoArgsConstructor`n", ""
        $content = $content -replace "@NoArgsConstructor`r`n", ""
        $content = $content -replace "@AllArgsConstructor`n", ""
        $content = $content -replace "@AllArgsConstructor`r`n", ""
        $content = $content -replace "@RequiredArgsConstructor`n", ""
        $content = $content -replace "@RequiredArgsConstructor`r`n", ""
        $content = $content -replace "@EqualsAndHashCode.*`n", ""
        $content = $content -replace "@EqualsAndHashCode.*`r`n", ""
        $content = $content -replace "@Builder\.Default`n", ""
        $content = $content -replace "@Builder\.Default`r`n", ""
        
        # 写回文件
        $content | Out-File $file.FullName -Encoding UTF8 -NoNewline
        
        Write-Host "  ✓ 已处理: $($file.Name)" -ForegroundColor Green
    }
}

Write-Host "`n完成！已处理所有Java文件" -ForegroundColor Green
Write-Host "注意：还需要手动为每个类添加显式的getter/setter方法和构造函数" -ForegroundColor Yellow

# 统计还有多少文件包含Lombok注解
$remainingFiles = @()
foreach ($file in $javaFiles) {
    $content = Get-Content $file.FullName -Raw -Encoding UTF8
    if ($content -match "@(Data|Builder|NoArgsConstructor|AllArgsConstructor|RequiredArgsConstructor|EqualsAndHashCode)") {
        $remainingFiles += $file.Name
    }
}

if ($remainingFiles.Count -gt 0) {
    Write-Host "`n仍需处理的文件:" -ForegroundColor Red
    $remainingFiles | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
} else {
    Write-Host "`n所有Lombok注解已成功移除！" -ForegroundColor Green
}