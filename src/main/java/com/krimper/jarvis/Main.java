package com.krimper.jarvis;

public class Main {
    public static void main(String[] args) throws Exception {
        JarvisClient client = new JarvisClient("localhost", 50051);
        try {
            client.run();
        } finally {
            client.shutdown();
        }
    }
}
