# FIS Backend - End-to-End Workflow Test and Consistency Check
# Phase 7 - API Documentation and Testing
$ErrorActionPreference = "Stop"
$BASE_URL = "http://localhost:8081"
$global:PASS = 0
$global:FAIL = 0
$RUN_ID = Get-Date -Format "HHmmss"  # Unique suffix for this test run

function Check-Result {
    param($Label, $Condition, $Detail = "")
    if ($Condition) {
        Write-Host "  [PASS] $Label" -ForegroundColor Green
        $global:PASS++
    } else {
        Write-Host "  [FAIL] $Label $Detail" -ForegroundColor Red
        $global:FAIL++
    }
}

function Invoke-Api {
    param($Method, $Path, $Body = $null, $Token = $null)
    $headers = @{ "Content-Type" = "application/json" }
    if ($Token) { $headers["Authorization"] = "Bearer $Token" }
    $uri = "$BASE_URL$Path"
    try {
        if ($Body) {
            return Invoke-RestMethod -Uri $uri -Method $Method -Headers $headers -Body ($Body | ConvertTo-Json -Depth 10)
        } else {
            return Invoke-RestMethod -Uri $uri -Method $Method -Headers $headers
        }
    } catch {
        $msg = $_.ErrorDetails.Message
        if ($msg) { return $msg | ConvertFrom-Json -ErrorAction SilentlyContinue }
        throw $_
    }
}

Write-Host ""
Write-Host "======================================" -ForegroundColor Cyan
Write-Host " FIS E2E Workflow Consistency Test    " -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan

# STEP 1: Login
Write-Host "`n[1] Authentication" -ForegroundColor Yellow
$loginResp = Invoke-Api -Method POST -Path "/api/auth/login" -Body @{ email = "admin@fis.com"; password = "admin123" }
$TOKEN = $loginResp.token
Check-Result "Login returns JWT token" ($TOKEN -ne $null)
Check-Result "Role is ROLE_OWNER" ($loginResp.role -eq "ROLE_OWNER")

# STEP 2: Create Storage Location
Write-Host "`n[2] Storage Location" -ForegroundColor Yellow
$locResp = Invoke-Api -Method POST -Path "/api/storage-locations" -Token $TOKEN -Body @{
    code = "E2E-WH-$RUN_ID"; name = "E2E Test Warehouse $RUN_ID"; address = "Test Address"
}
$LOC_ID = $locResp.id
Check-Result "Storage location created" ($LOC_ID -ne $null)

# STEP 3: Create Supplier
Write-Host "`n[3] Supplier" -ForegroundColor Yellow
$suppResp = Invoke-Api -Method POST -Path "/api/suppliers" -Token $TOKEN -Body @{
    name = "E2E Test Supplier $RUN_ID"; phoneNumber = "099$RUN_ID"; address = "Supplier HQ"
}
$SUPPLIER_ID = $suppResp.id
Check-Result "Supplier created" ($SUPPLIER_ID -ne $null)

# STEP 4: Create Customer
Write-Host "`n[4] Customer" -ForegroundColor Yellow
$custResp = Invoke-Api -Method POST -Path "/api/customers" -Token $TOKEN -Body @{
    phoneNumber = "098$RUN_ID"; fullName = "E2E Test Customer $RUN_ID"; address = "123 Test St"
}
$CUSTOMER_ID = $custResp.id
Check-Result "Customer created" ($CUSTOMER_ID -ne $null)

# STEP 5: Create Product with Variant
Write-Host "`n[5] Product and Variant" -ForegroundColor Yellow
$productResp = Invoke-Api -Method POST -Path "/api/products" -Token $TOKEN -Body @{
    name = "E2E Test Product"
    description = "Test product for E2E workflow"
    variants = @(
        @{ sku = "E2E-SKU-$RUN_ID"; color = "Blue"; size = "M"; price = 200000; cost = 100000; lowStockThreshold = 3 }
    )
}
$PRODUCT_ID = $productResp.id
$VARIANT_ID = $productResp.variants[0].id
Check-Result "Product created" ($PRODUCT_ID -ne $null)
Check-Result "Variant SKU = E2E-SKU-$RUN_ID" ($productResp.variants[0].sku -eq "E2E-SKU-$RUN_ID")
Check-Result "Initial totalStock = 0" ($productResp.variants[0].totalStock -eq 0)
Check-Result "Initial availableStock = 0" ($productResp.variants[0].availableStock -eq 0)

# STEP 6: Adjust Inventory (+10 units)
Write-Host "`n[6] Stock Adjustment - Add 10 units" -ForegroundColor Yellow
Invoke-Api -Method POST -Path "/api/inventory/adjust" -Token $TOKEN -Body @{
    variantId = $VARIANT_ID
    storageLocationId = $LOC_ID
    actualQuantity = 10
    reason = "E2E Test Initial Stock"
} | Out-Null

$variantCheck = (Invoke-Api -Method GET -Path "/api/products/$PRODUCT_ID" -Token $TOKEN).variants[0]
Check-Result "totalStock = 10 after adjustment" ($variantCheck.totalStock -eq 10)
Check-Result "availableStock = 10 after adjustment" ($variantCheck.availableStock -eq 10)

$stockLevels = Invoke-Api -Method GET -Path "/api/inventory/stock/$VARIANT_ID" -Token $TOKEN
Check-Result "StockLevel at warehouse = 10" ($stockLevels[0].quantity -eq 10)

# STEP 7: Create Sales Order (3 units) - Hold Stock
Write-Host "`n[7] Create Sales Order - 3 units - Hold Stock" -ForegroundColor Yellow
$soResp = Invoke-Api -Method POST -Path "/api/sales-orders" -Token $TOKEN -Body @{
    customerId = $CUSTOMER_ID
    notes = "E2E Test Order"
    items = @(@{ variantId = $VARIANT_ID; storageLocationId = $LOC_ID; quantity = 3; unitPrice = 200000 })
}
$SO_ID = $soResp.id
Check-Result "SO created with status PENDING" ($soResp.status -eq "PENDING")
Check-Result "SO total = 600000" ($soResp.totalAmount -eq 600000)

$variantAfterHold = (Invoke-Api -Method GET -Path "/api/products/$PRODUCT_ID" -Token $TOKEN).variants[0]
Check-Result "totalStock still = 10 unchanged" ($variantAfterHold.totalStock -eq 10)
Check-Result "availableStock = 7 after holding 3" ($variantAfterHold.availableStock -eq 7)

# STEP 8: Process Order - Deduct Stock
Write-Host "`n[8] Process Sales Order - Deduct Stock" -ForegroundColor Yellow
$processResp = Invoke-Api -Method PATCH -Path "/api/sales-orders/$SO_ID/process" -Token $TOKEN
Check-Result "SO status = COMPLETED" ($processResp.status -eq "COMPLETED")

$variantAfterProcess = (Invoke-Api -Method GET -Path "/api/products/$PRODUCT_ID" -Token $TOKEN).variants[0]
Check-Result "totalStock = 7 after processing" ($variantAfterProcess.totalStock -eq 7)
Check-Result "availableStock = 7 confirmed" ($variantAfterProcess.availableStock -eq 7)

$stockAfterProcess = Invoke-Api -Method GET -Path "/api/inventory/stock/$VARIANT_ID" -Token $TOKEN
Check-Result "StockLevel at warehouse = 7" ($stockAfterProcess[0].quantity -eq 7)

$transactions = Invoke-Api -Method GET -Path "/api/inventory/transactions/$VARIANT_ID" -Token $TOKEN
$outTx = $transactions | Where-Object { $_.transactionType -eq "OUT" }
Check-Result "Inventory transaction OUT recorded" ($outTx -ne $null)

# STEP 9: Create SO #2 then Cancel - Restore Stock
Write-Host "`n[9] Create SO then Cancel - Restore Stock" -ForegroundColor Yellow
$so2Resp = Invoke-Api -Method POST -Path "/api/sales-orders" -Token $TOKEN -Body @{
    customerId = $CUSTOMER_ID
    notes = "E2E Cancel Test"
    items = @(@{ variantId = $VARIANT_ID; storageLocationId = $LOC_ID; quantity = 2; unitPrice = 200000 })
}
$SO2_ID = $so2Resp.id
$variantAfterHold2 = (Invoke-Api -Method GET -Path "/api/products/$PRODUCT_ID" -Token $TOKEN).variants[0]
Check-Result "availableStock = 5 after holding 2 more" ($variantAfterHold2.availableStock -eq 5)

$cancelResp = Invoke-Api -Method PATCH -Path "/api/sales-orders/$SO2_ID/cancel" -Token $TOKEN
Check-Result "SO #2 status = CANCELED" ($cancelResp.status -eq "CANCELED")

$variantAfterCancel = (Invoke-Api -Method GET -Path "/api/products/$PRODUCT_ID" -Token $TOKEN).variants[0]
Check-Result "availableStock restored to 7 after cancel" ($variantAfterCancel.availableStock -eq 7)
Check-Result "totalStock still = 7 no change on cancel" ($variantAfterCancel.totalStock -eq 7)

# CONSISTENCY RULE: totalStock must ALWAYS equal the sum of all StockLevels
# (The transaction log may include data from previous test runs, so we validate
#  the live DB state rather than replaying transactions.)
$finalStockLevels = Invoke-Api -Method GET -Path "/api/inventory/stock/$VARIANT_ID" -Token $TOKEN
$sumStockLevels = ($finalStockLevels | Measure-Object -Property quantity -Sum).Sum
$finalVariant = (Invoke-Api -Method GET -Path "/api/products/$PRODUCT_ID" -Token $TOKEN).variants[0]

Check-Result "CONSISTENCY: totalStock equals sum of StockLevels" ($finalVariant.totalStock -eq $sumStockLevels)
Check-Result "CONSISTENCY: availableStock <= totalStock" ($finalVariant.availableStock -le $finalVariant.totalStock)
Check-Result "CONSISTENCY: availableStock is non-negative" ($finalVariant.availableStock -ge 0)
Check-Result "CONSISTENCY: StockLevel quantities non-negative" (($finalStockLevels | Where-Object { $_.quantity -lt 0 }).Count -eq 0)
Check-Result "CONSISTENCY: availableStock = 7 (as expected after cancel restored hold)" ($finalVariant.availableStock -eq 7)

# RESULT SUMMARY
Write-Host ""
Write-Host "======================================" -ForegroundColor Cyan
Write-Host " TEST SUMMARY" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host "  PASSED : $global:PASS" -ForegroundColor Green
if ($global:FAIL -gt 0) {
    Write-Host "  FAILED : $global:FAIL" -ForegroundColor Red
} else {
    Write-Host "  FAILED : $global:FAIL" -ForegroundColor Green
}
Write-Host ""
if ($global:FAIL -eq 0) {
    Write-Host " ALL TESTS PASSED - Backend is stable!" -ForegroundColor Green
} else {
    Write-Host " SOME TESTS FAILED - Review output above." -ForegroundColor Red
}
Write-Host ""
