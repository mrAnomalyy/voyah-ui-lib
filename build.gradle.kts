plugins {
    id("com.android.library") version "8.2.2"
    id("maven-publish")
}

android {
    namespace = "dev.anomalyy.voyahlibui"
    compileSdk = 34

    defaultConfig {
        minSdk = 28
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = "com.github.mrAnomalyy"
                artifactId = "voyah-ui-lib"
                version = "0.2.0"
            }
        }
    }
}
