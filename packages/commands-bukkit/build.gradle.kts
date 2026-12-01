dependencies {
    compileOnly("org.spigotmc:spigot-api:1.21.8-R0.1-SNAPSHOT")
    compileOnly("net.milkbowl.vault:VaultUnlockedAPI:2.20")
    //compileOnly("dev.jorel:commandapi-bukkit-shade:10.1.2")
    implementation(project(":zenith-core"))
    implementation(project(":zenith-commands-common"))
    implementation(project(":zenith-additive"))
    implementation(project(":zenith-actions-common"))
    implementation(project(":zenith-actions-bukkit"))
    implementation(project(":zenith-integrations"))
    implementation(project(":zenith-items"))
}

extensions.extraProperties["moduleName"] = "zenith-commands-bukkit"