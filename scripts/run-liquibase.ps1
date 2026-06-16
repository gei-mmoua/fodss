#!/usr/bin/env pwsh
param(
    [string]$Action = 'update'
)

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
Push-Location $scriptDir\..\
try {
    Write-Host "Running: liquibase --defaultsFile=fodss/liquibase.properties $Action"
    liquibase --defaultsFile=fodss/liquibase.properties $Action
} finally {
    Pop-Location
}
