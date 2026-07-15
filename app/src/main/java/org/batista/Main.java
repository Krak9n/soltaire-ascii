package org.batista;

import java.io.IOException;

import org.batista.networking.Networking;

public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        Networking networking = new Networking(args);
    }
}
