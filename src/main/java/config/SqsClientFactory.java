package config;

import java.net.URI;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

public class SqsClientFactory {

    private static final String LOCALSTACK_ENDPOINT = "http://localhost:4566";
    private static final boolean IS_LOCAL = true; // 

    public static SqsClient createClient() {
    	software.amazon.awssdk.services.sqs.SqsClientBuilder builder = SqsClient.builder()
                
                .credentialsProvider(DefaultCredentialsProvider.create())
                .region(Region.US_EAST_1);

        if (IS_LOCAL) {
            builder.endpointOverride(URI.create(LOCALSTACK_ENDPOINT));
        }

        return builder.build();
    }
}