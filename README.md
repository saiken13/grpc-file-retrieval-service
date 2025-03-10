[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/CXq7v7Or)
## CSC 435 Programming Assignment 5 (Winter 2025)
**Jarvis College of Computing and Digital Media - DePaul University**

**Student**: Kapil Anil Hingu (khingu1@depaul.edu)  
**Solution programming language**: Java

### Requirements

If you are implementing your solution in Java you will need to have Java 21.x and Maven 3.8.x installed on your systems. On Ubuntu 24.04 LTS you can install Java and Maven using the following commands:

```
sudo apt install openjdk-21-jdk maven
```

### Setup

There are 3 datasets (dataset1_client_server, dataset2_client_server, dataset3_client_server) that you need to use to evaluate the indexing performance of your solution.
Before you can evaluate your solution you need to download the datasets. You can download the datasets from the following link:

https://depauledu-my.sharepoint.com/:f:/g/personal/aorhean_depaul_edu/Ej4obLnAKMdFh1Hidzd1t1oBHY7IvgqXoLdKRg-buoiisw?e=SWLALa

After you finished downloading the datasets copy them to the dataset directory (create the directory if it does not exist).
Here is an example on how you can copy Dataset1 to the remote machine and how to unzip the dataset:

```
remote-computer$ mkdir datasets
local-computer$ scp dataset1_client_server.zip cc@<remote-ip>:<path-to-repo>/datasets/.
remote-computer$ cd <path-to-repo>/datasets
remote-computer$ unzip dataset1_client_server.zip
```

### Java solution
#### How to build/compile

To build the Java solution use the following commands:
```
cd app-java
mvn compile
mvn package
```

#### How to run application

To run the Java server (after you build the project) use the following command:
```
java -cp target/app-java-1.0-SNAPSHOT.jar csc435.app.FileRetrievalServer <port>
> <quit>
```

To run the Java client (after you build the project) use the following command:
```
java -cp target/app-java-1.0-SNAPSHOT.jar csc435.app.FileRetrievalClient
> <connect | get_info | index | search | quit>
```

To run the Java benchmark (after you build the project) use the following command:
```
java -cp target/app-java-1.0-SNAPSHOT.jar csc435.app.FileRetrievalBenchmark <server IP> <server port> <number of clients> [<dataset path>]
```

#### Example (2 clients and 1 server)

**Step 1:** start the server:

Server
```
java -cp target/app-java-1.0-SNAPSHOT.jar csc435.app.FileRetrievalServer 12345
>
```

**Step 2:** start the clients and connect them to the server:

Client 1
```
java -cp target/app-java-1.0-SNAPSHOT.jar csc435.app.FileRetrievalClient
> connect 127.0.0.1 12345
Connection successful!
> get_info
Client ID: 1
```

Client 2
```
java -cp target/app-java-1.0-SNAPSHOT.jar csc435.app.FileRetrievalClient
> connect 127.0.0.1 12345
Connection successful!
> get_info
Client ID: 2
```

**Step 3:** index files from the clients:

Client 1
```
> index ../datasets/dataset1_client_server/2_clients/client_1
Completed indexing 68383239 bytes of data
Completed indexing in 2.974 seconds
```

Client 2
```
> index ../datasets/dataset1_client_server/2_clients/client_2
Completed indexing 65864138 bytes of data
Completed indexing in 2.386 seconds
```

**Step 4:** search files from the clients:

Client 1
```
> search the
Search completed in 0.4 seconds
Search results (top 10 out of 0):
> search child-like
Search completed in 2.8 seconds
Search results (top 10 out of 15):
* Client 2:folder7/Document10926.txt:4
* Client 1:folder3/Document10379.txt:3
* Client 2:folder6/Document10866.txt:2
* Client 2:folder8/Document1108.txt:1
* Client 2:folder7/folderD/Document11050.txt:1
* Client 2:folder6/Document10848.txt:1
* Client 2:folder6/Document1082.txt:1
* Client 1:folder4/Document10681.txt:1
* Client 1:folder4/Document10669.txt:1
* Client 1:folder3/Document10387.txt:1
```

Client 2
```
> search distortion AND adaptation
Search completed in 3.27 seconds
Search results (top 10 out of 4):
* Client 2:folder7/folderC/Document10998.txt:6
* Client 1:folder4/Document10516.txt:3
* Client 2:folder8/Document11159.txt:2
* Client 2:folder8/Document11157.txt:2
```

**Step 5:** close and disconnect the clients:

Client 1
```
> quit
```

Client 2
```
> quit
```

**Step 6:** close the server:

Server
```
> quit
```

#### Example (benchmark with 2 clients and 1 server)

**Step 1:** start the server:

Server
```
java -cp target/app-java-1.0-SNAPSHOT.jar csc435.app.FileRetrievalServer 12345
>
```

**Step 2:** start the benchmark:

Benchmark
```
java -cp target/app-java-1.0-SNAPSHOT.jar csc435.app.FileRetrievalBenchmark 127.0.0.1 12345 2 ../datasets/dataset1_client_server/2_clients/client_1 ../datasets/dataset1_client_server/2_clients/client_2
Completed indexing 134247377 bytes of data
Completed indexing in 6.015 seconds
Searching the
Search completed in 0.4 seconds
Search results (top 10 out of 0):
Searching child-like
Search completed in 2.8 seconds
Search results (top 10 out of 15):
* Client 2:folder7/Document10926.txt:4
* Client 1:folder3/Document10379.txt:3
* Client 2:folder6/Document10866.txt:2
* Client 2:folder8/Document1108.txt:1
* Client 2:folder7/folderD/Document11050.txt:1
* Client 2:folder6/Document10848.txt:1
* Client 2:folder6/Document1082.txt:1
* Client 1:folder4/Document10681.txt:1
* Client 1:folder4/Document10669.txt:1
* Client 1:folder3/Document10387.txt:1
Searching distortion AND adaptation
Search completed in 3.27 seconds
Search results (top 10 out of 4):
* Client 2:folder7/folderC/Document10998.txt:6
* Client 1:folder4/Document10516.txt:3
* Client 2:folder8/Document11159.txt:2
* Client 2:folder8/Document11157.txt:2
```

**Step 3:** close the server:

Server
```
> quit
```
```
TREE :
├── dependency-reduced-pom.xml
├── pom.xml
├── src
│   └── main
│       ├── java
│       │   └── csc435
│       │       └── app
│       │           ├── ClientAppInterface.java
│       │           ├── ClientProcessingEngine.java
│       │           ├── FileRetrievalBenchmark.java
│       │           ├── FileRetrievalClient.java
│       │           ├── FileRetrievalEngineService.java
│       │           ├── FileRetrievalServer.java
│       │           ├── IndexStore.java
│       │           ├── RPCServerWorker.java
│       │           ├── ServerAppInterface.java
│       │           └── ServerProcessingEngine.java
│       └── proto
│           └── csc435
│               └── app
│                   └── file_retrieval_engine.proto
└── target
    ├── app-java-1.0-SNAPSHOT.jar
    ├── classes
    │   └── csc435
    │       └── app
    │           ├── ClientAppInterface.class
    │           ├── ClientProcessingEngine$DocPathFreqPair.class
    │           ├── ClientProcessingEngine$IndexResult.class
    │           ├── ClientProcessingEngine$SearchResult.class
    │           ├── ClientProcessingEngine.class
    │           ├── FileRetrievalBenchmark$BenchmarkWorker.class
    │           ├── FileRetrievalBenchmark.class
    │           ├── FileRetrievalClient.class
    │           ├── FileRetrievalEngineGrpc$1.class
    │           ├── FileRetrievalEngineGrpc$2.class
    │           ├── FileRetrievalEngineGrpc$3.class
    │           ├── FileRetrievalEngineGrpc$AsyncService.class
    │           ├── FileRetrievalEngineGrpc$FileRetrievalEngineBaseDescriptorSupplier.class
    │           ├── FileRetrievalEngineGrpc$FileRetrievalEngineBlockingStub.class
    │           ├── FileRetrievalEngineGrpc$FileRetrievalEngineFileDescriptorSupplier.class
    │           ├── FileRetrievalEngineGrpc$FileRetrievalEngineFutureStub.class
    │           ├── FileRetrievalEngineGrpc$FileRetrievalEngineImplBase.class
    │           ├── FileRetrievalEngineGrpc$FileRetrievalEngineMethodDescriptorSupplier.class
    │           ├── FileRetrievalEngineGrpc$FileRetrievalEngineStub.class
    │           ├── FileRetrievalEngineGrpc$MethodHandlers.class
    │           ├── FileRetrievalEngineGrpc.class
    │           ├── file_retrieval_engine.proto
    │           ├── FileRetrievalEngineProto.class
    │           ├── FileRetrievalEngineService.class
    │           ├── FileRetrievalServer.class
    │           ├── IndexRep$1.class
    │           ├── IndexRep$Builder.class
    │           ├── IndexRep.class
    │           ├── IndexRepOrBuilder.class
    │           ├── IndexReq$1.class
    │           ├── IndexReq$Builder.class
    │           ├── IndexReq$WordFrequenciesDefaultEntryHolder.class
    │           ├── IndexReq.class
    │           ├── IndexReqOrBuilder.class
    │           ├── IndexStore$DocFreqPair.class
    │           ├── IndexStore.class
    │           ├── RegisterRep$1.class
    │           ├── RegisterRep$Builder.class
    │           ├── RegisterRep.class
    │           ├── RegisterRepOrBuilder.class
    │           ├── RPCServerWorker.class
    │           ├── SearchRep$1.class
    │           ├── SearchRep$Builder.class
    │           ├── SearchRep$SearchResultsDefaultEntryHolder.class
    │           ├── SearchRep.class
    │           ├── SearchRepOrBuilder.class
    │           ├── SearchReq$1.class
    │           ├── SearchReq$Builder.class
    │           ├── SearchReq.class
    │           ├── SearchReqOrBuilder.class
    │           ├── ServerAppInterface.class
    │           └── ServerProcessingEngine.class
    ├── generated-sources
    │   ├── annotations
    │   └── protobuf
    │       ├── grpc-java
    │       │   └── csc435
    │       │       └── app
    │       │           └── FileRetrievalEngineGrpc.java
    │       └── java
    │           └── csc435
    │               └── app
    │                   ├── FileRetrievalEngineProto.java
    │                   ├── IndexRep.java
    │                   ├── IndexRepOrBuilder.java
    │                   ├── IndexReq.java
    │                   ├── IndexReqOrBuilder.java
    │                   ├── RegisterRep.java
    │                   ├── RegisterRepOrBuilder.java
    │                   ├── SearchRep.java
    │                   ├── SearchRepOrBuilder.java
    │                   ├── SearchReq.java
    │                   └── SearchReqOrBuilder.java
    ├── maven-archiver
    │   └── pom.properties
    ├── maven-status
    │   └── maven-compiler-plugin
    │       └── compile
    │           └── default-compile
    │               ├── createdFiles.lst
    │               └── inputFiles.lst
    ├── original-app-java-1.0-SNAPSHOT.jar
    ├── protoc-dependencies
    │   ├── 127b0565c79cfdf5b6658ae884abc3fa
    │   │   └── grpc
    │   │       ├── binlog
    │   │       │   └── v1
    │   │       │       └── binarylog.proto
    │   │       ├── channelz
    │   │       │   └── v1
    │   │       │       └── channelz.proto
    │   │       ├── health
    │   │       │   └── v1
    │   │       │       └── health.proto
    │   │       └── reflection
    │   │           └── v1alpha
    │   │               └── reflection.proto
    │   ├── 6446c24c8746e0d4bd72a6130a0af0fa
    │   │   └── google
    │   │       ├── api
    │   │       │   ├── annotations.proto
    │   │       │   ├── auth.proto
    │   │       │   ├── backend.proto
    │   │       │   ├── billing.proto
    │   │       │   ├── client.proto
    │   │       │   ├── config_change.proto
    │   │       │   ├── consumer.proto
    │   │       │   ├── context.proto
    │   │       │   ├── control.proto
    │   │       │   ├── distribution.proto
    │   │       │   ├── documentation.proto
    │   │       │   ├── endpoint.proto
    │   │       │   ├── error_reason.proto
    │   │       │   ├── field_behavior.proto
    │   │       │   ├── field_info.proto
    │   │       │   ├── httpbody.proto
    │   │       │   ├── http.proto
    │   │       │   ├── label.proto
    │   │       │   ├── launch_stage.proto
    │   │       │   ├── logging.proto
    │   │       │   ├── log.proto
    │   │       │   ├── metric.proto
    │   │       │   ├── monitored_resource.proto
    │   │       │   ├── monitoring.proto
    │   │       │   ├── policy.proto
    │   │       │   ├── quota.proto
    │   │       │   ├── resource.proto
    │   │       │   ├── routing.proto
    │   │       │   ├── service.proto
    │   │       │   ├── source_info.proto
    │   │       │   ├── system_parameter.proto
    │   │       │   ├── usage.proto
    │   │       │   └── visibility.proto
    │   │       ├── cloud
    │   │       │   ├── audit
    │   │       │   │   └── audit_log.proto
    │   │       │   ├── extended_operations.proto
    │   │       │   └── location
    │   │       │       └── locations.proto
    │   │       ├── geo
    │   │       │   └── type
    │   │       │       └── viewport.proto
    │   │       ├── logging
    │   │       │   └── type
    │   │       │       ├── http_request.proto
    │   │       │       └── log_severity.proto
    │   │       ├── longrunning
    │   │       │   └── operations.proto
    │   │       ├── rpc
    │   │       │   ├── code.proto
    │   │       │   ├── context
    │   │       │   │   ├── attribute_context.proto
    │   │       │   │   └── audit_context.proto
    │   │       │   ├── error_details.proto
    │   │       │   └── status.proto
    │   │       └── type
    │   │           ├── calendar_period.proto
    │   │           ├── color.proto
    │   │           ├── date.proto
    │   │           ├── datetime.proto
    │   │           ├── dayofweek.proto
    │   │           ├── decimal.proto
    │   │           ├── expr.proto
    │   │           ├── fraction.proto
    │   │           ├── interval.proto
    │   │           ├── latlng.proto
    │   │           ├── localized_text.proto
    │   │           ├── money.proto
    │   │           ├── month.proto
    │   │           ├── phone_number.proto
    │   │           ├── postal_address.proto
    │   │           ├── quaternion.proto
    │   │           └── timeofday.proto
    │   └── de96346073cc048f2c8017605bbfe10e
    │       └── google
    │           └── protobuf
    │               ├── any.proto
    │               ├── api.proto
    │               ├── descriptor.proto
    │               ├── duration.proto
    │               ├── empty.proto
    │               ├── field_mask.proto
    │               ├── source_context.proto
    │               ├── struct.proto
    │               ├── timestamp.proto
    │               ├── type.proto
    │               └── wrappers.proto
    └── protoc-plugins
        ├── protoc-3.25.1-linux-aarch_64.exe
        └── protoc-gen-grpc-java-1.62.2-linux-aarch_64.exe
```

Dataset can be found here : /home/khingu1/Datasetss
