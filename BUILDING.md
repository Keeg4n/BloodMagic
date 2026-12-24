# Building this branch

`./gradlew build` with Java 8. The maven servers of the original build are gone, so the mods the integrations compile against are taken
from `libs/` (not in git). They are only needed to compile and are not packed.

- `libs/*.jar`: CodeChickenCore 1.0.7.47, CodeChickenLib 1.1.3.140, ForgeMultipart 1.2.0.345, NotEnoughItems 1.0.5.120,
  CraftTweaker 3.0.13, Chisel 2.9.6 (the usual 1.7.10 jars)
- `libs/guideapi/`: the contents of `src/main/java` of https://github.com/TeamAmeriFrance/Guide-API, branch 1.7.10

Do not take them from chickenbones.net, the address in the original build: in December 2026 it answered every request with the same small file, not with
