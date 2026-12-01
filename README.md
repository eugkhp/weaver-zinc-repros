# weaver and Zinc reproductions

Two small sbt builds, each run by [`.github/workflows/repro.yml`](.github/workflows/repro.yml) against the released version and the version with the fix.

## weaver-linkage-hang: a suite that cannot be linked hangs the run

`tests` holds a suite that extends `parent.Marker`. It compiles against the `parent` project, but its forked test JVM runs without it, so loading the suite throws `NoClassDefFoundError`.

```
cd weaver-linkage-hang
sbt tests/test
```

- weaver 0.13.0 with cats-effect 3.7.1: cats-effect treats the `LinkageError` as fatal and shuts its runtime down, and `sbt tests/test` never ends.
- With [typelevel/weaver-test#388](https://github.com/typelevel/weaver-test/pull/388): the suite fails with "Could not load ...", and the run ends.

## zinc-absent-stamp: a missing product stamped absent is never recompiled

When Zinc cannot read a product it just compiled, it stamps it `absent`. `markAbsent` leaves that state directly: it records `Good$.class` as absent in the analysis and deletes it.

```
cd zinc-absent-stamp
sbt compile
sbt markAbsent
sed -i 's/def n = 1/def n = 2/' src/main/scala/Other.scala   # a change sbt 2 has not cached, so Zinc runs
sbt run
```

- sbt 2.1.0 (Zinc 2.1.0): Zinc recompiles only `Other.scala`, `Good$.class` stays missing, and `run` fails with `NoClassDefFoundError: Good$`.
- With [sbt/zinc#1909](https://github.com/sbt/zinc/pull/1909): `Good.scala` recompiles and `run` prints `Good is here, Other.n = 2`. The workflow applies the fix to Zinc 2.1.0, builds it, and puts that `zinc-core` jar into sbt 2.1.0's boot directory.
