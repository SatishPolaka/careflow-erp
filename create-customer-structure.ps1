$base = "backend\customer-service"

# All required directories
$directories = @(
    "src\main\java\com\careflow\customer\config",
    "src\main\java\com\careflow\customer\common\exception",
    "src\main\java\com\careflow\customer\domain\entity",
    "src\main\java\com\careflow\customer\domain\repository",
    "src\main\java\com\careflow\customer\dto\request",
    "src\main\java\com\careflow\customer\dto\response",
    "src\main\java\com\careflow\customer\mapper",
    "src\main\java\com\careflow\customer\service",
    "src\main\java\com\careflow\customer\web",
    "src\main\resources",
    "src\test\java\com\careflow\customer"
)

# All required files
$files = @(
    "pom.xml",
    "src\main\java\com\careflow\customer\CustomerServiceApplication.java",
    "src\main\java\com\careflow\customer\config\OpenApiConfig.java",
    "src\main\java\com\careflow\customer\common\ApiResponse.java",
    "src\main\java\com\careflow\customer\common\ErrorDetail.java",
    "src\main\java\com\careflow\customer\common\PageResponse.java",
    "src\main\java\com\careflow\customer\common\exception\ResourceNotFoundException.java",
    "src\main\java\com\careflow\customer\common\exception\BusinessRuleException.java",
    "src\main\java\com\careflow\customer\common\exception\ConflictException.java",
    "src\main\java\com\careflow\customer\common\exception\GlobalExceptionHandler.java",
    "src\main\java\com\careflow\customer\domain\entity\SystemSetting.java",
    "src\main\java\com\careflow\customer\domain\entity\Currency.java",
    "src\main\java\com\careflow\customer\domain\entity\CustomerType.java",
    "src\main\java\com\careflow\customer\domain\entity\Customer.java",
    "src\main\java\com\careflow\customer\domain\entity\CustomerContact.java",
    "src\main\java\com\careflow\customer\domain\entity\CustomerAddress.java",
    "src\main\java\com\careflow\customer\domain\entity\CustomerBranch.java",
    "src\main\java\com\careflow\customer\domain\repository\SystemSettingRepository.java",
    "src\main\java\com\careflow\customer\domain\repository\CurrencyRepository.java",
    "src\main\java\com\careflow\customer\domain\repository\CustomerTypeRepository.java",
    "src\main\java\com\careflow\customer\domain\repository\CustomerRepository.java",
    "src\main\java\com\careflow\customer\domain\repository\CustomerContactRepository.java",
    "src\main\java\com\careflow\customer\domain\repository\CustomerAddressRepository.java",
    "src\main\java\com\careflow\customer\domain\repository\CustomerBranchRepository.java",
    "src\main\java\com\careflow\customer\dto\request\CreateCustomerRequest.java",
    "src\main\java\com\careflow\customer\dto\request\UpdateCustomerRequest.java",
    "src\main\java\com\careflow\customer\dto\request\ChangeStatusRequest.java",
    "src\main\java\com\careflow\customer\dto\request\ContactRequest.java",
    "src\main\java\com\careflow\customer\dto\request\AddressRequest.java",
    "src\main\java\com\careflow\customer\dto\request\BranchRequest.java",
    "src\main\java\com\careflow\customer\dto\response\CustomerResponse.java",
    "src\main\java\com\careflow\customer\dto\response\CustomerSummaryResponse.java",
    "src\main\java\com\careflow\customer\dto\response\CustomerTypeResponse.java",
    "src\main\java\com\careflow\customer\dto\response\CurrencyResponse.java",
    "src\main\java\com\careflow\customer\dto\response\ContactResponse.java",
    "src\main\java\com\careflow\customer\dto\response\AddressResponse.java",
    "src\main\java\com\careflow\customer\dto\response\BranchResponse.java",
    "src\main\java\com\careflow\customer\dto\response\SystemSettingsResponse.java",
    "src\main\java\com\careflow\customer\mapper\CustomerMapper.java",
    "src\main\java\com\careflow\customer\service\CustomerService.java",
    "src\main\java\com\careflow\customer\service\ContactService.java",
    "src\main\java\com\careflow\customer\service\AddressService.java",
    "src\main\java\com\careflow\customer\service\BranchService.java",
    "src\main\java\com\careflow\customer\service\LookupService.java",
    "src\main\java\com\careflow\customer\web\CustomerController.java",
    "src\main\java\com\careflow\customer\web\ContactController.java",
    "src\main\java\com\careflow\customer\web\AddressController.java",
    "src\main\java\com\careflow\customer\web\BranchController.java",
    "src\main\java\com\careflow\customer\web\LookupController.java",
    "src\main\resources\application.yml",
    "src\test\java\com\careflow\customer\CustomerServiceApplicationTests.java"
)

# Create directories
foreach ($directory in $directories) {
    $path = Join-Path $base $directory
    New-Item -ItemType Directory -Path $path -Force | Out-Null
}

# Create empty files without overwriting existing files
foreach ($file in $files) {
    $path = Join-Path $base $file

    if (-not (Test-Path $path)) {
        New-Item -ItemType File -Path $path | Out-Null
    }
}

Write-Host "Customer Service folder structure created successfully!" -ForegroundColor Green
Write-Host "Directories: $($directories.Count)"
Write-Host "Files: $($files.Count)"