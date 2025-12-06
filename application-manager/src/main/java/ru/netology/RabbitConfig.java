package ru.netology;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.netology.event.LoanDecisionEvent;
import ru.netology.service.LoanService;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class RabbitConfig {
    private final LoanService loanService;

    @Value("${app.rabbitmq.queue}")
    private String queueName;
    @Value("${app.rabbitmq.exchange}")
    private String exchangeName;
    @Value("${app.rabbitmq.routing-key}")
    private String routingKey;

    @Bean
    public Queue queue() { return new Queue(queueName, false); }
    @Bean
    public TopicExchange exchange() { return new TopicExchange(exchangeName); }
    @Bean
    public Binding binding(Queue queue, TopicExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(routingKey);
    }
    @Bean
    public MessageConverter jsonMessageConverter() { return new Jackson2JsonMessageConverter(); }

    @RabbitListener(queues = "${app.rabbitmq.queue}")
    public void receiveDecision(LoanDecisionEvent event) {
        log.info("Получено решение из RabbitMQ для {}: {}", event.getApplicationId(), event.getStatus());
        loanService.updateStatus(event.getApplicationId(), event.getStatus());
    }
}