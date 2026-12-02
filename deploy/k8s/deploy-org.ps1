param(
    [Parameter(Mandatory = $true)][string]$OrgSlug,
    [Parameter(Mandatory = $true)][string]$OrgName,
    [string]$OrgType = "GENERAL",
    [string]$ElectionTitle = "",
    [Parameter(Mandatory = $true)][string]$DbUrl,
    [Parameter(Mandatory = $true)][string]$DbUser,
    [Parameter(Mandatory = $true)][string]$DbPassword,
    [string]$AdminUser = "",
    [string]$AdminPassword = "",
    [string]$IngressHost = "",
    [string]$ImageRepo = "face-verified-voting-system",
    [string]$ImageTag = "1.0.0",
    [string]$GeminiApiKey = ""
)

$ErrorActionPreference = "Stop"
$Slug = $OrgSlug.ToLower() -replace '[^a-z0-9-]', '-'
if ([string]::IsNullOrWhiteSpace($ElectionTitle)) { $ElectionTitle = "$OrgName Leadership Election 2026" }
if ([string]::IsNullOrWhiteSpace($AdminUser)) { $AdminUser = "${Slug}_admin" }
if ([string]::IsNullOrWhiteSpace($IngressHost)) { $IngressHost = "$Slug.voting.example.com" }

$ChartPath = Join-Path $PSScriptRoot "voting-org-chart"
if (-not (Get-Command helm -ErrorAction SilentlyContinue)) {
    Write-Error "Helm CLI is required for scripted provisioning. Install Helm or edit deploy/k8s/examples/crce-infosys-pods.yaml and run 'kubectl apply -f'."
}

$ArgsList = @(
    "upgrade", "--install", "org-$Slug", $ChartPath,
    "--set", "org.slug=$Slug",
    "--set", "org.name=$OrgName",
    "--set", "org.type=$OrgType",
    "--set", "org.electionTitle=$ElectionTitle",
    "--set", "org.adminUsername=$AdminUser",
    "--set", "org.adminPassword=$AdminPassword",
    "--set", "database.url=$DbUrl",
    "--set", "database.username=$DbUser",
    "--set", "database.password=$DbPassword",
    "--set", "ingress.host=$IngressHost",
    "--set", "image.repository=$ImageRepo",
    "--set", "image.tag=$ImageTag",
    "--set", "gemini.apiKey=$GeminiApiKey"
)

Write-Host "Deploying isolated voting pod for '$OrgName' in namespace 'org-$Slug' ($IngressHost)..."
& helm @ArgsList
