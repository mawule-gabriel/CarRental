package com.crs.authservice.service.producer;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.SqsException;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SqsProducer {
    private  final SqsTemplate sqsTemplate;
    private  final ObjectMapper objectMapper;

    public  void produce(String queueName, Object payload)
    {
         try {
             String jsonPayload= objectMapper.writeValueAsString(payload);
             this.sqsTemplate
                     .send(to->to.queue(queueName)
                             .payload(jsonPayload)
                     );

         } catch (JsonProcessingException e) {
             throw new SqsException("Error sending message to SQS", e.getCause());
         }
    }

}
