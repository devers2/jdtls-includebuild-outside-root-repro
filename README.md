# jdtls: an included build outside the opened folder is deleted on the next start

Minimal reproduction for an eclipse.jdt.ls issue.

- `outside/`: open `outside/app`. Its `settings.gradle.kts` has `includeBuild("../lib")`, a sibling folder outside the opened folder, and `app` uses `demo.lib.Greeter`.
- `inside/`: the same, with `lib` inside the opened folder (`includeBuild("lib")`), as a control.

`gradle compileJava` succeeds in both `outside/app` and `inside/app`.

## Result

`scripts/check.py` starts jdtls without an editor, imports the folder, waits for `ServiceReady`, prints the error diagnostics and the projects in the workspace, then shuts jdtls down normally (`shutdown`, `exit`). Running it again with the same workspace data folder is a normal restart.

| Opened folder | First start | Second start (same workspace) |
|---|---|---|
| `inside/app` | projects `app`, `lib`; no errors | projects `app`, `lib`; no errors |
| `outside/app` | projects `app`, `lib`; no errors | project `app` only; `[964] Project 'app' is missing required Java project: 'lib'` and `The project cannot be built until build path errors are resolved` |

Checked with jdtls 1.63.0 and 1.64.0 (202612071418), Gradle 9.9.4, JDK 25 running jdtls, Java 17 toolchain, Linux.

## Steps

```sh
python3 scripts/check.py <jdtls install dir> outside/app /tmp/ws-outside   # first start: errors=0
python3 scripts/check.py <jdtls install dir> outside/app /tmp/ws-outside   # second start: errors=2, lib is gone
```

In Neovim the errors go away after a Gradle synchronization (for example after editing a build file, or `java/projectConfigurationsUpdate`), and come back on the next start.
