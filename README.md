### Deadlock when using Dispatchers.IO with Netty engine in long running request
https://youtrack.jetbrains.com/issue/KTOR-8801/Deadlock-when-using-Dispatchers.IO-with-Netty-engine-in-long-running-request

I have a long-running request which is wrapped in `runBlocking(Dispatchers.IO)`:

```kotlin
fun Application.configureRouting() {
    routing {
        post("/") {
            call.respondText("Hello World!")
        }
        post("/long-endpoint") {
            runBlocking(Dispatchers.IO) {
                while (true) {
                    println("Running long endpoint ${Instant.now()}")
                    delay(1000)
                }
            }
        }
    }
}
```

When I request `/long-enpoint` and let it run, then I start hitting `/` - at some point it hangs. I realized that it depends on the number of CPUs available. When I run it with `-XX:ActiveProcessorCount=2`, every second request hangs.

If I switch the application engine to Jetty or CIO, the problem is not reproducible – it seems just Netty is affected.



# How to reproduce

1. I prepared a minimal example at <https://github.com/svilen-ivanov/ktor-netty-bug>
2. Run the project with `./gradlew run` . It is configured to set `-XX:ActiveProcessorCount=2`
3. Execute `curl -X POST http://localhost:8080/long-endpoint`  (or use provided `test.http` in IDEA)
4. Execute `curl -X POST http://localhost:8080/` -\> works fine
5. Execute again `curl -X POST http://localhost:8080/` -\> **hangs**

I was able to reproduce this with Ktor 2.3.x and Kotlin 1.9.25 as well.


# ktor-netty-bug

This project was created using the [Ktor Project Generator](https://start.ktor.io).

Here are some useful links to get you started:

- [Ktor Documentation](https://ktor.io/docs/home.html)
- [Ktor GitHub page](https://github.com/ktorio/ktor)
- The [Ktor Slack chat](https://app.slack.com/client/T09229ZC6/C0A974TJ9). You'll need
  to [request an invite](https://surveys.jetbrains.com/s3/kotlin-slack-sign-up) to join.

## Features

Here's a list of features included in this project:

| Name                                               | Description                                                 |
| ----------------------------------------------------|------------------------------------------------------------- |
| [Routing](https://start.ktor.io/p/routing-default) | Allows to define structured routes and associated handlers. |

## Building & Running

To build or run the project, use one of the following tasks:

| Task                          | Description                                                          |
| -------------------------------|---------------------------------------------------------------------- |
| `./gradlew test`              | Run the tests                                                        |
| `./gradlew build`             | Build everything                                                     |
| `buildFatJar`                 | Build an executable JAR of the server with all dependencies included |
| `buildImage`                  | Build the docker image to use with the fat JAR                       |
| `publishImageToLocalRegistry` | Publish the docker image locally                                     |
| `run`                         | Run the server                                                       |
| `runDocker`                   | Run using the local docker image                                     |

If the server starts successfully, you'll see the following output:

```
2024-12-04 14:32:45.584 [main] INFO  Application - Application started in 0.303 seconds.
2024-12-04 14:32:45.682 [main] INFO  Application - Responding at http://0.0.0.0:8080
```

