package org.eclipse.leshan.standalone.deviceonChannel;


import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

/**
 * @date ：Created in 3/28/22 4:31 PM
 * @description：
 */
public class AMQPExchange {
    private ConnectionFactory connectionFactory;
    private static final Logger LOG = LoggerFactory.getLogger(AMQPExchange.class);
    public AMQPExchange(ConnectionFactory connectionFactory){
        this.connectionFactory = connectionFactory;
    }
    public void send(String queueName, String msg){
        try{
            LOG.info("send amqp msg:"+ msg+"**queueName:"+ queueName);
            Connection connection = connectionFactory.newConnection();
            Channel channel = connection.createChannel();
            channel.queueDeclare(queueName, true, false, false, null);
            channel.basicPublish("", queueName, null, msg.getBytes());
            channel.close();
            connection.close();
        }catch (IOException e){
            e.printStackTrace();
        }catch(TimeoutException e){
            e.printStackTrace();
        }
    }
}
