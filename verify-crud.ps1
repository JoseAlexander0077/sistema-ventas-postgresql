param(
    [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"
$results = @()

function Run-Test {
    param([string]$Name, [scriptblock]$Action)
    try {
        $detail = & $Action
        $script:results += [PSCustomObject]@{ Prueba = $Name; Estado = "OK"; Detalle = $detail }
        Write-Host "[OK]   $Name -> $detail" -ForegroundColor Green
    } catch {
        $script:results += [PSCustomObject]@{ Prueba = $Name; Estado = "ERROR"; Detalle = $_.Exception.Message }
        Write-Host "[FAIL] $Name -> $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "=== Verificando CRUD Caso 2 via API Gateway ($BaseUrl) ===`n" -ForegroundColor Cyan

# 0. Health
Run-Test "Gateway Health" {
    $r = Invoke-RestMethod -Uri "$BaseUrl/actuator/health" -Method GET
    "status=$($r.status)"
}

# 1. Clientes
$clienteId = $null
Run-Test "Clientes - GET listar" {
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/clientes" -Method GET
    "count=$($r.Count)"
}
Run-Test "Clientes - GET por ID (1)" {
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/clientes/1" -Method GET
    "nombre=$($r.nombre)"
}
Run-Test "Clientes - POST crear" {
    $email = "prueba.$(Get-Random)@email.com"
    $body = @{ nombre = "Cliente Prueba"; email = $email; telefono = "999888777"; direccion = "Av. Prueba 123" } | ConvertTo-Json
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/clientes" -Method POST -ContentType "application/json" -Body $body
    $script:clienteId = $r.id
    "id=$($r.id)"
}
Run-Test "Clientes - PUT actualizar" {
    $body = @{ nombre = "Cliente Actualizado"; email = "upd.$(Get-Random)@email.com"; telefono = "999000111"; direccion = "Av. Actualizada 456" } | ConvertTo-Json
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/clientes/$clienteId" -Method PUT -ContentType "application/json" -Body $body
    "nombre=$($r.nombre)"
}
Run-Test "Clientes - DELETE eliminar" {
    Invoke-RestMethod -Uri "$BaseUrl/api/clientes/$clienteId" -Method DELETE | Out-Null
    "eliminado id=$clienteId"
}

# 2. Productos
$productoId = $null
Run-Test "Productos - GET listar" {
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/productos" -Method GET
    "count=$($r.Count)"
}
Run-Test "Productos - GET por ID (1)" {
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/productos/1" -Method GET
    "nombre=$($r.nombre)"
}
Run-Test "Productos - POST crear" {
    $body = @{ nombre = "SSD Prueba 1TB"; descripcion = "NVMe Gen4"; precio = 299.90; stock = 15 } | ConvertTo-Json
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/productos" -Method POST -ContentType "application/json" -Body $body
    $script:productoId = $r.id
    "id=$($r.id)"
}
Run-Test "Productos - PUT actualizar" {
    $body = @{ nombre = "SSD Prueba 2TB"; descripcion = "NVMe Gen4 Pro"; precio = 499.90; stock = 20 } | ConvertTo-Json
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/productos/$productoId" -Method PUT -ContentType "application/json" -Body $body
    "stock=$($r.stock)"
}
Run-Test "Productos - DELETE eliminar" {
    Invoke-RestMethod -Uri "$BaseUrl/api/productos/$productoId" -Method DELETE | Out-Null
    "eliminado id=$productoId"
}

# 3. Pedidos
$pedidoId = $null
Run-Test "Pedidos - GET listar" {
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/pedidos" -Method GET
    "count=$($r.Count)"
}
Run-Test "Pedidos - GET por cliente (1)" {
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/pedidos/cliente/1" -Method GET
    "count=$($r.Count)"
}
Run-Test "Pedidos - POST crear" {
    $body = @{ clienteId = 1; estado = "pendiente"; total = 350.00 } | ConvertTo-Json
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/pedidos" -Method POST -ContentType "application/json" -Body $body
    $script:pedidoId = $r.id
    "id=$($r.id)"
}
Run-Test "Pedidos - PUT actualizar" {
    $body = @{ clienteId = 1; estado = "procesando"; total = 420.50 } | ConvertTo-Json
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/pedidos/$pedidoId" -Method PUT -ContentType "application/json" -Body $body
    "estado=$($r.estado)"
}

# 4. Pedido Detalles (asociado al pedido de prueba)
$detalleId = $null
Run-Test "PedidoDetalles - GET listar" {
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/pedido-detalles" -Method GET
    "count=$($r.Count)"
}
Run-Test "PedidoDetalles - GET por pedido (1)" {
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/pedido-detalles/pedido/1" -Method GET
    "count=$($r.Count)"
}
Run-Test "PedidoDetalles - POST crear" {
    $body = @{ pedidoId = $pedidoId; productoId = 2; cantidad = 3; precioUnitario = 59.90 } | ConvertTo-Json
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/pedido-detalles" -Method POST -ContentType "application/json" -Body $body
    $script:detalleId = $r.id
    "id=$($r.id)"
}
Run-Test "PedidoDetalles - PUT actualizar" {
    $body = @{ pedidoId = $pedidoId; productoId = 2; cantidad = 5; precioUnitario = 59.90 } | ConvertTo-Json
    $r = Invoke-RestMethod -Uri "$BaseUrl/api/pedido-detalles/$detalleId" -Method PUT -ContentType "application/json" -Body $body
    "cantidad=$($r.cantidad)"
}
Run-Test "PedidoDetalles - DELETE eliminar" {
    Invoke-RestMethod -Uri "$BaseUrl/api/pedido-detalles/$detalleId" -Method DELETE | Out-Null
    "eliminado id=$detalleId"
}
Run-Test "Pedidos - DELETE eliminar" {
    Invoke-RestMethod -Uri "$BaseUrl/api/pedidos/$pedidoId" -Method DELETE | Out-Null
    "eliminado id=$pedidoId"
}

Write-Host "`n=== RESUMEN ===" -ForegroundColor Cyan
$results | Format-Table -AutoSize
