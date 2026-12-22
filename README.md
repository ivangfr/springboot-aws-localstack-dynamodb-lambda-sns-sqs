# springboot-aws-localstack-dynamodb-lambda-sns-sqs

[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-ivan.franchin-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/ivan.franchin)

In this project, we will use [`LocalStack`](https://localstack.cloud/) to locally simulate some services provided by [`AWS Cloud`](https://aws.amazon.com/) such as: [`DynamoDB`](https://aws.amazon.com/dynamodb/), [`Lambda`](https://aws.amazon.com/lambda/), [`SNS`](https://aws.amazon.com/sns/) and [`SQS`](https://aws.amazon.com/sqs/). Additionally, to simplify the use of AWS managed services, we will use [`Spring Cloud AWS`](https://spring.io/projects/spring-cloud-aws).

> **Note**: Also, take a look at the [`springboot-aws-localstack-opensearch-s3-secretsmanager`](https://github.com/ivangfr/springboot-aws-localstack-opensearch-s3-secretsmanager) repository. There, we have implemented two Spring Boot applications for indexing and searching movies. We have also used LocalStack to simulate AWS Cloud services locally, such as [`OpenSearch`](https://aws.amazon.com/opensearch-service/), [`S3`](https://aws.amazon.com/s3/), and [`Secrets Manager`](https://aws.amazon.com/secrets-manager/).

## Proof-of-Concepts & Articles

On [ivangfr.github.io](https://ivangfr.github.io), I have compiled my Proof-of-Concepts (PoCs) and articles. You can easily search for the technology you are interested in by using the filter. Who knows, perhaps I have already implemented a PoC or written an article about what you are looking for.

## Additional Readings

- \[**Medium**\] [**Spring Boot apps to trigger and consume DynamoDB News table updates using AWS Lambda, SNS and SQS**](https://medium.com/@ivangfr/spring-boot-apps-to-trigger-and-consume-dynamodb-news-table-updates-using-aws-lambda-sns-and-sqs-957570cf9a3a)
- \[**Medium**\] [**Spring Boot Apps for Movie Indexing/Search with AWS OpenSearch, S3 and Secrets Manager**](https://medium.com/@ivangfr/spring-boot-apps-for-movie-indexing-search-with-aws-opensearch-s3-and-secrets-manager-a95ad0697e51)
- \[**Medium**\] [**Implementing a Spring Boot App using AWS DynamoDB as database**](https://medium.com/@ivangfr/implementing-a-spring-boot-app-using-aws-dynamodb-as-database-5dbf8b7fc924)
- \[**Medium**\] [**Implementing a Spring Boot App that uses AWS Secrets Manager to store its MongoDB credentials**](https://medium.com/@ivangfr/implementing-a-spring-boot-app-that-uses-aws-secrets-manager-to-store-its-mongodb-credentials-f805a4c74d9a)
- \[**Medium**\] [**Implementing a Serverless AWS Lambda with Spring Cloud Function & AWS Adapter**](https://medium.com/@ivangfr/implementing-a-serverless-aws-lambda-with-spring-cloud-function-aws-adapter-05fd6d48ba45)
- \[**Medium**\] [**Using AWS SNS and SQS to stream Alerts from a Spring Boot producer to consumers**](https://medium.com/@ivangfr/using-aws-sns-and-sqs-to-stream-alerts-from-a-spring-boot-producer-to-consumers-0b0a974e40fc)

## Project Overview

![project-overview](documentation/project-overview.png)

## Applications

- ### news-producer

  [`Spring Boot`](https://docs.spring.io/spring-boot/index.html) Java Web application that exposes a REST API to manage news. It uses DynamoDB as a database.

  It has the following endpoints:
  ```text
     GET /api/news
     GET /api/news/{id}
    POST /api/news {"title": "..."}
    POST /api/news/randomly
  DELETE /api/news/{id}
  ```

- ### dynamodb-lambda-function

  [`Spring Cloud Function`](https://spring.io/projects/spring-cloud-function) application that uses [`AWS Adapter`](https://docs.spring.io/spring-cloud-function/reference/adapters/aws-intro.html) to convert it into a form that can run in `AWS Lambda`.

  `dynamodb-lambda-function` listens to events emitted by an event-source created to monitor changes in `DynamoDB` news table. Once it receives an event, it processes it and publishes a news event to an `SNS` topic. Later, `SNS` publishes the news event to an `SQS` queue.

- ### news-consumer

  `Spring Boot` Java Web application that polls the news events that are queued in an `SQS` queue.

## Prerequisites

- [`Java 25`](https://www.oracle.com/java/technologies/downloads/#java25) or higher.
- A containerization tool (e.g., [`Docker`](https://www.docker.com), [`Podman`](https://podman.io), etc.)

## Package dynamodb-lambda-function jar

- In a terminal, make sure you are inside the `springboot-aws-localstack-dynamodb-lambda-sns-sqs` root folder:

- Run the following script:
  ```bash
  ./package-dynamodb-lambda-function-jar.sh
  ```
  When `Maven` packaging finishes, the jar file generated in the `dynamodb-lambda-function/target` folder is copied to the `dynamodb-lambda-function/shared` folder.

## Start and Initialize LocalStack

- In a terminal, make sure you are inside the `springboot-aws-localstack-dynamodb-lambda-sns-sqs` root folder:

- Start `LocalStack` Docker container:
  ```bash
  DEBUG=1 docker compose up -d
  ```

- \[Optional\] Debug logs are enabled so that we gain more insight into what is happening. To monitor `localstack` Docker container logs, run the command below:
  ```bash
  docker logs localstack
  ```

- Initialize `LocalStack` by running the following script:
  ```bash
  ./init-localstack.sh
  ```
  The script will:
  - create `news-topic` in `SNS`;
  - create `news-consumer-queue` in `SQS`;
  - subscribe `news-consumer-queue` to `news-topic`;
  - create the `news` table in `DynamoDB`;
  - create the `ProcessDynamoDBEvent` Lambda function;
  - create an `event-source-mapping` to connect `DynamoDB` to the `ProcessDynamoDBEvent` Lambda function.

## Running applications with Maven

- **news-producer**

  In a terminal, inside the `springboot-aws-localstack-dynamodb-lambda-sns-sqs` root folder, run the following command:
  ```bash
  export AWS_REGION=eu-west-1 && export AWS_ACCESS_KEY_ID=key && export AWS_SECRET_ACCESS_KEY=secret && \
    ./mvnw clean spring-boot:run --projects news-producer
  ```

- **news-consumer**

  In another terminal, inside the `springboot-aws-localstack-dynamodb-lambda-sns-sqs` root folder, run the command below:
  ```bash
  export AWS_REGION=eu-west-1 && export AWS_ACCESS_KEY_ID=key && export AWS_SECRET_ACCESS_KEY=secret && \
    ./mvnw clean spring-boot:run --projects news-consumer
  ```

## Running applications as Docker containers

- ### Build Docker images

  In a terminal, inside the `springboot-aws-localstack-dynamodb-lambda-sns-sqs` root folder, run the following script:
  ```bash
  ./build-docker-images.sh
  ```

- ### Run Docker containers

  - **news-producer**

    In a terminal, run the following command:
    ```bash
    docker run --rm --name news-producer -p 9080:9080 \
      -e AWS_REGION=eu-west-1 -e AWS_ACCESS_KEY_ID=key -e AWS_SECRET_ACCESS_KEY=secret \
      --network=springboot-aws-localstack-dynamodb-lambda-sns-sqs_default \
      ivanfranchin/news-producer:1.0.0
    ```

  - **news-consumer**

    In a new terminal, run the command below:
    ```bash
    docker run --rm --name news-consumer -p 9081:9081 \
      -e AWS_REGION=eu-west-1 -e AWS_ACCESS_KEY_ID=key -e AWS_SECRET_ACCESS_KEY=secret \
      -e SPRING_HTTP_SERVICECLIENT_NEWS_PRODUCER_BASE_URL=http://news-producer:9080 \
      --network=springboot-aws-localstack-dynamodb-lambda-sns-sqs_default \
      ivanfranchin/news-consumer:1.0.0
    ```

## Application URLs

| Application     | Type    | URL                                   |
|-----------------|---------|---------------------------------------|
| `news-producer` | Swagger | http://localhost:9080/swagger-ui.html |
| `news-consumer` | UI      | http://localhost:9081                 |

## Playing around

- **Creating news**

  - In a terminal, run the following command:
    ```bash
    curl -i -X POST http://localhost:9080/api/news \
      -H 'Content-Type: application/json' \
      -d '{"title": "Palmeiras is a four-time champion of the Copa Libertadores da América."}'
    ```

    or to create news randomly:
    ```bash
    curl -i -X POST http://localhost:9080/api/news/randomly
    ```

  - In `news-consumer` UI, the news should be displayed.

- **Deleting news**

  - In a terminal, run the following command:
    ```bash
    curl -i -X DELETE http://localhost:9080/api/news/<NEWS-ID>
    ```

  - In `news-consumer` UI, the news should be removed.

## Demo

In the `GIF` below, we use `news-producer` Swagger UI to create one random news item. Then, we delete the news item created previously. Finally, we create two more news items randomly.

![demo](documentation/demo.gif)

## Shutdown

- To stop the applications, go to the terminal where they are running and press `Ctrl+C`;
- To stop and remove Compose containers, network, and volumes, go to a terminal, inside the `springboot-aws-localstack-dynamodb-lambda-sns-sqs` root folder, run the following command:
  ```bash
  docker compose down -v
  ```

## Running Tests

In a terminal, make sure you are inside the `springboot-aws-localstack-dynamodb-lambda-sns-sqs` root folder:

- **news-producer**
  ```bash
  ./mvnw clean test --projects news-producer
  ```

- **news-consumer**
  ```bash
  ./mvnw clean test --projects news-consumer
  ```

- **dynamodb-lambda-function**
  ```bash
  ./mvnw clean test --projects dynamodb-lambda-function
  ```

- Alternatively, to run all tests at once:
  ```bash
  ./mvnw clean test
  ```

## Cleanup

To remove the Docker images created by this project, go to a terminal, inside the `springboot-aws-localstack-dynamodb-lambda-sns-sqs` root folder, run the script below:
```bash
./remove-docker-images.sh
```

## Code Formatting

Uses [Spotless Maven Plugin](https://github.com/diffplug/spotless/tree/main/plugin-maven) + [Google Java Format](https://github.com/google/google-java-format) (Java) and [Prettier](https://prettier.io/) (JS/HTML) for automated formatting.

- **Check formatting:**

  ```bash
  ./mvnw spotless:check
  ```

- **Auto-fix formatting:**

  ```bash
  ./mvnw spotless:apply
  ```

Formatting is enforced automatically during `./mvnw test`.

## How to optimize the GIF in the documentation folder

\[**Medium**\]: [**How I Reduce GIF and Screenshot Sizes for My Technical Articles on macOS**](https://medium.com/itnext/how-i-reduce-gif-and-screenshot-sizes-for-my-technical-articles-on-macos-7fea331afc68)

## Support

If you find this useful, consider buying me a coffee:

<a href="https://buymeacoffee.com/ivan.franchin"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me A Coffee" height="50"></a>

## License

This project is licensed under the [MIT License](./LICENSE).
