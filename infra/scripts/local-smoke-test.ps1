$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
[System.Net.WebRequest]::DefaultWebProxy = New-Object System.Net.WebProxy

$baseUrl = 'http://localhost:38080'

function Invoke-Json {
    param(
        [Parameter(Mandatory = $true)][string]$Method,
        [Parameter(Mandatory = $true)][string]$Url,
        [object]$Body = $null,
        [string]$Token = $null
    )

    $params = @{
        Uri = $Url
        Method = $Method
        Proxy = $null
        Headers = @{}
    }

    if ($Token) {
        $params.Headers['Authorization'] = "Bearer $Token"
    }

    if ($null -ne $Body) {
        $params.ContentType = 'application/json'
        $params.Body = $Body | ConvertTo-Json -Depth 10
    }

    Invoke-RestMethod @params
}

function New-User {
    param(
        [Parameter(Mandatory = $true)][string]$AdminToken,
        [Parameter(Mandatory = $true)][string]$Email,
        [Parameter(Mandatory = $true)][string]$DisplayName,
        [Parameter(Mandatory = $true)][string]$Password,
        [Parameter(Mandatory = $true)][string[]]$Roles
    )

    Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/users" -Token $AdminToken -Body @{
        email = $Email
        displayName = $DisplayName
        password = $Password
        status = 'ACTIVE'
        roles = $Roles
    }
}

$health = Invoke-Json -Method 'GET' -Url "$baseUrl/actuator/health"

$adminLogin = Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/auth/login" -Body @{
    email = 'admin@dataflare.local'
    password = 'DataflareAdmin123!'
}

$adminToken = $adminLogin.accessToken
$suffix = [Guid]::NewGuid().ToString('N').Substring(0, 8)

$operatorEmail = "curl-operator-$suffix@dataflare.local"
$supervisorEmail = "curl-supervisor-$suffix@dataflare.local"
$managerEmail = "curl-manager-$suffix@dataflare.local"
$auditorEmail = "curl-auditor-$suffix@dataflare.local"

[void](New-User -AdminToken $adminToken -Email $operatorEmail -DisplayName 'Curl Operator' -Password 'Operator123!' -Roles @('OPERATOR'))
[void](New-User -AdminToken $adminToken -Email $supervisorEmail -DisplayName 'Curl Supervisor' -Password 'Supervisor123!' -Roles @('SUPERVISOR'))
[void](New-User -AdminToken $adminToken -Email $managerEmail -DisplayName 'Curl Manager' -Password 'Manager123!' -Roles @('MANAGER'))
[void](New-User -AdminToken $adminToken -Email $auditorEmail -DisplayName 'Curl Auditor' -Password 'Auditor123!' -Roles @('AUDITOR'))

$operatorToken = (Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/auth/login" -Body @{ email = $operatorEmail; password = 'Operator123!' }).accessToken
$supervisorToken = (Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/auth/login" -Body @{ email = $supervisorEmail; password = 'Supervisor123!' }).accessToken
$managerLogin = Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/auth/login" -Body @{ email = $managerEmail; password = 'Manager123!' }
$managerToken = $managerLogin.accessToken
$managerId = $managerLogin.user.id
$auditorToken = (Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/auth/login" -Body @{ email = $auditorEmail; password = 'Auditor123!' }).accessToken

$unit = Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/catalog/units" -Token $adminToken -Body @{
    code = "u-smoke-$suffix"
    name = "Smoke Unit $suffix"
    status = 'ACTIVE'
}

$equipment = Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/catalog/equipment" -Token $adminToken -Body @{
    unitId = $unit.id
    code = "eq-smoke-$suffix"
    name = "Smoke Equipment $suffix"
    status = 'ACTIVE'
}

$reason = Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/catalog/reasons" -Token $adminToken -Body @{
    code = "reason-smoke-$suffix"
    name = "Smoke Reason $suffix"
    description = "Smoke reason $suffix"
    status = 'ACTIVE'
}

$event = Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/events" -Token $operatorToken -Body @{
    unitId = $unit.id
    equipmentId = $equipment.id
    reasonId = $reason.id
    occurredAt = '2026-03-22T08:30:00Z'
    burnedVolume = 17.5
    description = 'Smoke test event created by script'
}

$eventId = $event.id

$eventUpdated = Invoke-Json -Method 'PUT' -Url "$baseUrl/api/v1/events/$eventId" -Token $operatorToken -Body @{
    unitId = $unit.id
    equipmentId = $equipment.id
    reasonId = $reason.id
    occurredAt = '2026-03-22T09:15:00Z'
    burnedVolume = 19.875
    description = 'Smoke test event updated before submit'
}

$tempFile = Join-Path $env:TEMP "dataflare-smoke-$suffix.pdf"
Set-Content -Path $tempFile -Value 'smoke attachment payload' -NoNewline

try {
    $attachmentRaw = curl.exe --noproxy '*' -sS -X POST "$baseUrl/api/v1/events/$eventId/attachments" -H "Authorization: Bearer $operatorToken" -F "file=@$tempFile;type=application/pdf"
    $attachment = $attachmentRaw | ConvertFrom-Json

    $submitted = Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/events/$eventId/submit" -Token $operatorToken

    $workflowReview = Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/workflows/$eventId/review" -Token $supervisorToken -Body @{
        justification = 'Smoke review started'
    }

    $workflowId = $workflowReview.workflowId

    $workflowApproved = Invoke-Json -Method 'POST' -Url "$baseUrl/api/v1/workflows/$eventId/approve" -Token $managerToken -Body @{
        justification = 'Smoke approval completed'
    }

    $eventAudit = Invoke-Json -Method 'GET' -Url "$baseUrl/api/v1/audit?aggregateType=EVENT&aggregateId=$eventId&sort=occurredAt,asc" -Token $auditorToken
    $workflowAudit = Invoke-Json -Method 'GET' -Url "$baseUrl/api/v1/audit?aggregateType=WORKFLOW&aggregateId=$workflowId&sort=occurredAt,asc" -Token $adminToken
    $attachmentAudit = Invoke-Json -Method 'GET' -Url "$baseUrl/api/v1/audit?aggregateType=ATTACHMENT&aggregateId=$($attachment.id)" -Token $adminToken
    $actorAudit = Invoke-Json -Method 'GET' -Url "$baseUrl/api/v1/audit?actorUserId=$managerId" -Token $adminToken

    [pscustomobject]@{
        health = $health.status
        users = @{
            operator = $operatorEmail
            supervisor = $supervisorEmail
            manager = $managerEmail
            auditor = $auditorEmail
        }
        catalog = @{
            unitId = $unit.id
            equipmentId = $equipment.id
            reasonId = $reason.id
        }
        event = @{
            id = $eventId
            updatedStatus = $eventUpdated.status
            submittedStatus = $submitted.status
        }
        attachment = @{
            id = $attachment.id
            fileName = $attachment.fileName
            versionNumber = $attachment.versionNumber
        }
        workflow = @{
            workflowId = $workflowId
            reviewStatus = $workflowReview.status
            approvalStatus = $workflowApproved.status
        }
        audit = @{
            eventActions = @($eventAudit.content | ForEach-Object { $_.actionType })
            workflowActions = @($workflowAudit.content | ForEach-Object { $_.actionType })
            attachmentActions = @($attachmentAudit.content | ForEach-Object { $_.actionType })
            managerActorActions = @($actorAudit.content | ForEach-Object { $_.actionType })
        }
    } | ConvertTo-Json -Depth 8
}
finally {
    Remove-Item $tempFile -ErrorAction SilentlyContinue
}