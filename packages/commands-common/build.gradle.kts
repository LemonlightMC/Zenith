dependencies {
    compileOnly("org.spigotmc:spigot-api:1.21.8-R0.1-SNAPSHOT")
    compileOnly("org.spongepowered:configurate-yaml:4.2.0")
    //compileOnly("dev.jorel:commandapi-bukkit-shade:10.1.2")
    implementation(project(":zenith-core"))
    implementation(project(":zenith-additive"))
    implementation(project(":zenith-actions-common"))
    implementation(project(":zenith-actions-bukkit"))
}

extensions.extraProperties["moduleName"] = "zenith-commands-common"