package org.eclipse.leshan.standalone.deviceonChannel;

import com.rabbitmq.client.ConnectionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @date ：Created in 3/28/22 3:01 PM
 * @description：amqp server
 */
public class AMQPServer {
    private static final Logger LOG = LoggerFactory.getLogger(AMQPServer.class);
    static public ConnectionFactory connectionFactory = null;
    private static volatile AMQPServer instance = null;

    public static AMQPServer getInstance(String hostname, int port, String username, String password) {
        if (instance == null) {
            synchronized(AMQPServer.class){
                if(instance == null){
                    instance = new AMQPServer(hostname, port, username, password);
                }
            }
        }
        return instance;
    }
    private AMQPServer(String hostname, int port, String username, String password){
        connectionFactory = new ConnectionFactory();
        connectionFactory.setHost(hostname);
        connectionFactory.setPort(port);
        connectionFactory.setUsername(username);
        connectionFactory.setPassword(password);
        LOG.info("AMQP hostname:"+ hostname+"#username:"+username+"#password:"+password);
    }
}
