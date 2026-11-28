// ItemsAdder's API moved to Maven Central as beer.devs:itemsadder-api; the old host
// (maven.devs.beer, dev.lone:api-itemsadder) no longer serves it, which broke every clean build.
// The Java package is still dev.lone.itemsadder.api: no source changes.
dependencies {
    compileOnly("beer.devs:itemsadder-api:4.0.17")
}
