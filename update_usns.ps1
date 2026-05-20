$ids = 30001..30012

foreach ($id in $ids) {
    try {
        # Fetch current student to get their numeric USN
        $student = Invoke-RestMethod -Uri "http://localhost:8080/api/students/$id" -Method GET
        $oldUsn = $student.usn
        
        if ($oldUsn -and [int]::TryParse($oldUsn, [ref]$null)) {
            $padded = $oldUsn.PadLeft(3, '0')
            $newUsn = "1db22cs" + $padded
            
            $body = @{
                usn = $newUsn
            } | ConvertTo-Json
            
            $result = Invoke-RestMethod -Uri "http://localhost:8080/api/students/$id" -Method PUT -Body $body -ContentType "application/json"
            Write-Host "Updated student $id ($($student.name)) - Old USN: $oldUsn -> New USN: $newUsn - success: $($result.success)"
        } else {
            Write-Host "Skipped student $id ($($student.name)) - USN is not numeric: $oldUsn"
        }
    } catch {
        Write-Host "Failed to update student $id : $_"
    }
}

Write-Host "Verification: Fetching updated CSE students..."
$students = Invoke-RestMethod -Uri "http://localhost:8080/api/students/department/Computer Science and Engineering" -Method GET
foreach ($s in $students) {
    Write-Host "$($s.name) (ID: $($s.studentId)) - USN: $($s.usn)"
}
