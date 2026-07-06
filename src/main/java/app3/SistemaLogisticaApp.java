package app3;

import model.Pedido;
import com.fasterxml.jackson.databind.ObjectMapper;

import config.SqsClientFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

import java.util.List;

public class SistemaLogisticaApp {
    private static final Logger logger = LoggerFactory.getLogger(SistemaLogisticaApp.class);
    private static final String INPUT_QUEUE = "pedidos-aprovados";

    public static void main(String[] args) {
        SqsClient sqsClient = SqsClientFactory.createClient();
        ObjectMapper mapper = new ObjectMapper();

        String queueUrl = sqsClient.getQueueUrl(b -> b.queueName(INPUT_QUEUE)).queueUrl();
        logger.info("Sistema de Logística iniciado. Monitorando a fila: {}", queueUrl);

        ReceiveMessageRequest receiveRequest = ReceiveMessageRequest.builder()
                .queueUrl(queueUrl)
                .maxNumberOfMessages(10)
                .waitTimeSeconds(20)
                .build();

        while (true) {
            List<Message> messages = sqsClient.receiveMessage(receiveRequest).messages();

            for (Message message : messages) {
                try {
                    Pedido pedido = mapper.readValue(message.body(), Pedido.class);
                    
                    
                    logger.info("[CONFIRMAÇÃO DE SAÍDA] Produto '{}' (Qtd: {}) separado e despachado com sucesso!", 
                            pedido.getProduto(), pedido.getQuantidade());

                   
                    DeleteMessageRequest deleteRequest = DeleteMessageRequest.builder()
                            .queueUrl(queueUrl)
                            .receiptHandle(message.receiptHandle())
                            .build();
                    sqsClient.deleteMessage(deleteRequest);

                } catch (Exception e) {
                    logger.error("Erro no processamento logístico da mensagem: ", e);
                }
            }
        }
    }
}