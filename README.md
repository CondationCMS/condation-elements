# CondationElements

Reusable elements for condation software products

## Maven modules

Cache, Events, Hooks, and Injector each have an `elements-<component>-api` JAR
and an `elements-<component>-impl` JAR. Use the `-api` artifact for the public
contract or the `-impl` artifact for the default implementation. Each
implementation brings in its API as a transitive dependency.

The original `elements-cache`, `elements-events`, `elements-hooks`, and
`elements-injector` artifacts are now parent POMs. Replace an existing JAR
dependency with the corresponding `-impl` artifact to keep using its
implementation. The `com.condation.elements:elements-bom` BOM manages all eight
JAR versions.
