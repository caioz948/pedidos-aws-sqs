package app2;

import  config.SqsClientFactory;
import model.Pedido;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

import java.util.List;

public class AnalisadorCreditoApp {
    private static final Logger logger = LoggerFactory.getLogger(AnalisadorCreditoApp.class);
    private static final String INPUT_QUEUE = "pedidos-novos";
    private static final String OUTPUT_QUEUE = "pedidos-aprovados";

    public static void main(String[] args) {
        SqsClient sqsClient = SqsClientFactory.createClient();
        ObjectMapper mapper = new ObjectMapper();

        String inputQueueUrl = sqsClient.getQueueUrl(b -> b.queueName(INPUT_QUEUE)).queueUrl();
        String outputQueueUrl = sqsClient.getQueueUrl(b -> b.queueName(OUTPUT_QUEUE)).queueUrl();

        logger.info("Analisador de Crédito iniciado. Escutando a fila: {}", inputQueueUrl);

        ReceiveMessageRequest receiveRequest = ReceiveMessageRequest.builder()
                .queueUrl(inputQueueUrl)
                .maxNumberOfMessages(10)
                .waitTimeSeconds(20) 
                .build();

        while (true) {
        
            List<Message> messages = sqsClient.receiveMessage(receiveRequest).messages();

            for (Message message : messages) {
                try {
                    
                    Pedido pedido = mapper.readValue(message.body(), Pedido.class);
                    logger.info("Mensagem recebida da fila novos: {}", pedido);

                    
                    pedido.setStatus("APROVADO");
                    String novoJson = mapper.writeValueAsString(pedido);

                    
                    sqsClient.sendMessage(b -> b.queueUrl(outputQueueUrl).messageBody(novoJson));
                    logger.info("Pedido aprovado e encaminhado para a logística.");

                   
                    DeleteMessageRequest deleteRequest = DeleteMessageRequest.builder()
                            .queueUrl(inputQueueUrl)
                            .receiptHandle(message.receiptHandle())
                            .build();
                    sqsClient.deleteMessage(deleteRequest);
                    logger.debug("Mensagem original removida da fila {}.", INPUT_QUEUE);

                } catch (Exception e) {
                    logger.error("Falha ao processar análise de crédito. Mensagem mantida na fila para retry.", e);
                }
            }
        }
    }
}