# Java dependencies for NROHENDY

Ant/NetBeans uses the eight JAR names below. The matching user-provided binary files are included in the prepared NROHENDY 1.0.2 build package; they are not committed to this public repository until their redistribution terms are confirmed.

| JAR | Source | Role |
|---|---|---|
| `GirlkunNetwork.jar` | user-provided `lib.zip` | Girlkun transport/session/message APIs |
| `girlkundb-1.0.0.jar` | user-provided `lib.zip` | GirlkunDB, Hikari pool and bundled `com.mysql.jdbc.Driver` |
| `apache-commons-lang.jar` | user-provided `lib.zip` | Commons Lang compatibility |
| `json_simple-1.1.jar` | user-provided `lib.zip` | JSON.simple |
| `lombok.jar` | `gameplayopen.zip`, version 1.18.48 | Annotation processing; selected because the 1.18.24 JAR fails with JDK 21 javac |
| `okhttp-3.0.0.jar` | user-provided `lib.zip` | HTTP client |
| `okio-1.6.0.jar` | `gameplayopen.zip` | OkHttp I/O dependency |
| `rxjava-3.1.6.jar` | user-provided `lib.zip` | RxJava 3 API imported by source |

## SHA-256

```text
GirlkunNetwork.jar       90925c183ce5785694fd9b4ed2f81c3a152b6e537ccaf63a54f4c0bc028599dd
girlkundb-1.0.0.jar      4ddf1ae3d2996c9193a5d6819c025f10f421e8f3d16512dd75dd95b859befdf3
apache-commons-lang.jar  50f11b09f877c294d56f24463f47d28f929cf5044f648661c0f0cfbae9a2f49c
json_simple-1.1.jar      2b7fa80c32442bfa6fdd445a5d11406e265391324f4eb8c2d2a52161af76f681
lombok.jar (1.18.48)    85477a4655ebb2c074a9099cfb749be454449fee564d4282610df1b85f7c508b
okhttp-3.0.0.jar         8f25394193dffd55b11d70eede78086afef736174ccdf74a1e3f6f51b1a2e4aa
okio-1.6.0.jar           114bdc1f47338a68bcbc95abf2f5cdc72beeec91812f2fcd7b521c1937876266
rxjava-3.1.6.jar         34682bd3ec6f043c5defb589a2d18113ba3e2d2372dd401744f8e4815c1db638
```

Do not rename `legacy/Arriety_HENDY.jar` and pretend it is one of these dependencies. Confirm license and redistribution permission before publishing proprietary Girlkun libraries.

## MySQL config

The bundled GirlkunDB library reads only `data/config/girlkundb.properties`, using `girlkun.database.*` keys. It does not read the unrelated `db.*` sample keys from `server.properties`. Create the local secret-bearing config with `scripts/setup-db-config.ps1`; this file is ignored by Git.
