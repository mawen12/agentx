# agentx
Java Agent for Java Application Performance Monitoring and Observability.

## Build

`clean` -> `package`

Then generate the jar in the `core/target/agentx-dep.jar`

## Usage

```vm
-javaagent:<path to agentx-dep.jar>
-Dagent.name=<xxx default is demo>
-Dagent.system=<xxx default is demo-system>
-Dagent.server.enabled=<xxx default is true>
-Dagent.server.port=<xxx default is 19090>
```

```vm
-javaagent:/home/mawen/Documents/github/mawen12/agentx/core/target/agentx-dep.jar
-Dagent.name=
-Dagent.system=
```