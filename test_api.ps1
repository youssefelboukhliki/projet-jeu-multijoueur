Write-Host "Testing categories..."
Invoke-RestMethod -Uri "http://127.0.0.1:8000/api/categories" -Method Get | ConvertTo-Json -Depth 5

Write-Host "Creating test account..."
$random = Get-Random
$email = "soutenance$random@test.com"
$body = @{
  name = "Youssef"
  email = $email
  password = "123456"
} | ConvertTo-Json
Invoke-RestMethod -Uri "http://127.0.0.1:8000/api/register" -Method Post -ContentType "application/json" -Body $body | ConvertTo-Json -Depth 5

Write-Host "Testing login with $email ..."
$login = @{
  email = $email
  password = "123456"
} | ConvertTo-Json
Invoke-RestMethod -Uri "http://127.0.0.1:8000/api/login" -Method Post -ContentType "application/json" -Body $login | ConvertTo-Json -Depth 5

Write-Host "Testing games endpoint..."
Invoke-RestMethod -Uri "http://127.0.0.1:8000/api/games" -Method Get | ConvertTo-Json -Depth 5
