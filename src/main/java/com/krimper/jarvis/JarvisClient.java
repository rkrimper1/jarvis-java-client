package com.krimper.jarvis;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Metadata;
import io.grpc.stub.MetadataUtils;

import jarvis.common.RequestMeta;
import jarvis.security.SecurityServiceGrpc;
import jarvis.security.AuthenticateRequest;
import jarvis.security.AuthenticateResponse;
import jarvis.security.AuthMethod;

import com.google.protobuf.ByteString;
import jarvis.business.BusinessOpsServiceGrpc;
import jarvis.business.SendMessageRequest;
import jarvis.business.SendMessageResponse;
import jarvis.business.MessageChannel;

import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

public class JarvisClient {

    private static final Logger logger = Logger.getLogger(JarvisClient.class.getName());

    private final ManagedChannel channel;
    private final SecurityServiceGrpc.SecurityServiceBlockingStub securityStub;
    private final BusinessOpsServiceGrpc.BusinessOpsServiceBlockingStub businessStub;

    public JarvisClient(String host, int port) {
        this.channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        this.securityStub = SecurityServiceGrpc.newBlockingStub(channel);
        this.businessStub = BusinessOpsServiceGrpc.newBlockingStub(channel);
    }

    public void shutdown() throws InterruptedException {
        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
    }

    public void run() {
        String token = authenticate();
        if (!token.isEmpty()) {
            sendMessage(token);
        }
    }

    private String authenticate() {
        System.out.println("----- Calling Jarvis API gRPC Service...Authenticate() -----");
        RequestMeta meta = RequestMeta.newBuilder()
                .setRequestId("sec-auth-001")
                .build();
        AuthenticateRequest request = AuthenticateRequest.newBuilder()
                .setMeta(meta)
                .setSubjectId("tony-stark")
                .setMethod(AuthMethod.AUTH_METHOD_PASSCODE)
                .setCredentialPayload(ByteString.copyFromUtf8("tony-stark"))
                .build();
        try {
            AuthenticateResponse response = securityStub.authenticate(request);
            String token = response.getAccessToken();
            System.out.println("token = " + token);
            return token;
        } catch (Exception e) {
            System.err.println("Authentication error: " + e.getMessage());
            return "";
        }
    }

    private void sendMessage(String token) {
        System.out.println("----- Calling Jarvis API gRPC Service...SendMessage() -----");
        Metadata headers = new Metadata();
        headers.put(
                Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER),
                "Bearer " + token
        );
        BusinessOpsServiceGrpc.BusinessOpsServiceBlockingStub stub =
                businessStub.withInterceptors(MetadataUtils.newAttachHeadersInterceptor(headers));

        RequestMeta meta = RequestMeta.newBuilder()
                .setRequestId("msg-001")
                .build();
        SendMessageRequest request = SendMessageRequest.newBuilder()
                .setMeta(meta)
                .addRecipients("pepper-potts")
                .setChannel(MessageChannel.MESSAGE_CHANNEL_SECURE)
                .setSubject("Urgent: Board meeting rescheduled")
                .setBody("Please move the Q4 review to 1400 tomorrow.")
                .setEncrypt(true)
                .build();
        try {
            SendMessageResponse response = stub.sendMessage(request);
            System.out.println("response = " + response.getMessageId());
            if (response.getDeliveredToCount() > 0) {
                System.out.println("delivered to = " + response.getDeliveredTo(0));
            }
        } catch (Exception e) {
            System.err.println("SendMessage error: " + e.getMessage());
        }
    }
}
