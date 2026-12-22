package com.nfclick.operation.infrastructure.event;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class RabbitEventConfiguration {
    public static final String EXCHANGE = "nfclick.events";
    public static final String ANALYTICS_QUEUE = "nfclick.operation.analytics";

    @Bean
    CachingConnectionFactory rabbitConnectionFactory(
            @Value("${spring.rabbitmq.host:localhost}") String host,
            @Value("${spring.rabbitmq.port:5672}") int port,
            @Value("${spring.rabbitmq.username:guest}") String username,
            @Value("${spring.rabbitmq.password:guest}") String password) {
        CachingConnectionFactory factory = new CachingConnectionFactory(host, port);
        factory.setUsername(username);
        factory.setPassword(password);
        return factory;
    }

    @Bean
    RabbitTemplate rabbitTemplate(CachingConnectionFactory connectionFactory) {
        return new RabbitTemplate(connectionFactory);
    }

    @Bean
    RabbitAdmin rabbitAdmin(CachingConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(CachingConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        return factory;
    }

    @Bean
    TopicExchange nfclickEventsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Queue operationAnalyticsDlq() {
        return QueueBuilder.durable("nfclick.operation.analytics.dlq").build();
    }

    @Bean
    TopicExchange nfclickEventsDlx() {
        return new TopicExchange("nfclick.events.dlx");
    }

    @Bean
    Binding operationAnalyticsDlqBinding(Queue operationAnalyticsDlq, TopicExchange nfclickEventsDlx) {
        return BindingBuilder.bind(operationAnalyticsDlq).to(nfclickEventsDlx).with("operation.executed");
    }

    @Bean
    Queue operationAnalyticsQueue() {
        return QueueBuilder.durable(ANALYTICS_QUEUE)
                .withArguments(Map.of(
                        "x-dead-letter-exchange", "nfclick.events.dlx",
                        "x-dead-letter-routing-key", "operation.executed"))
                .build();
    }

    @Bean
    Binding operationAnalyticsBinding(Queue operationAnalyticsQueue, TopicExchange nfclickEventsExchange) {
        return BindingBuilder.bind(operationAnalyticsQueue).to(nfclickEventsExchange).with("operation.executed");
    }
}
