plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.3.0"
    id("org.jetbrains.intellij.platform") version "2.11.0"
}

group = providers.gradleProperty("pluginGroup").get()
version = providers.gradleProperty("pluginVersion").get()

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

val platformVersion = providers.gradleProperty("platformVersion").get()
val useUnifiedIntellijArtifact = run {
    val yearBased = Regex("""(\d{4})\.(\d+).*""").matchEntire(platformVersion)
    if (yearBased != null) {
        val year = yearBased.groupValues[1].toInt()
        val minor = yearBased.groupValues[2].toInt()
        year > 2025 || (year == 2025 && minor >= 3)
    } else {
        platformVersion.substringBefore('.').toIntOrNull()?.let { it >= 253 } ?: false
    }
}

dependencies {
    intellijPlatform {
        if (useUnifiedIntellijArtifact) {
            intellijIdea(platformVersion)
        } else {
            intellijIdeaCommunity(platformVersion)
        }
        bundledPlugin("com.intellij.java")
        bundledPlugin("org.jetbrains.kotlin")
        pluginVerifier()
        instrumentationTools()
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Plugin.Java)
    }

    // Reflection library for scanning @DrjRule annotations
    implementation("org.reflections:reflections:0.10.2")

    // YAML parsing for configuration files
    implementation("org.yaml:snakeyaml:2.2")

    testImplementation("junit:junit:4.13.2")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

sourceSets {
    test {
        kotlin.srcDir("test-scenarios")
    }
}

intellijPlatform {
    pluginConfiguration {
        name = providers.gradleProperty("pluginName")
        version = providers.gradleProperty("pluginVersion")
        
        ideaVersion {
            sinceBuild = "242"
            untilBuild = "261.*"
        }
    }
    
    signing {
        certificateChain = providers.environmentVariable("CERTIFICATE_CHAIN")
        privateKey = providers.environmentVariable("PRIVATE_KEY")
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }
    
    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
    }
    
    pluginVerification {
        ides {
            recommended()
            ide(org.jetbrains.intellij.platform.gradle.IntelliJPlatformType.IntellijIdeaCommunity, "2024.2.6")
            ide(org.jetbrains.intellij.platform.gradle.IntelliJPlatformType.IntellijIdeaCommunity, "2024.3")
            ide(org.jetbrains.intellij.platform.gradle.IntelliJPlatformType.IntellijIdeaCommunity, "2025.1")
        }
    }
}

intellijPlatformTesting {
    runIde {
        register("runIde-2024.3") {
            type = org.jetbrains.intellij.platform.gradle.IntelliJPlatformType.IntellijIdeaCommunity
            version = "2024.3"
            task {
                jvmArgs("-Djava.net.preferIPv4Stack=true")
                jvmArgs("-Djna.nosys=true")
            }
        }
        register("runIde-2025.1") {
            type = org.jetbrains.intellij.platform.gradle.IntelliJPlatformType.IntellijIdeaCommunity
            version = "2025.1"
            task {
                jvmArgs("-Djava.net.preferIPv4Stack=true")
                jvmArgs("-Djna.nosys=true")
            }
        }
    }
}

tasks {
    wrapper {
        gradleVersion = "8.13"
    }

    test {
        useJUnit()
    }

    register("validateInspectionDescriptors") {
        group = "verification"
        description = "Validates inspection descriptors against plugin.xml and message bundle keys."
        doLast {
            val pluginXml = file("src/main/resources/META-INF/plugin.xml")
            val bundleFile = file("src/main/resources/messages/InspectionBundle.properties")
            require(pluginXml.exists()) { "plugin.xml not found: ${pluginXml.path}" }
            require(bundleFile.exists()) { "Inspection bundle not found: ${bundleFile.path}" }

            val xml = javax.xml.parsers.DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(pluginXml)
            val localInspections = xml.getElementsByTagName("localInspection")
            val declaredByClass = mutableMapOf<String, Pair<String, String>>()
            for (i in 0 until localInspections.length) {
                val node = localInspections.item(i) as? org.w3c.dom.Element ?: continue
                declaredByClass[node.getAttribute("implementationClass")] =
                    node.getAttribute("shortName") to node.getAttribute("key")
            }

            val pattern = Regex(
                "@DrjRule\\([\\s\\S]*?id\\s*=\\s*\"(KT-[A-Z]+\\d+)\"[\\s\\S]*?\\)\\s*class\\s+(\\w+Inspection)"
            )
            val sourceRoot = file("src/main/kotlin/com/lenovo/drj/kotlin/inspections")
            val sourceFiles = fileTree(sourceRoot).matching { include("**/*.kt") }.files
            val expected = sourceFiles.flatMap { file ->
                pattern.findAll(file.readText()).map { match ->
                    val ruleId = match.groupValues[1]
                    val className = match.groupValues[2]
                    val fqcn = file.relativeTo(file("src/main/kotlin")).path
                        .removeSuffix(".kt")
                        .replace('/', '.')
                        .substringBeforeLast('.') + ".$className"
                    val idMatch = Regex("^KT-([A-Z]+)(\\d+)$").matchEntire(ruleId)
                        ?: error("Invalid rule id format: $ruleId")
                    val category = idMatch.groupValues[1].lowercase().replaceFirstChar { it.uppercase() }
                    val number = idMatch.groupValues[2]
                    val shortName = "Kt${category}$number"
                    val key = "inspection.${idMatch.groupValues[1].lowercase()}$number.name"
                    fqcn to (shortName to key)
                }.toList()
            }.toMap()

            val missing = expected.keys - declaredByClass.keys
            val unknown = declaredByClass.keys - expected.keys
            check(missing.isEmpty()) { "Missing localInspection declarations: ${missing.sorted().joinToString()}" }
            check(unknown.isEmpty()) { "Unknown localInspection declarations: ${unknown.sorted().joinToString()}" }

            expected.forEach { (clazz, expectedValues) ->
                val declared = declaredByClass[clazz] ?: error("Missing declaration for $clazz")
                check(declared.first == expectedValues.first) {
                    "shortName mismatch for $clazz: declared=${declared.first}, expected=${expectedValues.first}"
                }
                check(declared.second == expectedValues.second) {
                    "key mismatch for $clazz: declared=${declared.second}, expected=${expectedValues.second}"
                }
            }

            val bundleKeys = bundleFile.readLines()
                .asSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
                .map { it.substringBefore("=").trim() }
                .toSet()
            expected.values.forEach { (_, key) ->
                check(bundleKeys.contains(key)) { "Missing message key: $key" }
            }
            println("Descriptor contract validation passed for ${expected.size} inspections.")
        }
    }

    check {
        dependsOn("validateInspectionDescriptors")
    }

    runIde {
        // Fix for WSL2 Unix domain socket issue
        jvmArgs("-Djava.net.preferIPv4Stack=true")
        jvmArgs("-Djna.nosys=true")
    }

    buildSearchableOptions {
        // Disable for WSL2 compatibility
        enabled = false
    }
}
