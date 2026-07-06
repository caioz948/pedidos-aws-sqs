package app1;

import config.SqsClientFactory;
import model.Pedido;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import javax.swing.JOptionPane;

public class PortalVendasApp {
    private static final Logger logger = LoggerFactory.getLogger(PortalVendasApp.class);
    private static final String QUEUE_NAME = "pedidos-novos";

    public static void main(String[] args) {
        SqsClient sqsClient = SqsClientFactory.createClient();
        ObjectMapper mapper = new ObjectMapper();

        String queueUrl = sqsClient.getQueueUrl(b -> b.queueName(QUEUE_NAME)).queueUrl();
        logger.info("Portal de Vendas iniciado. Interface gráfica ativa.");

        while (true) {
            try {
                
                int confirmar = JOptionPane.showConfirmDialog(null, 
                        "Deseja cadastrar um novo pedido?", "Novo Pedido", JOptionPane.YES_NO_OPTION);
                
                if (confirmar != JOptionPane.YES_OPTION) {
                    logger.info("Portal de Vendas encerrado pelo usuário.");
                    break;
                }

                
                String codigo = JOptionPane.showInputDialog("Digite o Código do Pedido:");
                if (codigo == null) continue; 

                String produto = JOptionPane.showInputDialog("Digite o Nome do Produto:");
                if (produto == null) continue;

                String qtdStr = JOptionPane.showInputDialog("Digite a Quantidade:");
                if (qtdStr == null) continue;
                int quantidade = Integer.parseInt(qtdStr);

                String valorStr = JOptionPane.showInputDialog("Digite o Valor:");
                if (valorStr == null) continue;
                double valor = Double.parseDouble(valorStr);

                
                Pedido pedido = new Pedido(codigo, produto, quantidade, valor, "CRIADO");
                String jsonPayload = mapper.writeValueAsString(pedido);

                SendMessageRequest sendRequest = SendMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .messageBody(jsonPayload)
                        .build();

                sqsClient.sendMessage(sendRequest);
                logger.info("Pedido enviado com sucesso para a fila! Payload: {}", jsonPayload);

                
                JOptionPane.showMessageDialog(null, "Pedido enviado com sucesso!", 
                        "Sucesso", JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException e) {
                logger.warn("Erro de digitação nos campos numéricos.");
                JOptionPane.showMessageDialog(null, "Quantidade ou Valor inválidos!", 
                        "Erro de Digitação", JOptionPane.WARNING_MESSAGE);
            } catch (Exception e) {
                logger.error("Erro inesperado no Portal de Vendas: ", e);
                JOptionPane.showMessageDialog(null, "Erro ao enviar pedido: " + e.getMessage(), 
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        sqsClient.close();
        System.exit(0);
    }
}