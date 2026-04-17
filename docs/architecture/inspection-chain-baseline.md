# Inspection Trigger Chain Baseline

This baseline captures the contract that must hold for inspections to show diagnostics in editor files.

## Root Cause Summary

The plugin had multiple metadata sources for one inspection:

- Rule annotation metadata (`@DrjRule`)
- Runtime metadata derived in `AbstractDrjInspection`
- Static registration metadata in `plugin.xml`
- Localized keys in `InspectionBundle.properties`

The former `AbstractDrjInspection#getDisplayName()` used
`inspection.${getShortName().lowercase()}.name`, while bundle keys are in the
`inspection.sec001.name` style. This mismatch made inspection metadata brittle
and caused unstable display/trigger behavior after deployment.

## Contract Matrix

For each rule, all columns must match:

- `ruleId` (example: `KT-SEC001`)
- `shortName` (example: `KtSec001`)
- `displayNameKey` (example: `inspection.sec001.name`)
- `descriptionKey` (example: `inspection.sec001.description`)
- `implementationClass` (fully qualified class)
- `level` in `plugin.xml` derived from rule severity

## Enforcement

The following gates now enforce the contract:

1. `RuleNaming` as canonical naming source.
2. `RuleDescriptor` as canonical runtime descriptor.
3. `validateInspectionDescriptors` Gradle verification task.
4. Contract tests under `src/test/kotlin/com/lenovo/drj/kotlin/framework/`.
