rootProject.name = "gateway-server-2.0"

//pluginManagement {
//    repositories {
//        gradlePluginPortal()
//
//        // Резервный репозиторий для плагинов
//        maven {
//            name = "fallback-local-nexus-plugin"
//            url = uri("http://172.17.1.117:8081/repository/gradle-plugins-proxy/")
//            isAllowInsecureProtocol = true
//        }
//    }
//}
//
//
//dependencyResolutionManagement {
//    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
//    repositories {
//        maven {
//            name = "aston-maven-nexus"
//            url = uri("https://nexus.astondevs.ru/repository/maven-central-proxy/")
//            isAllowInsecureProtocol = true
//            credentials {
//                username = System.getenv("Nexus_user") ?: ""
//                password = System.getenv("Nexus_pass") ?: ""
//            }
//        }
//
//        // Резервный репозиторий
//        maven {
//            name = "fallback-local-nexus"
//            url = uri("http://172.17.1.117:8081/repository/maven-central-proxy/")
//            isAllowInsecureProtocol = true
//        }
//    }
//}
