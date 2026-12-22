import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import java.io.DataInputStream
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

plugins {
    kotlin("jvm") version "2.4.0"
    id("org.jetbrains.intellij.platform") version "2.18.1"
}

group = "com.wayen.code2prompt"
version = providers.gradleProperty("pluginVersion").get()
val minimumBuild = "232"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    testImplementation(kotlin("test"))

    intellijPlatform {
        local(providers.gradleProperty("platformPath"))
        bundledPlugin("com.intellij.java")
    }
}

kotlin {
    // 固定工具链，避免编译目标随本机 Android Studio 升级。
    jvmToolchain(17)
}

intellijPlatform {
    pluginConfiguration {
        id = "com.wayen.code2prompt"
        name = "Code2Prompt: Copy Code Context"
        version = providers.gradleProperty("pluginVersion")

        description = "Copies the selected code together with its file, line numbers, and symbol context."
        changeNotes = "<ul><li>修复 0.1.13 在使用 Java 17 或 21 的 IDE 中无法加载复制操作的问题。</li><li>最低支持 Android Studio Iguana 2023.2.1 和 IntelliJ IDEA 2023.2。</li></ul>"

        ideaVersion {
            sinceBuild = minimumBuild
        }

        vendor {
            name = "Wayne"
        }
    }

    // 签名材料保留在已忽略的本地目录；密码仅从环境变量读取。
    signing {
        certificateChainFile = layout.projectDirectory.file("release-secrets/chain.crt")
        privateKeyFile = layout.projectDirectory.file("release-secrets/private.pem")
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }

    pluginVerification {
        ides {
            select {
                types.set(listOf(IntelliJPlatformType.AndroidStudio, IntelliJPlatformType.IntellijIdeaCommunity))
                sinceBuild.set(minimumBuild)
                untilBuild.set("$minimumBuild.*")
            }
        }
    }
}

tasks {
    val pluginZip = named<Zip>("buildPlugin").flatMap { it.archiveFile }
    val verifyPluginBytecode by registering {
        group = "verification"
        inputs.file(pluginZip)
        doLast {
            var pluginClasses = 0
            ZipFile(pluginZip.get().asFile).use { zip ->
                for (jar in zip.entries().asSequence().filter { it.name.endsWith(".jar") }) {
                    ZipInputStream(zip.getInputStream(jar).buffered()).use { entries ->
                        val header = DataInputStream(entries)
                        while (true) {
                            val name = entries.nextEntry?.name ?: break
                            if (!name.endsWith(".class")) continue
                            // 多版本 JAR 可为更高版本的 JVM 单独提供实现。
                            if (name.startsWith("META-INF/versions/") && name.split('/')[2].toInt() > 17) continue
                            check(header.readInt() == 0xCAFEBABE.toInt()) { "无效的 class 文件 $name" }
                            header.readUnsignedShort() // minor
                            val major = header.readUnsignedShort()
                            check(major <= 61) { "${jar.name}!/$name 字节码版本为 $major，超过 Java 17 上限 61" }
                            if (name.startsWith("com/wayen/code2prompt/")) pluginClasses++
                        }
                    }
                }
            }
            check(pluginClasses > 0) { "安装包中未找到 Code2Prompt 类" }
        }
    }

    named("buildPlugin") {
        finalizedBy(verifyPluginBytecode)
    }

    named("signPlugin") {
        dependsOn(verifyPluginBytecode)
    }

    test {
        useJUnitPlatform()
    }

    named("verifyPluginSignature") {
        dependsOn(named("signPlugin"))
    }
}
