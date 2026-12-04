# Streaming

Spring Boot service for video uploads and encoding with Amazon S3, AWS Elemental MediaConvert, and CloudFront.

Configure a local AWS credentials profile named `streaming`, or set `AWS_PROFILE` to the name of an existing profile. Set these environment variables before starting the application.

| Variable | Value |
| --- | --- |
| `AWS_REGION` | AWS region for the service |
| `STREAMING_S3_BUCKET` | S3 bucket name |
| `STREAMING_DB_URL` | JDBC URL for the database |
| `STREAMING_DB_USERNAME` | Database username |
| `STREAMING_DB_PASSWORD` | Database password |
| `STREAMING_MEDIACONVERT_TEMPLATE` | MediaConvert job template name |
| `STREAMING_MEDIACONVERT_ROLE_ARN` | IAM role ARN used by MediaConvert |
| `STREAMING_CLOUDFRONT_BASE_URL` | CloudFront base URL |

The application validates the database schema at startup. Start it with `./mvnw spring-boot:run` on Unix or `.\mvnw.cmd spring-boot:run` on Windows.
