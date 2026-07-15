package org.batista.networking;

import org.batista.backbone.Mazzo;
import org.batista.individual.GameLogic;

import java.net.*;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Scanner;

public class Server {
    private Socket s = null;
    private ServerSocket ss = null;
    private DataInputStream in = null;
    private GameLogic logic = new GameLogic();
    private Mazzo deck;

    public Server(int port) {
        Scanner reader = new Scanner(System.in);
        int input = 0;
        try (ServerSocketChannel serverSocket = ServerSocketChannel.open()) {
            serverSocket.bind(new InetSocketAddress(port));
            System.out.printf("Server is listening on port %d\n", port);

            SocketChannel clientSocket = serverSocket.accept();
            System.out.println("Client has connected!\n");
            System.out.println("We are all alone on life's journey, " +
                    "held captive by the limitations of human consciousness.\n");

            logic.initTheGameLogic();
            deck = logic.initialized();
            sendObject(clientSocket, logic); // initialize the table
            // after having shit initialized enter in the infinite loop until one
            // of booleans succeeds
            while (true) {
                if (logic.doIendIt) {
                    System.out.println("Game Over");
                    break;
                }
				System.out.println("------------------------");
                System.out.println("Round number: " + logic.roundNum);
                if ((logic.roundNum & 1) == 1) {
                    System.out.println("It's your turn. Choose one between " +
                            deck.sizeOfTheExcluded() +
                            " cards to save.");
                    input = reader.nextInt();
                    if (inputIsLessThanExcluded(input, deck)) { untilCorrect(input, deck, reader); }
                    logic.playWithOneExcluded(input);
                    logic.updateUncoveredTable();
                    logic.printUncoveredTable();
                    logic.clearTheTable();
                    logic.incrementRound();
                    sendObject(clientSocket, logic);
                } else {
                    logic = receiveObject(clientSocket);
                    System.out.println("Table after opponent's move:");
                    logic.updateUncoveredTable();
                    logic.printUncoveredTable();
                }
                logic.endTheGame();
            }
        } catch (IOException | ClassNotFoundException ex) {
            throw new RuntimeException(ex);
        }
    }

    private boolean inputIsLessThanExcluded(int input, Mazzo d) {
        if (input < d.sizeOfTheExcluded()) return true;
        else return false;
    }

    private void untilCorrect(int input, Mazzo decky, Scanner reader) {
        while (input > decky.sizeOfTheExcluded()) {
            System.out.println("Inserted the correct number.");
            input = reader.nextInt();
        }
    }

    public void printUpdate(GameLogic l) {
        System.out.println("\nState of the table after the opponent has made a move.");
        l.clearTheTable();
        l.updateUncoveredTable();
        System.out.println();
        l.printUncoveredTable();
    }

    GameLogic receiveObject(SocketChannel channel) throws IOException, ClassNotFoundException {
        ByteBuffer lengthBuffer = ByteBuffer.allocate(4);
        while (lengthBuffer.hasRemaining()) {
            if (channel.read(lengthBuffer) == -1) {
                throw new EOFException("Connection closed prematurely");
            }
        }
        lengthBuffer.flip();
        int length = lengthBuffer.getInt();

        ByteBuffer dataBuffer = ByteBuffer.allocate(length);
        while (dataBuffer.hasRemaining()) {
            if (channel.read(dataBuffer) == -1) {
                throw new EOFException("Incomplete data received");
            }
        }
        dataBuffer.flip();

        byte[] bytes = new byte[length];
        dataBuffer.get(bytes);
        try (ObjectInputStream objIn = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return (GameLogic) objIn.readObject();
        }
    }

    void sendObject(SocketChannel channel, GameLogic deck) throws IOException {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        try (ObjectOutputStream objOut = new ObjectOutputStream(byteStream)) {
            objOut.writeObject(deck);
        }
        byte[] bytes = byteStream.toByteArray();

        ByteBuffer lengthBuffer = ByteBuffer.allocate(4);
        lengthBuffer.putInt(bytes.length);
        lengthBuffer.flip();
        while (lengthBuffer.hasRemaining()) {
            channel.write(lengthBuffer);
        }

        ByteBuffer dataBuffer = ByteBuffer.wrap(bytes);
        while (dataBuffer.hasRemaining()) {
            channel.write(dataBuffer);
        }
    }
}
