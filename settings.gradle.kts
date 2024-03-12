rootProject.name = "DevRoom Build Battle"

dependencyResolutionManagement {
	versionCatalogs {
		register("libs") {
			from(files("./libs.toml"))
		}
	}
}