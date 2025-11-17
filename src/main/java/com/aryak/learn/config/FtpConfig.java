package com.aryak.learn.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.net.ftp.FTPFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.InboundChannelAdapter;
import org.springframework.integration.annotation.Poller;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageSource;
import org.springframework.integration.file.remote.RemoteFileTemplate;
import org.springframework.integration.file.remote.session.CachingSessionFactory;
import org.springframework.integration.file.remote.session.SessionFactory;
import org.springframework.integration.ftp.inbound.FtpInboundFileSynchronizer;
import org.springframework.integration.ftp.inbound.FtpInboundFileSynchronizingMessageSource;
import org.springframework.integration.ftp.session.DefaultFtpSessionFactory;
import org.springframework.messaging.MessageChannel;

import java.io.File;

import static org.apache.commons.net.ftp.FTPClient.PASSIVE_LOCAL_DATA_CONNECTION_MODE;

@Slf4j
@Configuration
public class FtpConfig {

    @Value("${ftp.host}")
    private String ftpHost;

    @Value("${ftp.port}")
    private int ftpPort;

    @Value("${ftp.username}")
    private String ftpUsername;

    @Value("${ftp.password}")
    private String ftpPassword;

    @Bean
    public SessionFactory<FTPFile> ftpSessionFactory() {
        DefaultFtpSessionFactory factory = new DefaultFtpSessionFactory();
        factory.setHost(ftpHost);
        factory.setPort(ftpPort);
        factory.setUsername(ftpUsername);
        factory.setPassword(ftpPassword);
        factory.setClientMode(PASSIVE_LOCAL_DATA_CONNECTION_MODE);
        // Add connection resilience
//        factory.setConnectTimeout(10000); // 10 seconds
//        factory.setDefaultTimeout(30000);  // 30 seconds
//        factory.setDataTimeout(30000);     // 30 seconds
        return new CachingSessionFactory<>(factory);
    }

    @Bean
    public RemoteFileTemplate<FTPFile> ftpRemoteFileTemplate(SessionFactory<FTPFile> factory) {
        RemoteFileTemplate<FTPFile> template = new RemoteFileTemplate<>(factory);
        template.setAutoCreateDirectory(true);
        return template;
    }

    @Bean
    public FtpInboundFileSynchronizer ftpInboundFileSynchronizer(SessionFactory<FTPFile> sessionFactory) {
        FtpInboundFileSynchronizer synchronizer = new FtpInboundFileSynchronizer(sessionFactory);
        synchronizer.setDeleteRemoteFiles(false);
        synchronizer.setRemoteDirectory("/"); // /home/demo
        synchronizer.setPreserveTimestamp(false);
        return synchronizer;
    }

    @Bean
    @InboundChannelAdapter(channel = "ftpChannel", poller = @Poller(fixedDelay = "5000"))
    public MessageSource<File> ftpMessageSource(FtpInboundFileSynchronizer synchronizer) {
        FtpInboundFileSynchronizingMessageSource source =
                new FtpInboundFileSynchronizingMessageSource(synchronizer);
        source.setLocalDirectory(new File("ftp-downloaded"));
        source.setAutoCreateLocalDirectory(true);
        return source;
    }

    @Bean
    public MessageChannel ftpChannel() {
        return new DirectChannel();
    }

}
