$ids = 30001..30012
$dept = "Computer Science and Engineering"
$body = '{"department":"' + $dept + '"}'

foreach ($id in $ids) {
    try {
        $result = Invoke-RestMethod -Uri "http://localhost:8080/api/students/$id" -Method PUT -Body $body -ContentType "application/json"
        Write-Host "Updated student $id - success: $($result.success)"
    } catch {
        Write-Host "Failed to update student $id"
    }
}

Write-Host "Done! Verifying..."
$students = Invoke-RestMethod -Uri "http://localhost:8080/api/students/department/Computer Science and Engineering" -Method GET
Write-Host "CSE students count: $($students.Count)"
