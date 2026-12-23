param(
    [ValidatePattern("^[A-Za-z0-9_][A-Za-z0-9_.-]{0,127}$")]
    [string]$ImageTag = (Get-Date -Format "yyyyMMddHHmmss")
)

$ErrorActionPreference = "Stop"
$repositoryRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$nonprodRoot = Join-Path $repositoryRoot "terraform\environments\nonprod"
$region = "ap-south-1"

$aws = Get-Command aws.exe -ErrorAction Stop
$repositoryOutput = & terraform "-chdir=$nonprodRoot" output -json ecr_repository_urls
if ($LASTEXITCODE -ne 0) {
    throw "Unable to read ECR repository URLs from Terraform state."
}

$repositories = $repositoryOutput | ConvertFrom-Json
$authRepository = $repositories.PSObject.Properties["auth-service"]
if ($null -eq $authRepository) {
    throw "Terraform output does not contain the auth-service ECR repository."
}

$registry = ($authRepository.Value -split "/")[0]
$password = & $aws.Source ecr get-login-password --region $region
if ($LASTEXITCODE -ne 0) {
    throw "Unable to obtain an ECR login token with the current AWS CLI identity."
}

$password | & docker login --username AWS --password-stdin $registry
Remove-Variable password
if ($LASTEXITCODE -ne 0) {
    throw "Docker could not authenticate to ECR."
}

$images = [ordered]@{
    "auth-service"       = "backend\auth-service\Dockerfile"
    "customer-service"   = "backend\customer-service\Dockerfile"
    "product-service"    = "backend\product-service\Dockerfile"
    "order-service"      = "backend\order-service\Dockerfile"
    "inventory-service"  = "backend\inventory-service\Dockerfile"
    "purchasing-service" = "backend\purchasing-service\Dockerfile"
    "billing-service"    = "backend\billing-service\Dockerfile"
    "pricing-service"    = "backend\pricing-service\Dockerfile"
    "contract-service"   = "backend\contract-service\Dockerfile"
    "api-gateway"        = "backend\api-gateway\Dockerfile"
    "careflow-frontend"  = "frontend\careflow-web\Dockerfile"
}

foreach ($service in $images.Keys) {
    $repository = $repositories.PSObject.Properties[$service]
    if ($null -eq $repository) {
        throw "Terraform output does not contain the $service ECR repository."
    }

    $dockerfile = Join-Path $repositoryRoot $images[$service]
    $imageUri = "{0}:{1}" -f $repository.Value, $ImageTag

    & docker build --file $dockerfile --tag $imageUri $repositoryRoot
    if ($LASTEXITCODE -ne 0) {
        throw "Docker build failed for $service."
    }

    & docker push $imageUri
    if ($LASTEXITCODE -ne 0) {
        throw "Docker push failed for $service."
    }
}

Write-Output "All CareFlow images were pushed with tag $ImageTag."
